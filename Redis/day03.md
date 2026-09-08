### 全局ID生成器

一种在分布式系统下用来生成全局唯一ID的工具；

满足特性：唯一性、高可用、高性能、安全性、递增性；

为了保证安全性，需要在ID中拼接其它信息（符号位+时间戳+序列号 ）；

![image-20251102132150458](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251102132150458.png)

---

### 多线程安全

**典型问题：**超卖，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251104110442064.png" alt="image-20251104110442064" style="zoom:50%;" />

**解决方法：**加锁，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251104110912577.png" alt="image-20251104110912577" style="zoom:50%;" />

**使用乐观锁：**

法一，版本号，给目标数据表新增一个版本号字段，查询时获取版本号，修改前对比当前版本号与之前获取的版本号是否一致，如果一致才进行修改；

法二，CAS法，查询库存时，获取数量，修改库存的条件是当前库存与之前查到的库存数量一致；

> 缺点：大量修改请求在库存充足的情况下无法成功获取，导致库存无法被有效消耗；
>
> 可以将修改条件替换为库存大于0时允许访问；
>
> ctrl+alt+m，将选中代码段封装为方法；

---

### 集群

建立新启动器：选中一个启动器，ctrl+d，可以开启两个启动器，最终会得到两个相同的后端服务，分别运行在不同端口；

修改nginx的conf目录下的nginx.conf文件，配置反向代理和负载均衡：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251105103139447.png" alt="image-20251105103139447" style="zoom:67%;" />

> 反向代理：
>
> 1. 用户发起请求（比如访问某个网站），目标是**反向代理服务器**（比如之前提到的 Nginx）；
> 2. 反向代理服务器收到请求后，自己不处理业务，而是转发给**后端的服务实例**（比如之前集群里的 8081/8082 端口服务）；
> 3. 后端服务处理完请求，把结果返回给反向代理；
> 4. 反向代理再把结果回传给用户。

**产生问题：**原先设置的乐观锁或悲观锁失效，下图展示悲观锁失效：![image-20251105104746763](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251105104746763.png)

>JVM1 的线程 1 持有了 JVM1 内的锁，同时 JVM2 的线程 3 也能持有 JVM2 内的锁（因为两个 JVM 的锁是隔离的）；最终，线程 1（JVM1）和线程 3（JVM2）会**同时进入 “查询订单→插入订单” 的流程**， 两个线程都可能判断 “订单不存在”，进而重复插入订单；

**解决方法：**分布式锁，满足分布式系统或集群模式下多线程可见并且互斥的锁；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251105105447017.png" alt="image-20251105105447017" style="zoom: 50%;" />

---

### 基于redis的分布式锁

实现分布式锁的两个基本方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251105111326971.png" alt="image-20251105111326971" style="zoom:50%;" />

> 非阻塞：尝试获取锁仅一次，成功返回true（拿到锁），失败返回false（不等待）；
>
> 设置超时时间，避免线程拿到锁后崩溃 / 卡住，导致锁永久无法释放（防止死锁）；

**新的线程安全一：**释放的是其他线程开启的锁；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251106140146413.png" alt="image-20251106140146413" style="zoom:50%;" />

> 导致线程在执行任务时，锁被其他线程释放或获取；

解决：在释放锁之前，判断锁是否属于当前线程；

**新的线程安全二：**判断锁后立即产生了阻塞，然后释放锁被执行，导致其他线程的锁被释放；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251106143647304.png" alt="image-20251106143647304" style="zoom:50%;" />

解决：Redis提供**Lua脚本功能**，在一个脚本中编写多条Redis命令，确保多条命令执行时的**原子性**；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251106144819771.png" alt="image-20251106144819771" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251106145153417.png" alt="image-20251106145153417" style="zoom:50%;" />

脚本可以从KEYS和ARGV数组中获取参数，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251106145805633.png" alt="image-20251106145805633" style="zoom:50%;" />

> key类型参数放在KEYS数组中；
>
> 其他类型参数放在ARGV数组中；

---

### 基于Redis分布式锁优化

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251107112412308.png" alt="image-20251107112412308" style="zoom:50%;" />

> 不可重入：同一个线程，已经持有了目标锁，再次请求同一把锁时，无法成功（会被锁本身的逻辑拦截）；

以上问题可以使用成熟的**框架（Redisson）**解决；

**Redisson可重入锁原理：**

在锁的值中添加字段，用于记录锁的重入次数；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251107121845686.png" alt="image-20251107121845686" style="zoom:50%;" />

> 使用lua脚本实现以上逻辑；
>
> **上半部分流程图：**
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251107151902468.png" alt="image-20251107151902468" style="zoom:50%;" />
>
> 第一个if对应<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251107151704426.png" alt="image-20251107151704426" style="zoom: 50%;" />，第二个if对应<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251107151741162.png" alt="image-20251107151741162" style="zoom:50%;" />；
>
> **下半部分流程图：**
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251107152034584.png" alt="image-20251107152034584" style="zoom:50%;" />
>
> Redisson的底层源码也是使用上图lua脚本实现的可重入锁；

**Redisson锁重试机制：**

~~~java
public boolean tryLock(long waitTime, long leaseTime, TimeUnit unit) throws InterruptedException {
        long time = unit.toMillis(waitTime);
        long current = System.currentTimeMillis();
        long threadId = Thread.currentThread().getId();
        Long ttl = this.tryAcquire(waitTime, leaseTime, unit, threadId);//获取锁的方法，依然使用lua脚本实现，获取失败返回锁有效时间（上层逻辑能精准知道：“这把锁还要被占用多久才会自动释放”，从而做到“按需等待”*），成功返回null
        if (ttl == null) {
            return true;
        } else {
            time -= System.currentTimeMillis() - current;   //计算剩余等待时间
            if (time <= 0L) {
                this.acquireFailed(waitTime, unit, threadId);
                return false;
            } else {
                current = System.currentTimeMillis();
                RFuture<RedissonLockEntry> subscribeFuture = this.subscribe(threadId); //订阅锁信息，当锁被线程释放时，会发送消息到此处
                if (!subscribeFuture.await(time, TimeUnit.MILLISECONDS)) {  //await，记录订阅锁这个操作的耗时，操作耗时超出等待时间，取消订阅并返回失败
                    if (!subscribeFuture.cancel(false)) {   //采用异步方式取消订阅
                        subscribeFuture.onComplete((res, e) -> {
                            if (e == null) {
                                this.unsubscribe(subscribeFuture, threadId);
                            }
                        });
                    }

                    this.acquireFailed(waitTime, unit, threadId);
                    return false;
                } else {
                    boolean var14;
                    try {
                        time -= System.currentTimeMillis() - current;
                        if (time > 0L) {
                            do {   //循环获取锁
                                long currentTime = System.currentTimeMillis();
                                ttl = this.tryAcquire(waitTime, leaseTime, unit, threadId);
                                if (ttl == null) {
                                    boolean var28 = true;
                                    return var28;   //获取锁成功，返回true
                                }

                                time -= System.currentTimeMillis() - currentTime;
                                if (time <= 0L) {   //等待时间截至，返回false
                                    this.acquireFailed(waitTime, unit, threadId);
                                    boolean var27 = false;
                                    return var27;
                                }

                                currentTime = System.currentTimeMillis();
                                if (ttl >= 0L && ttl < time) {  //有条件的重新获取锁，避免“无脑等待”
                                    //锁的剩余有效期 < 剩余等待时间 → 等锁自动过期（等ttl时长）
                                    //值得等
           ((RedissonLockEntry)subscribeFuture.getNow()).getLatch().tryAcquire(ttl, TimeUnit.MILLISECONDS);
                                    // 当锁被其他线程释放（手动释放 / 自动过期）时，Redisson 会触发这个闭锁，唤醒所有等待的线程。
                                } else {
                                    //锁的剩余有效期 ≥ 剩余等待时间 → 等剩余等待时间即可
           ((RedissonLockEntry)subscribeFuture.getNow()).getLatch().tryAcquire(time, TimeUnit.MILLISECONDS);
                                }

                                time -= System.currentTimeMillis() - currentTime;
                            } while(time > 0L);

                            this.acquireFailed(waitTime, unit, threadId);
                            boolean var16 = false;
                            return var16;
                        }

                        this.acquireFailed(waitTime, unit, threadId);
                        var14 = false;
                    } finally {
                        //无论是否成功，结束前都取消订阅
                        this.unsubscribe(subscribeFuture, threadId);
                    }

                    return var14;
                }
            }
        }
    }
~~~

> 共有四次计算剩余时长：
>
> 第一次，防止第一次获取锁导致超时；
>
> 第二次，防止订阅消息导致超时；
>
> 第三次，防止循环获取锁导致超时；
>
> 第四次，防止线程在闭锁（Latch）上阻塞等待锁释放导致超时；

**Redisson的WatchDog机制（解决超时释放）：**

在不指定释放锁时间时才会使用看门狗；

看门狗会定时刷新锁的有效期，默认以 30 秒作为锁的初始租期，只要线程未主动释放锁且业务未执行完成，会每 10 秒（租期的 1/3）自动将锁的过期时间重置为 30 秒，直到线程主动释放锁（调用`unlock`）或线程崩溃（无法继续续期），锁才会在最后一次续期的 30 秒后过期释放，既保证了业务执行期间锁的有效性，又避免了锁长期无效占用；

~~~java
private <T> RFuture<Long> tryAcquireAsync(long waitTime, long leaseTime, TimeUnit unit, long threadId) {
        if (leaseTime != -1L) {
        return this.<Long>tryLockInnerAsync(waitTime, leaseTime, unit, threadId, RedisCommands.EVAL_LONG);
        } else {   //未指定过期时间就会使用看门狗
            RFuture<Long> ttlRemainingFuture = this.<Long>tryLockInnerAsync(waitTime, this.commandExecutor.getConnectionManager().getCfg().getLockWatchdogTimeout(), TimeUnit.MILLISECONDS, threadId, RedisCommands.EVAL_LONG);  //获取 Redisson 配置中的看门狗默认超时时间
            ttlRemainingFuture.onComplete((ttlRemaining, e) -> {  
                //tryLockInnerAsync的异步加锁操作完成后（无论成功或失败），自动执行回调逻辑，ttlRemaining为异步加锁结果
                if (e == null) {     //确认解锁操作本身没有问题
                    if (ttlRemaining == null) {     //确认当前线程加锁成功
                        this.scheduleExpirationRenewal(threadId);  //调用刷新锁的方法（看门狗核心）
                    }
                }
            });
            return ttlRemainingFuture;
        }
    }
~~~

~~~java
private void scheduleExpirationRenewal(long threadId) {
        ExpirationEntry entry = new ExpirationEntry();  //Redisson 内部封装的「锁过期条目」对象，存储当前锁对应的持有线程 ID 集合，以及续期定时任务的关联信息（一个锁对应一个entry）
        ExpirationEntry oldEntry = (ExpirationEntry)EXPIRATION_RENEWAL_MAP.putIfAbsent(this.getEntryName(), entry);
    //EXPIRATION_RENEWAL_MAP 缓存当前所有需要自动续期的分布式锁信息，其中key，this.getEntryName() 返回的「锁名称」；value，ExpirationEntry 类型的锁过期条目，存储该锁对应的持有线程和续期任务信息
    //方法putIfAbsent，当EXPIRATION_RENEWAL_MAP存在当前锁时，返回已经存在的ExpirationEntry；不存在时，将新建的entry存入，返回null
        if (oldEntry != null) {
            oldEntry.addThreadId(threadId);   //将线程id加入entry，ExpirationEntry内部维护了一个线程 ID 集合，用于记录当前锁被哪些线程（实际是同一个线程的重入）持有，后续续期任务结束时，需要根据线程 ID 集合判断是否需要停止续期；
        } else {
            entry.addThreadId(threadId);
            this.renewExpiration();   //更新有效期（看门狗核心）
        }

    }
~~~

~~~java
    private void renewExpiration() {//使用双层校验机制，第一次校验：过滤无效的定时任务创建，减少前端资源开销；
//第二次校验：过滤无效的续期操作，避免对已释放的锁执行续期，保证看门狗机制的健壮性；
        ExpirationEntry ee = (ExpirationEntry)EXPIRATION_RENEWAL_MAP.get(this.getEntryName()); //1
        if (ee != null) {
            //定时任务
            Timeout task = this.commandExecutor.getConnectionManager().newTimeout(new TimerTask() {
                public void run(Timeout timeout) throws Exception {
                    ExpirationEntry ent = (ExpirationEntry)RedissonLock.EXPIRATION_RENEWAL_MAP.get(RedissonLock.this.getEntryName()); //2
                    if (ent != null) {
                        Long threadId = ent.getFirstThreadId();  //从entry中获取线程id
                        if (threadId != null) {
                            //异步刷新锁有效期，本质向Redis发送Lua脚本，将当前锁的过期时间重置为看门狗默认超时时间  
                            RFuture<Boolean> future = RedissonLock.this.renewExpirationAsync(threadId);
                            //异步回调，处理刷新锁的结果
                            future.onComplete((res, e) -> {
                                if (e != null) {
                                    //异常记录进入日志
              RedissonLock.log.error("Can't update lock " + RedissonLock.this.getName() + " expiration", e);
                                } else {
                                    if (res) {
                                        RedissonLock.this.renewExpiration();  //递归刷新锁的有效期
                      //形成「定时任务→续期成功→创建新定时任务」的无限递归循环，只要锁未被释放，就会持续每 10 秒刷新一次锁的过期时间；
                                    }
                                }
                            });
                        }
                    }
                }
            }, this.internalLockLeaseTime / 3L, TimeUnit.MILLISECONDS);  //根据内部锁的施放时间设置定时刷新锁的时间
  //为了在锁过期前留有足够的缓冲时间完成续期，避免锁在业务执行过程中过期。例如 30 秒租期的锁，每 10 秒续期一次，即使某次续期略有延迟，也不会导致锁过期。
            ee.setTimeout(task);   //将创建的Timeout定时任务句柄存入ExpirationEntry对象中；当线程主动释放锁时，可通过ExpirationEntry获取该Timeout对象，调用timeout.cancel()取消未执行的续期任务，释放资源。
        }
    }
~~~

~~~java
//使用lua脚本刷新锁有效期
protected RFuture<Boolean> renewExpirationAsync(long threadId) {
        return this.<Boolean>evalWriteAsync(this.getName(), LongCodec.INSTANCE, RedisCommands.EVAL_BOOLEAN, "if (redis.call('hexists', KEYS[1], ARGV[2]) == 1) then redis.call('pexpire', KEYS[1], ARGV[1]); return 1; end; return 0;", 
     Collections.singletonList(this.getName()), this.internalLockLeaseTime, this.getLockName(threadId));
    }
~~~



![image-20251109123519019](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251109123519019.png)
