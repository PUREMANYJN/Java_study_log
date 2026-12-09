### 自定义线程池

**线程池实现**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427101040879.png" alt="image-20260427101040879" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427102030483.png" alt="image-20260427102030483" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427102327707.png" alt="image-20260427102327707" style="zoom:50%;" />
>
> > `Worker` 类继承自 `Thread`，是线程池里的工作线程单元，核心作用是执行任务 + 实现线程复用 + 维护线程池的线程生命周期；
>>
> > 添加超时等待，等待过一定时长就退出，移除线程，
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427110045327.png" alt="image-20260427110045327" style="zoom:50%;" />
>
> > 同步代码块中，将无任务可执行的线程从线程集合中移除；

**线程池使用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427105220679.png" alt="image-20260427105220679" style="zoom:50%;" />

> 使用拉姆达表达式，是因为execute方法的参数Runnable是函数式接口；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427105640938.png" alt="image-20260427105640938" style="zoom:50%;" />

**情况1：阻塞队列满且线程都在运行**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427110642696.png" alt="image-20260427110642696" style="zoom:50%;" />

> 这时任务就无法加入任务队列，陷入等待（刚空出的位置已经被其他线程的任务占用），导致主线程卡住，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427111011991.png" alt="image-20260427111011991" style="zoom:50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427111236349.png" alt="image-20260427111236349" style="zoom:50%;" />

①可以为阻塞添加方法添加超时控制，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427111528068.png" alt="image-20260427111528068" style="zoom:50%;" />

②队列满时，让调用者选择应对策略，将这些策略抽象为一个接口中的抽象方法，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427112843313.png" alt="image-20260427112843313" style="zoom:50%;" />

将拒绝策略作为一个线程池属性，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427113245949.png" alt="image-20260427113245949" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427113515615.png" alt="image-20260427113515615" style="zoom:50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427113546718.png" alt="image-20260427113546718" style="zoom:50%;" />

执行任务时，根据拒绝规则执行，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427113645200.png" alt="image-20260427113645200" style="zoom:50%;" />

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427113417119.png" alt="image-20260427113417119" style="zoom:50%;" />
>
>> rejectPolicy.reject()执行的内容就是线程池初始化时传入的拉姆达表达式，
>>
>> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427114951140.png" alt="image-20260427114951140" style="zoom:50%;" />

---

### ThreadPoolExecutor

这是jdk提供的线程池实现；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427115149711.png" alt="image-20260427115149711" style="zoom:50%;" />

**线程池状态**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427115531507.png" alt="image-20260427115531507" style="zoom:50%;" />

> 将状态和数量存在一个原子变量中，是因为
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427115804943.png" alt="image-20260427115804943" style="zoom:50%;" />

**构造方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427121356646.png" alt="image-20260427121356646" style="zoom:50%;" />

> 核心线程一直存在，救急线程有生存时间；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427123124411.png" alt="image-20260427123124411" style="zoom: 50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427122914700.png" alt="image-20260427122914700" style="zoom: 50%;" />

**工厂方法：JDK Executors类中提供的创建各种用途的线程池方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427123739632.png" alt="image-20260427123739632" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427123936800.png" alt="image-20260427123936800" style="zoom: 50%;" />
>
> 还可以自定义线程工厂，为线程取名字，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427124547700.png" alt="image-20260427124547700" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427150945761.png" alt="image-20260427150945761" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427151302369.png" alt="image-20260427151302369" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427151923889.png" alt="image-20260427151923889" style="zoom:50%;" />

> 使用该线程池执行任务有补救措施：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427151956864.png" alt="image-20260427151956864" style="zoom:50%;" />
>
> > 2和3会被新创建的线程执行；

**提交任务**

①方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427153108875.png" alt="image-20260427153108875" style="zoom:50%;" />

实例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427153334498.png" alt="image-20260427153334498" style="zoom: 67%;" />

> 主线程获取线程池中线程的运行返回结果；

②方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427155423858.png" alt="image-20260427155423858" style="zoom:50%;" />

实例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427155725660.png" alt="image-20260427155725660" style="zoom:50%;" />

> Future<String>，这里的 `<String>` 是泛型参数，它的作用是：明确指定这个 `Future` 对应的异步任务，最终会返回的结果类型；

③方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427155956633.png" alt="image-20260427155956633" style="zoom:50%;" />

实例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427160314517.png" alt="image-20260427160314517" style="zoom:50%;" />

> 日志打印出2；

**关闭线程池**

①

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427161422452.png" alt="image-20260427161422452" style="zoom:50%;" />

> 不会阻塞调用线程执行：调用shutdown方法的线程不会阻塞等待线程池中剩余线程执行结束，而是会继续执行后续代码；
>
> 队列中等待的任务也会被执行；

②shutdownNow

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427161618848.png" alt="image-20260427161618848" style="zoom:50%;" />

③

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260427161858072.png" alt="image-20260427161858072" style="zoom:50%;" />

> 使用awaitTermination方法可以使调用shutdown的线程等待指定时间；

