### Monitor（锁）

被翻译为监视器或管程；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413105524698.png" alt="image-20260413105524698" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413105632645.png" alt="image-20260413105632645" style="zoom:50%;" />
>
> mark word中的结构实质变化，存储的记录变为红线内容（monitor存储地址）：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413105943192.png" alt="image-20260413105943192" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413105356572.png" alt="image-20260413105356572" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413105454710.png" alt="image-20260413105454710" style="zoom:50%;" />

**字节码体现**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413110401543.png" alt="image-20260413110401543" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413110710043.png" alt="image-20260413110710043" style="zoom:50%;" />

> 将lock引用复制一份是为解锁做准备（14、15）；

---

### synchronized优化原理

**轻量级锁**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413113349569.png" alt="image-20260413113349569" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413113400729.png" alt="image-20260413113400729" style="zoom:50%;" />

> 双向箭头的含义：
>
> 1、先备份：把对象当前 `Mark Word` 的原始值，复制保存到自己的 `Lock Record` 中；
>
> 2、再修改：尝试把对象 `Mark Word` 替换成当前线程 Lock Record 的内存地址；
>
> 3、同时锁状态标记从 `01（无锁）` → 变为 `00（轻量级锁）`；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413113612937.png" alt="image-20260413113612937" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413113944208.png" alt="image-20260413113944208" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413114356424.png" alt="image-20260413114356424" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413114433997.png" alt="image-20260413114433997" style="zoom:50%;" />

**锁膨胀**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413114648650.png" alt="image-20260413114648650" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413114814577.png" alt="image-20260413114814577" style="zoom:50%;" />

**偏向锁**

如果轻量锁重入，那么每次重入都会将锁对象的mark word与lock record（锁记录）中的指针进行比较，这种比较是由性能损耗的：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413115734307.png" alt="image-20260413115734307" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413115843284.png" alt="image-20260413115843284" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413115931078.png" alt="image-20260413115931078" style="zoom:50%;" />

**偏向锁---偏向状态**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413122329250.png" alt="image-20260413122329250" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413122130040.png" alt="image-20260413122130040" style="zoom:50%;" />

> 禁用偏向锁：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413122847545.png" alt="image-20260413122847545" style="zoom:50%;" />
>
> 减号表示禁用、加号表示启用；

由可偏向转换为不可偏向：

①调用对象的hashCode；

②当有其它线程使用偏向锁对象时，会将偏向锁升级为轻量级锁；

③调用wait/notify，因为只用重量级锁有这个方法，调用后锁会被升级为重量级锁；

**偏向锁---批量重偏向** <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413133537140.png" alt="image-20260413133537140" style="zoom:50%;" />

**偏向锁---批量撤销**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413134242446.png" alt="image-20260413134242446" style="zoom:50%;" />

> 第一次循环t1加锁40次，第二次循环t2加锁40次（前20次都是使用轻量级锁，第20次加锁开始批量重偏向），第三次循环t3加锁40次（第20次加锁开始批量撤销偏向，因为第二次循环的前20次轻量锁就是在撤销第一次循环的20次偏向锁基础上进行，总撤销次数 = 20（第二次）+20（第三次前 20 次）= 40 次）；

**锁消除**

即时编译器会对字节码文件进行运行优化，其中一个优化就是对锁进行消除，具体就是当检测到加锁没意义时，会删除锁：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413144226626.png" alt="image-20260413144226626" style="zoom:50%;" />

> 两个方法性能相近；

---

### wait/notify

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413144703049.png" alt="image-20260413144703049" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413144740993.png" alt="image-20260413144740993" style="zoom:50%;" />

**原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413145026987.png" alt="image-20260413145026987" style="zoom:50%;" />

**API介绍**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413145243277.png" alt="image-20260413145243277" style="zoom:50%;" />

> obj是锁对象；
>
> 当有多个线程处于wait状态时，notify()会随机唤醒一个；
>
> 带参数的wait方法，参数是为了限制等待时间，超时后线程会继续向下执行：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413150125124.png" alt="image-20260413150125124" style="zoom:50%;" />

**wait notify的正确使用姿势**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413150543306.png" alt="image-20260413150543306" style="zoom:50%;" />

问题1：由于是随机唤醒，那么可能导致notify唤醒不需要被唤醒的线程：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260413153757595.png" alt="image-20260413153757595" style="zoom:50%;" />

> ①可以使用notifyAll()唤醒，将所有线程唤醒，让它们判断执行条件是否满足；
>
> ②可以在线程中将判断条件嵌入while循环中，被唤醒后，发现执行条件不满足继续进入wait状态，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422102027221.png" alt="image-20260422102027221" style="zoom: 50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422102247208.png" alt="image-20260422102247208" style="zoom:50%;" />

---

### 设计模式--保护性暂停

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422102604711.png" alt="image-20260422102604711" style="zoom:50%;" />

代码实现：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422105742642.png" alt="image-20260422105742642" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422110025387.png" alt="image-20260422110025387" style="zoom: 50%;" />

> 该模式与join的区别，线程在等待结果的同时还可以执行其他任务，等待结果的变量可以设置为局部的（list）；

增加线程等待时长控制：

**<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422112544332.png" alt="image-20260422112544332" style="zoom:50%;" />**

> 不直接使用wait中的时间参数控制超时，是因为无法统计总等待时长，`wait(时长)` 表示本次最多等待多久；
>
> wait中的超时参数设置逻辑，线程等待过程中出现虚假唤醒，导致进入循环后再次等待时长超过剩余时间，进而导致等待超时；
>
> wait的线程被唤醒后，会继续执行暂停行后的代码，所以会一直在循环中，经历时间不会被重置；

**join原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422113526863.png" alt="image-20260422113526863" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422113814163.png" alt="image-20260422113814163" style="zoom:50%;" />
>
> 传入值为0，则一直等待线程代码运行结束；
>
> 这里的wait是让主线程等待，不是让调用join函数的线程等待；
>
> isAlive是判断调用join方法的线程是否存活；

**上述模式扩展**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422115529865.png" alt="image-20260422115529865" style="zoom:50%;" />

代码实现：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422162700210.png" alt="image-20260422162700210" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422163518036.png" alt="image-20260422163518036" style="zoom:50%;" />
>
> 类中添加方法，可以让Postman获取到集合中的”邮箱“，使用remove是因为map容器中的GuardedObject只需要提供给Postman使用，它使用之后就不会再被用到，所以被获取的同时需要删除；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422162506398.png" alt="image-20260422162506398" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422165219889.png" alt="image-20260422165219889" style="zoom:50%;" />

---

### 异步模式--生产者/消费者

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422165759495.png" alt="image-20260422165759495" style="zoom:50%;" />

> 与上面的同步模式功能一致，都是实现线程间的消息传递；

其中消息队列的代码实现：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422171317987.png" alt="image-20260422171317987" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422171420813.png" alt="image-20260422171420813" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422172526013.png" alt="image-20260422172526013" style="zoom:50%;" />

---

### Park & Unpark

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422172927114.png" alt="image-20260422172927114" style="zoom:50%;" />

**现象**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422173400919.png" alt="image-20260422173400919" style="zoom:50%;" />

> unpark提前执行会导致park效；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422173645766.png" alt="image-20260422173645766" style="zoom:50%;" />

**原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422175304904.png" alt="image-20260422175304904" style="zoom:50%;" />

> 条件变量就是_cond；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422175827570.png" alt="image-20260422175827570" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422175940287.png" alt="image-20260422175940287" style="zoom:50%;" />

线程运行中调用unpark方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260422180127443.png" alt="image-20260422180127443" style="zoom:50%;" />

> 这就导致的park方法失效；

