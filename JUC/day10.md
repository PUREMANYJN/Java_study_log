### ReentrantLock原理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430145245952.png" alt="image-20260430145245952" style="zoom:50%;" />

> 下面的类继承上面的类；

**非公平锁实现原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430145615385.png" alt="image-20260430145615385" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430145910436.png" alt="image-20260430145910436" style="zoom: 50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430145842900.png" alt="image-20260430145842900" style="zoom:50%;" />
>
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430150410654.png" alt="image-20260430150410654" style="zoom: 50%;" />
> >
> > > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430151101862.png" alt="image-20260430151101862" style="zoom:50%;" />
> > >
> > > > waitStatus为-1，指的是该结点需要唤醒自己的后继结点；
> > > >
> > > > 第一次执行shouldParkAfterFailedAcquire方法时，将前驱结点的waitStatus改为-1，返回false，为了再次进入循环执行尝试获取锁，这次获取锁失败后，到shouldParkAfterFailedAcquire的位置，该方法就会返回true，进入线程阻塞方法（也就是说第一个线程进入阻塞队列后，一共会有两次获取锁的机会）；
> > >
> > > >将当前线程阻塞，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430151523587.png" alt="image-20260430151523587" style="zoom:50%;" />
> > >
> > > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430152535452.png" alt="image-20260430152535452" style="zoom: 50%;" />
> > >
> > > ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430152810349.png" alt="image-20260430152810349" style="zoom: 50%;" />
> > >
> > > > 占有锁的线程释放锁逻辑：
> > > >
> > > > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430153428688.png" alt="image-20260430153428688" style="zoom:50%;" />
> > > >
> > > > > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430153556409.png" alt="image-20260430153556409" style="zoom:50%;" />
> > > > >
> > > > > > 唤醒头结点的后继结点：
> > > > > >
> > > > > > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430153823532.png" alt="image-20260430153823532" style="zoom:50%;" />
> > > > > >
> > > > > > > for循环中反向遍历链表，进入循环的条件：
> > > > > > >
> > > > > > > ①`node.next == null`，并发场景下，新节点刚加入等待队列，`prev`前驱指针已赋值，但`next`后继指针还未初始化，正向找不到后继；
> > > > > > >
> > > > > > > ②`s.waitStatus > 0`：`node.next` 对应的节点是取消状态（CANCELLED，线程中断 / 超时放弃竞争锁），不能唤醒；
> > >
> > > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430153936260.png" alt="image-20260430153936260" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430154459424.png" alt="image-20260430154459424" style="zoom: 50%;" />

**可重入原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430154912340.png" alt="image-20260430154912340" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430154928899.png" alt="image-20260430154928899" style="zoom:50%;" />

> 通过对state值的加减控制锁的重入和释放，释放锁时，返回是彻底释放还是仅释放一次重入锁；
>
> 释放锁方法的返回值标识锁是否完全释放；

**可打断原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430160630604.png" alt="image-20260430160630604" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430161452429.png" alt="image-20260430161452429" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430161327017.png" alt="image-20260430161327017" style="zoom: 33%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430161512204.png" alt="image-20260430161512204" style="zoom:50%;" />

> 不可打断：线程进入 AQS 队列阻塞抢锁时，即使收到中断信号，也不会放弃抢锁，只是把中断状态标记为 `true`，继续排队等待，直到成功获取锁之后，再响应这次中断；
>
> 可打断：线程阻塞抢锁期间，一旦收到中断信号，立刻停止抢锁，直接抛出 `InterruptedException` 异常，退出等待、放弃获取锁；
>
> 线程争抢锁失败 park 等待：是正常排队休眠，等锁释放了再抢；打断是指，外部调用`interrupt()`强制打断当前线程的运行；

**公平锁原理**

非公平锁实现，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430161619942.png" alt="image-20260430161619942" style="zoom:50%;" />

公平锁实现，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430161700476.png" alt="image-20260430161700476" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430161748269.png" alt="image-20260430161748269" style="zoom:50%;" />
>
> > `(s = h.next) == null`判断队列是否处于入队中间状态，新节点入队时，AQS 不是一步完成的，分为两步：
> >
> > 1. **CAS 修改 tail 指针**：将队列的 `tail` 指针更新为即将入队的新节点。
> > 2. **修改原 tail 的 next 指针**：把原来的 `tail`（即 `head`）的 `next` 指向新节点。
> >
> > 在**步骤 1 完成、步骤 2 还没执行**的间隙，队列会出现一个特殊状态：
> >
> > `tail` 已经指向新节点（所以 `h != t`），但 `head.next` 还是 `null`（原 tail 的 next 还没更新），此时 `(s = h.next) == null` 会返回 `true`，表示，队列正在有节点入队，但还没完全就绪，本质上已经有线程在排队了，当前线程不能插队，必须视为有前驱节点；

**条件变量实现原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430163216002.png" alt="image-20260430163216002" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430165212851.png" alt="image-20260430165212851" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430165316855.png" alt="image-20260430165316855" style="zoom:50%;" />
>
> > 将重入的state数值一次清零；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430165655564.png" alt="image-20260430165655564" style="zoom:50%;" />

![image-20260430165806927](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430165806927.png)

signal流程（调用signal方法），唤醒在ConditionObject中的await线程，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430170030246.png" alt="image-20260430170030246" style="zoom: 50%;" />

> 第一个if判断调用signal的线程是不是锁的持有者；
>
> ![image-20260430170223039](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430170223039.png)
>
> ![image-20260430170553830](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430170553830.png)
>
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430170712514.png" alt="image-20260430170712514" style="zoom:50%;" />
> >
> > > enq方法将线程结点加入等待队列，返回的是结点的前驱结点；

---

### ReentrantReadWriteLock（读写锁）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430171316858.png" alt="image-20260430171316858" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430171648153.png" alt="image-20260430171648153" style="zoom:50%;" />

> 读写锁需要分别获取；
>
> 线程并发调用读操作不会产生阻塞；
>
> 并发调用读写操作会产生阻塞，必须等到读操作执行完毕写操作才能执行；
>
> 写写操作也是互斥的；