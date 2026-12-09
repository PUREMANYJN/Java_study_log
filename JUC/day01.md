### 进程与线程

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409171703019.png" alt="image-20260409171703019" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409171714819.png" alt="image-20260409171714819" style="zoom:50%;" />

----

### 并行和并发

**并发**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409172947220.png" alt="image-20260409172947220" style="zoom:50%;" />

**并行**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409173156251.png" alt="image-20260409173156251" style="zoom: 33%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409173324160.png" alt="image-20260409173324160" style="zoom:50%;" />

**同步异步**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409174159581.png" alt="image-20260409174159581" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409175400168.png" alt="image-20260409175400168" style="zoom:50%;" />

---

### Java线程

**创建线程方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409175745870.png" alt="image-20260409175745870" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409180109215.png" alt="image-20260409180109215" style="zoom: 50%;" />

> 使用lambda精简代码：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260409180444660.png" alt="image-20260409180444660" style="zoom:50%;" />

**方法一、二原理：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410133431875.png" alt="image-20260410133431875" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410133447681.png" alt="image-20260410133447681" style="zoom:50%;" />
>
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410133523337.png" alt="image-20260410133523337" style="zoom: 50%;" />
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410133613433.png" alt="image-20260410133613433" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410133304941.png" alt="image-20260410133304941" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410133754709.png" alt="image-20260410133754709" style="zoom:50%;" />>

> ![image-20260410134553240](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410134553240.png)
>
> > ![image-20260410134606065](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410134606065.png)
> >
> > Future接口中的get方法用于返回线程运行结果；

> 不使用lambda表达式写法：
>
> ![image-20260410134159068](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410134159068.png)

**查看进程线程方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410192635082.png" alt="image-20260410192635082" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410192654211.png" alt="image-20260410192654211" style="zoom:50%;" />

> ![image-20260410193405553](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410193405553.png)

**线程运行原理**

![image-20260410200253210](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410200253210.png)

> 程序计数器精准定位当前线程要执行的代码行；
>
> 每个方法对应一个栈帧，方法执行完毕后，执行返回地址指向的代码，然后对应栈帧就会被释放；
>
> 方法区，存储类的字节码、方法源码逻辑（图中就是 `main`、`method1`、`method2` 的代码），是所有线程共享的静态区域，存放结构、方法代码、常量、静态变量等；
>
> 每个线程都有一个栈，用于存储栈帧； 

**线程上下文切换**

![image-20260410202659453](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410202659453.png)

---

### 常见方法

![image-20260410203235134](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410203235134.png)![image-20260410203442084](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410203442084.png)

**①start与run**

使用run，就是使用main线程启用子线程并执行，也就是说main线程的执行会被影响，

![image-20260410204927540](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410204927540.png)

使用start，使用单独线程执行，main线程的执行不会被干扰，

![image-20260410205014939](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410205014939.png)

> start前后线程状态：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410205124079.png" alt="image-20260410205124079" style="zoom:50%;" />

**②sleep与yield**

![image-20260410210108427](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260410210108427.png)

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411143954252.png" alt="image-20260411143954252" style="zoom:50%;" />
>
>TimeUnit的可读性体现在将sleep的时间单位也设置出来；

> 二者区别，调度器可能把cpu的时间片分配给Runnable状态（就绪）的线程，但是不会给Timed Waiting状态（阻塞）的线程；

**③防止cpu占用100%**

![image-20260411145946557](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411145946557.png)

**④线程优先级**

![image-20260411145008934](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411145008934.png)

设置方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411145259404.png" alt="image-20260411145259404" style="zoom: 67%;" />

**⑤join方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411151221281.png" alt="image-20260411151221281" style="zoom:50%;" />

> 主线程中获取不到t1线程中的r值，因为t1sleep时，主线程已经完成日志打印；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411151354846.png" alt="image-20260411151354846" style="zoom: 50%;" />

> 主线程可以打印出10，因为join是等待t1线程结束后，主线程才会继续运行；

实现同步，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411151704668.png" alt="image-20260411151704668" style="zoom:50%;" />

有时效的join，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411152336352.png" alt="image-20260411152336352" style="zoom:50%;" />

**⑥interrupt方法**

打断sleep、wait、join的线程，这三种方法都会使线程立即进入阻塞状态，打断后线程都会抛出InterruptedException异常，然后打断标记会被清除（该标记在调用interrupt时会被置为true，线程被成功打断后，打断标记会被置为false）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411154057867.png" alt="image-20260411154057867" style="zoom:50%;" />

打断正常线程时，线程不会停止运行（打断标记被置为true），必须在线程中添加判断逻辑，判断isTnterrupted的值，然后进行停止线程：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411153940653.png" alt="image-20260411153940653" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411162230787.png" alt="image-20260411162230787" style="zoom:50%;" />

> 会清除指的是，方法返回值后，会将打断标记置为false；

**⑦interrupt打断park线程**

线程被park后，代码会暂停执行，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411164132081.png" alt="image-20260411164132081" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411164154717.png" alt="image-20260411164154717" style="zoom:50%;" />

打断标记被置为true后，park就会失效：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411164428755.png" alt="image-20260411164428755" style="zoom: 50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411164441938.png" alt="image-20260411164441938" style="zoom:50%;" />

可以使用interrupted方法返回打断标记，因为它返回值后会清除打断标记（置为false）；

**⑧过时方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411164720168.png" alt="image-20260411164720168" style="zoom:50%;" />

**⑨主线程与守护线程**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411165645112.png" alt="image-20260411165645112" style="zoom:50%;" />

将线程设置为守护线程，线程运行前执行：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411170021599.png" alt="image-20260411170021599" style="zoom:50%;" />

![image-20260411170128474](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411170128474.png)

---

### 设计模式

**两阶段终止模式**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411155649433.png" alt="image-20260411155649433" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411155738730.png" alt="image-20260411155738730" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411160248217.png" alt="image-20260411160248217" style="zoom: 50%;" />

代码实现：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411161506966.png" alt="image-20260411161506966" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411161439575.png" alt="image-20260411161439575" style="zoom:50%;" />

> current就是监控线程本身；
>
> 重新设置打断标记，是因为Thread.sleep()，执行过程中被打断，会导致线程的isInterrupted被置为false，进而导致线程下次循环时跳过无法进入"料理后事"阶段；

---

### 线程状态

**五种状态**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411170432901.png" alt="image-20260411170432901" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411171945391.png" alt="image-20260411171945391" style="zoom:50%;" />

**六种状态**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411172156480.png" alt="image-20260411172156480" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411172849484.png" alt="image-20260411172849484" style="zoom:50%;" />

> 使用线程名.getState()获取线程信息；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411173620776.png" alt="image-20260411173620776" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411173641779.png" alt="image-20260411173641779" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411173723517.png" alt="image-20260411173723517" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411173746779.png" alt="image-20260411173746779" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260411173516585.png" alt="image-20260411173516585" style="zoom:50%;" />

> t6争取的锁一直被t4占用，所以t6陷入阻塞；