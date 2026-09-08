### Redisson分布式锁主从一致问题

**问题：**当redis有主从服务器时，线程仅获取到了主服务器的锁，主服务器宕机后，从服务器替代主服务器（主从同步未完成），线程失去主服务器的锁；

**解决：**将所有的redis结点变为独立的结点，线程依次向多个redis结点获取锁（multilock），同时获取到多个结点的锁才算获取锁成功；

~~~java
//创建出联锁
lock = redissonClient.getMultiLock(lock1,lock2,lock3);  //lock1,lock2,lock3为三个锁
//redissonClient为结点之一
//所有锁都会被存入一个集合中，可供获取
~~~

**获取multilock源码：**

~~~java
public boolean tryLock(long waitTime, long leaseTime, TimeUnit unit) throws InterruptedException {
        long newLeaseTime = -1L;
        if (leaseTime != -1L) {   //用户指定释放时间情况下
            if (waitTime == -1L) {   
                newLeaseTime = unit.toMillis(leaseTime);   // 满足自定义释放时间的需求
            } else {
                newLeaseTime = unit.toMillis(waitTime) * 2L;  //需要重试获取锁，增加释放时间，确保业务有足够时间执行
            }
        }

        long time = System.currentTimeMillis();     //当前时间戳
        long remainTime = -1L;          //剩余等待时间
        if (waitTime != -1L) {          
            remainTime = unit.toMillis(waitTime);        //初始化等待时间
        }

        long lockWaitTime = this.calcLockWaitTime(remainTime);   //获取单个锁的最大等待时间，初始为remainTime
        int failedLocksLimit = this.failedLocksLimit();  //允许获取失败的锁数量上限，初始为0
        List<RLock> acquiredLocks = new ArrayList(this.locks.size());   //初始化列表，存放成功获取到的锁
        ListIterator<RLock> iterator = this.locks.listIterator();

        while(iterator.hasNext()) {   // 循环遍历所有的redis结点的锁
            RLock lock = (RLock)iterator.next();

            boolean lockAcquired;
            try {
                if (waitTime == -1L && leaseTime == -1L) {   // 无限等待且未指定过期时，直接获取锁，无需考虑超时问题
                    lockAcquired = lock.tryLock();
                } else {
                    long awaitTime = Math.min(lockWaitTime, remainTime);   //计算单锁最大等待时间
                    lockAcquired = lock.tryLock(awaitTime, newLeaseTime, TimeUnit.MILLISECONDS);
                }
            } catch (RedisResponseTimeoutException var21) {
                this.unlockInner(Arrays.asList(lock));    // 响应超时，释放当前锁，避免部分锁残留
                lockAcquired = false;
            } catch (Exception var22) {
                lockAcquired = false;
            }

            if (lockAcquired) {
                acquiredLocks.add(lock);   //将获取到的锁存入相应集合
            } else {
                if (this.locks.size() - acquiredLocks.size() == this.failedLocksLimit()) {
                    break;    //未获取的锁数量达到容错上限，跳出循环
                }

                if (failedLocksLimit == 0) {    //容错次数耗尽
                    this.unlockInner(acquiredLocks);    //释放所有已获取锁
                    if (waitTime == -1L) {
                        return false;   //无限等待直接返回false
                    }                    
                    //有限等待场景重置参数，迭代器回退，重新尝试获取所有锁
                    failedLocksLimit = this.failedLocksLimit();
                    acquiredLocks.clear();
                    while(iterator.hasPrevious()) {
                        iterator.previous();
                    }
                } else {
                    --failedLocksLimit;     //获取锁失败，容错次数减一（容错上限和容错次数二者配合发挥作用 ）
                }
            }

            if (remainTime != -1L) {   // 设置了等待时间情况下，时间耗尽退出循环
                remainTime -= System.currentTimeMillis() - time;
                time = System.currentTimeMillis();
                if (remainTime <= 0L) {
                    this.unlockInner(acquiredLocks);  
                    return false;
                }
            }
        }
    ------------------------循环截至------------------------

        if (leaseTime != -1L) {    // 如果释放时间未指定（-1），看门狗逻辑触发
            List<RFuture<Boolean>> futures = new ArrayList(acquiredLocks.size());

            for(RLock rLock : acquiredLocks) {
                RFuture<Boolean> future = ((RedissonLock)rLock).expireAsync(unit.toMillis(leaseTime), TimeUnit.MILLISECONDS);   //异步设置单把锁的过期时间
                futures.add(future);   //单把锁的异步设置结果future添加到列表futures中
            }

            for(RFuture<Boolean> rFuture : futures) {
                rFuture.syncUninterruptibly();   //遍历所有异步操作结果,需要逐个等待每个异步操作完成，确保每一把锁的过期时间都已正确设置
            }
        }

        return true;
    }
~~~

---

### 秒杀优化

由于秒杀业务逻辑复杂且需要获取分布式锁，运行时间较长（并发处理能力弱），需要将部分逻辑分开单独运行；

优化前：

​	<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260105111132378.png" alt="image-20260105111132378" style="zoom:50%;" />

优化后：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251111104759325.png" alt="image-20251111104759325" style="zoom: 50%;" />



使用lua脚本实现判断秒杀库存并校验一人一单：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251111110527370.png" alt="image-20251111110527370" style="zoom:50%;" />

运行lua脚本代码：

~~~java
 private static final DefaultRedisScript<Long> seckill_script;          //创建脚本对象
    static {
        seckill_script = new DefaultRedisScript<>();
        seckill_script.setLocation(new ClassPathResource("redisPart.lua"));//设置脚本文件位置
        seckill_script.setResultType(Long.class);  //设置返回值
    }
~~~

~~~java
Long execute = stringRedisTemplate.execute(    //执行lua脚本，在业务代码中使用
                seckill_script,
                Collections.emptyList(),
                voucherId,
                UserHolder.getUser().getId()
        );
~~~

redis中任务执行后，整体业务流程：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251111111053109.png" alt="image-20251111111053109" style="zoom:50%;" />

---

### redis消息队列实现异步下单

消息队列模型中的三个角色：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113113832638.png" alt="image-20251113113832638" style="zoom:50%;" />

redis有三种方式实现消息队列：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113114509229.png" alt="image-20251113114509229" style="zoom:50%;" />

**1、基于list结构**

lpush，生产者向队列中添加元素；

brpop，消费中从队列中取出元素；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113115653760.png" alt="image-20251113115653760" style="zoom:50%;" />

**2、基于PubSub（发布订阅）的消息队列**

消费者可以订阅多个channel，生产者向对应channel发送消息后，所有订阅者都可以收到消息；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113120130278.png" alt="image-20251113120130278" style="zoom:50%;" />

~~~java
//发送消息
publish order.queue msg1
//接受消息，均可接收到消息msg1
psubscribe order.*
subscribe order.queue
~~~

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113121022956.png" alt="image-20251113121022956" style="zoom:50%;" />

**3、基于Stream的消息队列**

发送消息命令：

![image-20251113121852045](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113121852045.png)

~~~java
XADD s1 * k1 v1
~~~

> 会返回消息的id；

读取消息命令：

![image-20251113122231787](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113122231787.png)

~~~java
XREAD COUNT 1 STREAMS s1 ID 0
~~~

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113123356577.png" alt="image-20251113123356577" style="zoom:50%;" />

>使用$从最新消息开始循环获取队列中消息时，处理一条消息过程中，又有多条消息到达队列，则下次仅可获取到最新的一条消息，多条消息就会被漏读；

3.1 消费者组

将多个消费者划分到一个组中，监听同一个队列；

![image-20251113124717840](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113124717840.png)

> 消息本身并不会从 Stream 的主存储中删除，Stream 会持续保留消息（直到手动执行`XDEL`删除，或触发了 Stream 的容量限制策略）

创建消费者组：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113124852700.png" alt="image-20251113124852700" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113125036059.png" alt="image-20251113125036059" style="zoom:50%;" />

 从消费者组读取消息：

![image-20251113144827632](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251113144827632.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251116102932933.png" alt="image-20251116102932933" style="zoom:50%;" />

> 阻塞指的是，队列中没有消息时，等待消息，等待时间自定义；

---

### 使用java实现异步下单

在lua脚本中添加订单号，将用户号、订单号、优惠券号添加到队列中；

在抢购方法中，运行lua脚本；

从队列中获取消息，从获取的消息中解析出用户号、订单号、优惠券号；

如果队列为空，阻塞、循环、获取消息；

如果ACK异常，到pendingList中阻塞、循环、获取消息；  
