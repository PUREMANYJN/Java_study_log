### 线程状态转换

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423150250021.png" alt="image-20260423150250021" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423150301081.png" alt="image-20260423150301081" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423150610347.png" alt="image-20260423150610347" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423153403126.png" alt="image-20260423153403126" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423153851740.png" alt="image-20260423153851740" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423154128181.png" alt="image-20260423154128181" style="zoom:50%;" />

---

### 多把锁

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423154825120.png" alt="image-20260423154825120" style="zoom:50%;" />

**一个对象锁：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423155026246.png" alt="image-20260423155026246" style="zoom:50%;" />

**多个对象锁：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423154925727.png" alt="image-20260423154925727" style="zoom:50%;" />

> 缺点，如果一个线程需要同时获取多把锁，就容易发生死锁；

---

### 活跃性

**死锁**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423155448681.png" alt="image-20260423155448681" style="zoom:50%;" />

定位死锁：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423155704376.png" alt="image-20260423155704376" style="zoom:50%;" />

> jstack 进程号；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423160000871.png" alt="image-20260423160000871" style="zoom: 67%;" />

哲学家就餐问题（导致死锁）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423161514396.png" alt="image-20260423161514396" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423162204502.png" alt="image-20260423162204502" style="zoom:50%;" />
>
> 运行时会产生问题，每个哲学家手里都拿着一支筷子，都在等对方放下筷子；

**活锁**

两个线程不断互相修改对方的结果，导致永远无法结束运行：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423162446968.png" alt="image-20260423162446968" style="zoom: 67%;" />

**饥饿**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423163237518.png" alt="image-20260423163237518" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423163451002.png" alt="image-20260423163451002" style="zoom:50%;" />

死锁可以使用顺序加锁方案解决：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423162934934.png" alt="image-20260423162934934" style="zoom:50%;" />

> 顺序加锁的核心规则：规定所有线程必须先拿对象A的锁再拿对象B的锁；
>
> 这种方案就容易产生饥饿问题，就是线程2可能得到锁的机会会变得很低；

-----

### ReentrantLock

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423165002339.png" alt="image-20260423165002339" style="zoom:50%;" />

> 公平锁可以防止线程饥饿；
>
> 条件变量就相当于同步代码块中的waitSet，线程运行条件不满足时的等待区域；

**基本语法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423165409678.png" alt="image-20260423165409678" style="zoom:50%;" />

> 获取锁代码在try块外面或里面效果一致；
>
> 以上代码中的获取锁，获取的就是对象reentrantLock的锁；
> 成功获取到锁后才执行临界区代码；

**可重入**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423165557207.png" alt="image-20260423165557207" style="zoom:50%;" />

**可打断**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423170458079.png" alt="image-20260423170458079" style="zoom:50%;" />

> 在其他线程中使用t1.interrupt()，就可以打断t1的执行（如果不使用lockInterruptibly方法获取锁，则无法被打断）；

**锁超时**

使用tryLock方法获取锁，获取失败直接放弃，不进入waitSet等待，返回布尔值，可添加超时时间，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423171824789.png" alt="image-20260423171824789" style="zoom:50%;" />

> 在设置的超时时间内，不断尝试获取锁；

解决哲学家就餐问题：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423173423468.png" alt="image-20260423173423468" style="zoom:50%;" />

> 会死锁；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423173402316.png" alt="image-20260423173402316" style="zoom:50%;" />

> 不会死锁，如果不是同时获得两个筷子就立即放弃已经拿到的筷子，并且**不会阻塞等待**；

> 将筷子类需要继承ReentrantLock；

**公平锁**

ReentrantLock默认不公平，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423174515596.png" alt="image-20260423174515596" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423173951844.png" alt="image-20260423173951844" style="zoom:50%;" />

> 可以将布尔值设为true，实现公平锁，按照进入阻塞队列的顺序获取锁；
>
> 公平锁一般没有必要，会降低并发度；

**条件变量**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423174345304.png" alt="image-20260423174345304" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423174826325.png" alt="image-20260423174826325" style="zoom:50%;" />

使用示例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423175054518.png" alt="image-20260423175054518" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423175241565.png" alt="image-20260423175241565" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423175552358.png" alt="image-20260423175552358" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260423175445766.png" alt="image-20260423175445766" style="zoom: 50%;" />

> 图中代码使用signal唤醒线程；
>
> 还可以使用方法signalAll唤醒休息室中所有线程；

