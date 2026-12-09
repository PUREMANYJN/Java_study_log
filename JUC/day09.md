### 异步模式之工作线程

**定义**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429100904005.png" alt="image-20260429100904005" style="zoom: 50%;" />

**饥饿**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429101209597.png" alt="image-20260429101209597" style="zoom:50%;" />

**创建多少线程池适合**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429101919620.png" alt="image-20260429101919620" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429102918786.png" alt="image-20260429102918786" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429103141724.png" alt="image-20260429103141724" style="zoom:50%;" />

**任务调度线程池（延时执行线程）**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429103632294.png" alt="image-20260429103632294" style="zoom:50%;" />

①Timer

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429103757128.png" alt="image-20260429103757128" style="zoom:50%;" />

> 延时从线程被调用开始计算，只要到达指定延时时间就开始执行，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429104155819.png" alt="image-20260429104155819" style="zoom:50%;" />

②任务调度线程池

延迟执行：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429104816579.png" alt="image-20260429104816579" style="zoom: 67%;" />

> 可以通过控制线程池中线程数解决timer中的缺点，只要将线程数量控制合适，就可以使任务间互不干扰；
>
> 即使只有一个线程，串行执行任务，前一个任务出错也不会影响后续任务执行；

以固定速率执行①：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429105917618.png" alt="image-20260429105917618" style="zoom:67%;" />

> 方法参数包括初始延时时长、循环运行间隔时长（间隔包含上次任务执行时长）；
>
> 当任务执行时长大于循环间隔时长时，以任务执行时长为准；

以固定速率执行②：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429110748076.png" alt="image-20260429110748076" style="zoom:50%;" />

>间隔时长从上次任务结束开始计算（延时时长不包括任务运行时长），
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429110952733.png" alt="image-20260429110952733" style="zoom:50%;" />

**正确处理线程池异常**

延迟执行的线程中出现错误无法被显示出来，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429114647911.png" alt="image-20260429114647911" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429115024929.png" alt="image-20260429115024929" style="zoom:50%;" />

①使用try catch代码块打印异常

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429114748332.png" alt="image-20260429114748332" style="zoom:50%;" />

②使用Future的get方法接收异常

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429115229219.png" alt="image-20260429115229219" style="zoom:50%;" />

**延迟线程执行任务应用**

每周四18点执行任务：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429121542305.png" alt="image-20260429121542305" style="zoom: 67%;" />

---

### Tomcat线程池

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429122421153.png" alt="image-20260429122421153" style="zoom:50%;" />

> 只有Executor用到了线程池；
>
> 不同类型的任务由不同的线程池负责执行；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429122805357.png" alt="image-20260429122805357" style="zoom:50%;" />

**相关配置**

executor的配置优先级高于connector配置；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429123541573.png" alt="image-20260429123541573" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429124036146.png" alt="image-20260429124036146" style="zoom:50%;" />

> 提交任务数大于等于最大线程数时，加入队列，因为线程池已经没有容量再创建救急线程来处理刚提交的任务了；

---

### Fork/Join线程池

**概念**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429150845056.png" alt="image-20260429150845056" style="zoom:50%;" />

**使用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429151743823.png" alt="image-20260429151743823" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429152120769.png" alt="image-20260429152120769" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429152212731.png" alt="image-20260429152212731" style="zoom: 50%;" />

>`fork()`异步提交子任务到线程池，不阻塞当前线程；
>
>`join()`阻塞等待子任务执行完成，并获取其返回结果；
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429151847278.png" alt="image-20260429151847278" style="zoom:50%;" />
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429152037129.png" alt="image-20260429152037129" style="zoom:50%;" />
>
>**根任务MyTask(5)执行（线程池线程处理）**
>
>进入 `compute()` 方法：
>
>1. 判断 `n == 1`？5≠1，进入分支逻辑。
>2. 创建子任务 `MyTask(4)`（记为`t1`）。
>3. 调用 `t1.fork()`：将 `MyTask(4)` 异步提交到线程池，由其他线程执行。
>4. 打印日志：`fork() {5} + {4}`。
>5. 调用 `t1.join()`：阻塞等待 `MyTask(4)` 的执行结果，拿到结果后计算 `5 + 结果`，返回最终值。

**改进**

改进问题：上级任务必须等待下级任务返回的结果，才能继续执行，并行度不高；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429155801301.png" alt="image-20260429155801301" style="zoom:50%;" />

> 使用类似于二分查找的思想，将问题拆分给更多的线程并行执行；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429155918877.png" alt="image-20260429155918877" style="zoom:50%;" />

---

### J.U.C（java并发工具包）

---

### AQS原理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429161027086.png" alt="image-20260429161027086" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260429161232717.png" alt="image-20260429161232717" style="zoom:50%;" />

**实现**

①自定义锁类（包含AQS同步器）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430141647540.png" alt="image-20260430141647540" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430141719846.png" alt="image-20260430141719846" style="zoom:50%;" />

> 实现同步器类：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430142702114.png" alt="image-20260430142702114" style="zoom:50%;" />
>
> > state变量由volatile修饰，所以setState方法可以防止指令重排序，所以将该方法放在后面，并且还可以保证前面方法的修改（将占用线程置为null）对其他线程可见（写屏障前所有普通变量写操作，必须先刷新到主内存）；

②在锁方法中调用同步器类的方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430143021745.png" alt="image-20260430143021745" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430143045612.png" alt="image-20260430143045612" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430143325622.png" alt="image-20260430143325622" style="zoom:50%;" />

>release方法不仅会修改持有线程设为null、将state设为0，还会唤醒阻塞队列中的线程：
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260430143302107.png" alt="image-20260430143302107" style="zoom:50%;" />

