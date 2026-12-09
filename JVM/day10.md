### 内存模型-可见性

**问题：退不出的循环**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402145546988.png" alt="image-20260402145546988" style="zoom:50%;" />

**问题原因**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402145734669.png" alt="image-20260402145734669" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402145911442.png" alt="image-20260402145911442" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402145945719.png" alt="image-20260402145945719" style="zoom:50%;" />

**解决方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402150042783.png" alt="image-20260402150042783" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402150222489.png" alt="image-20260402150222489" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402151450883.png" alt="image-20260402151450883" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402151657122.png" alt="image-20260402151657122" style="zoom:50%;" />
>
> > 因为printIn()中添加了synchronized关键字：
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402151920818.png" alt="image-20260402151920818" style="zoom:50%;" />

---

### 内存模型-有序性

**问题**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402154851667.png" alt="image-20260402154851667" style="zoom:50%;" />

> 异常情况，r1的值为0，线程2先跳过num = 2，直接执行ready = true，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402155023490.png" alt="image-20260402155023490" style="zoom:50%;" />
>
> 这种现象叫做**指令重排**，是JIT编译器在运行时的一些优化；

**解决方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402160417480.png" alt="image-20260402160417480" style="zoom:50%;" />

> 结果不会意外的出现0；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260406163331224.png" alt="image-20260406163331224" style="zoom:50%;" />
>
> > volatile写/读，指的是对volatile修饰变量的写/读；

**有序性理解**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402160628563.png" alt="image-20260402160628563" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402163020663.png" alt="image-20260402163020663" style="zoom:50%;" />

> 两次检查实例对象是否为空，可以实现懒惰实例化、首次使用方法时，才使用同步锁加锁，后续不需要加锁；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402163845629.png" alt="image-20260402163845629" style="zoom:50%;" />

> 问题产生的根本原因还是指令重排，可以为变量INSTANCE添加volatile修饰即可解决问题；

---

### 内存模型-happens before

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402164308244.png" alt="image-20260402164308244" style="zoom:50%;" />

>t2的输出为10；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402164510787.png" alt="image-20260402164510787" style="zoom: 50%;" />

> 线程可以读到其他线程对volatile变量的写，即t2的输出为10；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402170804863.png" alt="image-20260402170804863" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402170958564.png" alt="image-20260402170958564" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402171228545.png" alt="image-20260402171228545" style="zoom:50%;" />        

>Thread.yield()，让当前正在执行的线程，主动让出 CPU 的执行权（CPU 时间片），让线程调度器重新调度一次线程，是 main 主线程主动让出 CPU，让调度器在 main 线程 和 t2 线程 之间重新随机选一个运行（调度器会从 **当前所有处于【就绪态】的线程（线程2，因为它还在运行）** 中，**随机挑选一个** 重新运行，**不指定任何特定线程**）；
>
>运行结果是10 10；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402172514511.png" alt="image-20260402172514511" style="zoom:50%;" />

> 变量指的是成员变量或静态变量；
>
> hb指的就是happens-before规则，eg：x hb-> y，指的是线程x的写操作对线程y的读操作可见；

---

### CAS与原子类

**CAS**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402174232061.png" alt="image-20260402174232061" style="zoom:50%;" />

> compareAndSwap将结果赋值给旧值，同时将旧值与共享变量当前值做比较，如果一致则赋值成功，否则返回false不赋值；
>
> 重新尝试时，需要重新读取共享变量，获取最新旧值；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402174733428.png" alt="image-20260402174733428" style="zoom:50%;" />

CAS思想实现整数共享数据保护：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402174946115.png" alt="image-20260402174946115" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402175409345.png" alt="image-20260402175409345" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402175504524.png" alt="image-20260402175504524" style="zoom:50%;" />

> unsafe.compareAndSwapInt()，第一个参数是当前的DataContainer对象，第二个参数为具体的偏移量（指定针对的是哪个字段）；
>
> increase和decrease是自增自减操作；
>
> 静态代码块中，通过反射获取到Unsafe对象、获取要保护的对象的属性的偏移量；

**乐观锁和悲观锁**

**<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403093559871.png" alt="image-20260403093559871" style="zoom:50%;" />**

**原子操作类**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403093844982.png" alt="image-20260403093844982" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403093903019.png" alt="image-20260403093903019" style="zoom:50%;" />

> 输出为0；
>
> 实现整数信息的线程安 全；
>
> cas需要volatile的支持，因为每次比较时需要volatile来保证比较变量的可见性；

