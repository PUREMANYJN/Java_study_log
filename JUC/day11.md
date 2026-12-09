### ReentrantReadWriteLock（读写锁）

**注意事项**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260507150805196.png" alt="image-20260507150805196" style="zoom:50%;" />

**应用之缓存**

保证缓存与数据库的一致性；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260507163141298.png" alt="image-20260507163141298" style="zoom:50%;" />

> 为缓存的读写添加读写锁；
>
> 适合读多写少的场景；
>
> map为模拟缓存的容器；

---

#### 读写锁原理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508121055665.png" alt="image-20260508121055665" style="zoom:50%;" />

---

### t1 w.lock、t2 r.lock加读写锁

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508121244193.png" alt="image-20260508121244193" style="zoom:50%;" />

**源码**

**①t1 w.lock**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508121413405.png" alt="image-20260508121413405" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508121431853.png" alt="image-20260508121431853" style="zoom: 50%;" />
>
> ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508121533219.png" alt="image-20260508121533219" style="zoom:50%;" />
> >
> >> c != 0，可能是读锁也有可能是写锁，这时就要判断当前已有锁是什么类型，
> >>
> >> exclusiveCount方法传入同步状态 `state`，提取低 16 位，得到独占写锁的持有 / 重入次数，第二层中，第一个if判断当前是否为读锁，如果是读锁返回false（读写互斥），不是读锁就是写锁，就需要判断该写锁是否是自己重入，如果不是就返回false，获取锁失败，第二个if用于限制添加写锁的数量；
> >
> >> writerShouldBlock，判断写锁是否应该阻塞，公平锁则返回true，线程需要进入队列等待，否则线程直接竞争写锁（CAS修改锁状态）；

**②t2 r.lock**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508150753779.png" alt="image-20260508150753779" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508150810537.png" alt="image-20260508150810537" style="zoom:50%;" />
>
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508150844199.png" alt="image-20260508150844199" style="zoom: 50%;" />
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508150937195.png" alt="image-20260508150937195" style="zoom:50%;" />
> >
> > > sharedCount提取state高16位是获取读锁数量；
> > >
> > > ~~~java
> > > //用 firstReader + ThreadLocal 记录每个线程自己持有多少次读锁，实现读锁重入
> > > if (r == 0) {
> > >     // 场景1：当前是第一个获取读锁的线程
> > >     firstReader = current;
> > >     firstReaderHoldCount = 1;
> > > } else if (firstReader == current) {
> > >     // 场景2：第一个读线程重入读锁
> > >     firstReaderHoldCount++;
> > > } else {
> > >     // 场景3：其他线程获取/重入读锁，用ThreadLocal维护计数
> > >     HoldCounter rh = cachedHoldCounter;
> > >     // 缓存的计数器不是当前线程，从ThreadLocal获取
> > >     if (rh == null || rh.tid != getThreadId(current))
> > >         cachedHoldCounter = rh = readHolds.get();
> > >     // 计数器归0，重新绑定到当前线程
> > >     else if (rh.count == 0)
> > >         readHolds.set(rh);
> > >     rh.count++; // 当前线程读锁重入次数+1
> > > }
> > > ~~~
>
> >获取锁失败后，将线程添加到等待队列中，并判断是否为第二结点，如果是说明有资格争抢锁，再次调用tryAcquireShared方法：
> >
> ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508151727199.png" alt="image-20260508151727199" style="zoom:50%;" />
> >
> >> setHeadAndPropagate(node, r)共享模式最核心把当前节点设为新的头节点， 向后传播唤醒：如果后面还有共享类型的等待节点（读线程），会直接唤醒，实现读锁并发；
> >>
> >>  selfInterrupt()补全中断标记，因为`parkAndCheckInterrupt()` 底层调用了 `Thread.interrupted()`：
> >>
> >> - 作用 1：返回线程**是否被中断过**
> >> - 作用 2：**自动清除线程的中断标记**（把 `isInterrupted()` 重置为 `false`）
> >>
> >> 也就是说：线程等锁时被中断 → 唤醒后**中断标记被清空了**，外界感知不到它被中断过。；
> >>
> >> 再次失败后，调用shouldParkAfterFailedAcquire方法，将前驱结点设为-1，并将线程阻塞；
> >
> >> shouldParkAfterFailedAcquire方法第一次执行时，不会返回false，所以就可以再次进入循环，再次尝试争抢锁，第二次执行该方法时，就会返回false，parkAndCheckInterrupt方法就会彻底阻塞线程；

读锁为共享锁、写锁为独占锁：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508152908351.png" alt="image-20260508152908351" style="zoom:50%;" />

**示意图**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508153053397.png" alt="image-20260508153053397" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508153123842.png" alt="image-20260508153123842" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508153154964.png" alt="image-20260508153154964" style="zoom:50%;" />

---

### t1 w.unlock 释放写锁

**源码**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508153403884.png" alt="image-20260508153403884" style="zoom:50%;" />

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508153438001.png" alt="image-20260508153438001" style="zoom:50%;" />
>
>> tryRelease方法返回true说明锁被完成释放，则需要进入if执行唤醒队列中阻塞线程的代码；
>>
>> tryRelease方法返回false说明锁仅释放一次重入，`state>0`，锁仍被当前线程持有；
>>
>> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508153511001.png" alt="image-20260508153511001" style="zoom:50%;" />
>
>> 唤醒线程的方法unparkSuccessor；
>
>> 被唤醒的线程会在doAcquireShared方法中继续运行：
>>
>> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508155219758.png" alt="image-20260508155219758" style="zoom:50%;" />
>
>> > setHeadAndPropagate将已经运行争抢锁成功的线程结点替换为头节点，并检查是否有后继结点、结点是否为共享类型（争抢锁的类型是否为共享），
>> >
>> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508155929856.png" alt="image-20260508155929856" style="zoom:50%;" />
>> >
>> > 如果是共享的则调用doReleaseShared方法，在其中再次唤醒要获取共享类型锁的线程（实现共享类型锁线程能够被连续唤醒），这就是**支持并发读的关键原因**，
>> >
>> > >将头节点状态改为0，防止改动过程中有其他线程进入，发现头结点状态为-1，唤醒后继结点线程，导致二次唤醒：
>> > >
>> > ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508160530368.png" alt="image-20260508160530368" style="zoom:50%;" />

**示意图**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508163628904.png" alt="image-20260508163628904" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508163706666.png" alt="image-20260508163706666" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508163800404.png" alt="image-20260508163800404" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508163844510.png" alt="image-20260508163844510" style="zoom:50%;" />

---

### t2 r.unlock  t3 r.unlock 释放读锁

**源码**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508161019858.png" alt="image-20260508161019858" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508161035657.png" alt="image-20260508161035657" style="zoom:50%;" />
>
> > 可以有多个读锁，所以在释放读锁时，会返回是否已经释放所有读锁：
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508161125173.png" alt="image-20260508161125173" style="zoom:50%;" />
> >
> > > 维护线程级读锁重入计数 → 原子递减全局读锁计数 → 判断是否需要唤醒等待的写线程；
> > >
> > > **if中记录线程级重入次数**
> > >
> > > `firstReader`：缓存第一个获取读锁的线程，直接用变量记录重入次数，避免 `ThreadLocal` 开销。
> > >
> > > 逻辑：
> > >
> > > - 若当前是第一个读线程，且重入次数 = 1：释放最后一次读锁，清空 `firstReader`；
> > > - 否则：仅重入次数 `-1`。
> > >
> > > 如果不是第一个获取读锁的线程：线程最后一次释放读锁时，移除 `ThreadLocal` 中的计数器；正常释放则重入次数 `-1`；
> > >
> > > **for循环中记录全局锁获取次数**
> > >
> > > 读锁是共享模式，多线程可同时释放，循环保证原子性；
>
> >所有读锁已经被释放，调用该方法（同上）：
> >
> ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508161413726.png" alt="image-20260508161413726" style="zoom:50%;" />

**示意图**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508163910120.png" alt="image-20260508163910120" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508163939879.png" alt="image-20260508163939879" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508164006316.png" alt="image-20260508164006316" style="zoom:50%;" />

---

### StampedLock

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508164817601.png" alt="image-20260508164817601" style="zoom:50%;" />

获取锁对象：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508165405609.png" alt="image-20260508165405609" style="zoom: 67%;" />

**缺点**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508170002764.png" alt="image-20260508170002764" style="zoom:50%;" />

---

### Semaphore

信号量，用来限制能同时访问共享资源的线程上限；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508172653528.png" alt="image-20260508172653528" style="zoom:50%;" />

> 创建对象时初始化信号量，当信号量被占满时，其他线程阻塞等待；

**应用：改进数据库连接池**

改进使用享元模式实现并发控制的数据库连接池，提升；

改进点：连接不足时线程阻塞、出现空闲连接时线程阻塞恢复；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508174617419.png" alt="image-20260508174617419" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508174827200.png" alt="image-20260508174827200" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508174927634.png" alt="image-20260508174927634" style="zoom:50%;" />

**原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175256742.png" alt="image-20260508175256742" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175344443.png" alt="image-20260508175344443" style="zoom:50%;" />
>
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175442091.png" alt="image-20260508175442091" style="zoom:50%;" />
> >
> > 由此可见，信号量的设定实际上是将3传给了AQS的state；

**①acquire**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175638721.png" alt="image-20260508175638721" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175717084.png" alt="image-20260508175717084" style="zoom: 50%;" />
>
> > 资源数小于0，阻塞：
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508180341594.png" alt="image-20260508180341594" style="zoom:50%;" />
> >
> > ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175921821.png" alt="image-20260508175921821" style="zoom:50%;" />
> > >
> > >> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508175947987.png" alt="image-20260508175947987" style="zoom:50%;" />
> > >>
> > >> 修改资源数，返回剩余资源数；
>

示意图：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508180543667.png" alt="image-20260508180543667" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260508180600684.png" alt="image-20260508180600684" style="zoom:67%;" />