### 运行时常量池

![image-20260321100912435](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321100912435.png)

> 字面量就是字符串、数字常量；
>
> 常量池（硬盘）、运行时常量池（元空间）每个类独一份，字符串常量池（堆内存）全局共享；
>
> > 常量池：字面量（字符串、数字常量），符号引用(类名、方法名、字段名、描述符)；
> >
> > 运行时常量池：符号引用、解析后的直接引用（内存地址）、编译期字面量；
> >
> > 字符串常量池：堆中 String 对象的引用，用于字符串复用；

**常量池、运行时常量池和StringTable（字符串常量池）的关系：**

编译时，常量池产生并存放到硬盘中；类加载时，常量池中的信息，都会被加载到运行时常量池中，这时a b ab都是常量池中的符号，还没有变为java对象；运行阶段，ldc #2 会把a符号变为"a"字符对象（从StringTable中找"a"字符对象，如果有则直接返回池中引用，如果没有就放入其中）；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321101905495.png" alt="image-20260321101905495" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321101958111.png" alt="image-20260321101958111" style="zoom:50%;" />

![image-20260321101825276](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321101825276.png)

**经典面试题：**

①

![image-20260321103114827](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321103114827.png)

![image-20260321103136605](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321103136605.png)

> (s3==s4)的结果为false，因为s3在StringTable中，s4是new出来的，在堆中；

②

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321103925356.png" alt="image-20260321103925356" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321103907524.png" alt="image-20260321103907524" style="zoom: 50%;" />

> "ab"已经被放入StringTable中，所以s5可以直接在其中找到"a"+"b"，所以s5 == s3；

变量相加时，运行期间其值可能发生修改，因此使用new方式进行动态拼接；

**StringTable特性**

![image-20260321110932225](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321110932225.png)

>1.8中，放入串池的方式是将对象的引用存入串池；
>
>1.6中s.intern()，由于s会被拷贝一份到StringTable中，所以s与StringTalble中的数据就不一样；

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321105737790.png" alt="image-20260321105737790" style="zoom:200%;" />
>
>返回的是刚放入串池的对象，s2为"ab"，如果串池中已经有"ab"，同样返回"ab"，但是s.intern()，就不会生效，s依然在堆中；如果串池中没有"ab"，则s.intern()生效，s的引用会被放入串池，s==s2；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321112818306.png" alt="image-20260321112818306" style="zoom:50%;" />

> false、true、true、false

**StringTable位置：**

![image-20260321113708441](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321113708441.png)

> 由于1.6中的StringTable在**永久代**中，当StringTable中存储过多常量时，会导致永久代内存不足，所以1.8将StringTable移到**堆**中；

自定义永久代内存，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321114200981.png" alt="image-20260321114200981" style="zoom:50%;" />

永久代内存不足报错，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321114934972.png" alt="image-20260321114934972" style="zoom:50%;" />

1.8中，StringTable内存不足，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321115256904.png" alt="image-20260321115256904" style="zoom:50%;" />

**StringTable垃圾回收：**

自定义参数设置，

![image-20260321115535851](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321115535851.png)

> ①设置堆内存最大值；
>
> ②打印字符串表（StringTable）统计信息，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321120047717.png" alt="image-20260321120047717" style="zoom:50%;" />
>
> >包括桶个数、键值对个数、字符串常量个数等；
>
> ③打印垃圾回收消息信息：
>
> ![image-20260321120433842](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321120433842.png)
>
> > 当内存分配失败（内存紧张）时，触发垃圾回收；

**StringTable性能调优：**

StringTable（字符串常量池）的核心使命是快速判断字符串是否存在、快速复用字符串，因此HotSpot（ 全世界最主流的Java 虚拟机实现）选择了哈希表作为底层数据结构，所以调优的关键是针对其哈希桶子的个数进行优化，哈希桶过少时，数据存储进入StringTable会变慢；

考虑将字符串对象是否入池，当有大量字符串具有相同部分时，可以避免字符串的相同部分重复存储，从而降低内存占用；

---

### 直接内存directBuffer

定义：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321153016549.png" alt="image-20260321153016549" style="zoom: 50%;" />

> NIO是一种非阻塞IO模型；

**使用直接内存读写性能高的原因：**

①使用普通内存读写流程，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321153919550.png" alt="image-20260321153919550" style="zoom:33%;" />

> cpu从用户态切换为内核态，因为java需要调用操作系统的接口才能操作磁盘中的文件；
>
> 整个过程中，内存需要存储两份读写的数据（一份在系统内存、一份在堆内存）；

②使用directBuffer读写流程，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321154647319.png" alt="image-20260321154647319" style="zoom: 33%;" />

> 直接内存是Java和系统共享的内存，与普通内存相比，可以减少一份拷贝的数据，所以速度很快；

**直接内存溢出：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321155810250.png" alt="image-20260321155810250" style="zoom:50%;" />

> 红线上的函数用于在直接内存中分配100MB数据；
>
> 直接内存溢出警告：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321155908175.png" alt="image-20260321155908175" style="zoom:50%;" />

**直接内存释放：**

方法①：只要先将内存的引用置为null，就可以使用System.gc()，实现对直接内存的释放；

方法②：使用unsafe对象，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321161041509.png" alt="image-20260321161041509" style="zoom:50%;" />

> 分配和释放都需要实用unsafe对象实现才行；

unsafe对象与ByteBuffer的关联，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321162041666.png" alt="image-20260321162041666" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321162103563.png" alt="image-20260321162103563" style="zoom:50%;" />
>
> > 该方法的构造器中调用unsafe的分配直接内存方法，
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321162248409.png" alt="image-20260321162248409" style="zoom:50%;" />
> >
> > >在对象Cleaner中，关联了一个回调任务（DirectByteBuffer被java回收以后执行），该回调任务中主动调用了释放直接内存的方法，
> > >
> > ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321162329838.png" alt="image-20260321162329838" style="zoom:50%;" />

总结：![image-20260321162857908](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321162857908.png)

**禁用显式回收：**

①设置方法，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321163141386.png" alt="image-20260321163141386" style="zoom:50%;" />

②显式的垃圾回收，就是System.gc()，它属于Full GC，回收范围大，对性能影响大，禁用显式回收就是为了防止这种性能影响；

③禁用显式回收对直接内存的影响：只有当真正的垃圾回收发生时，对直接内存回收才会进行，可能导致直接内存占用较大；

为了直接内存占用较大可以使用unsafe对象调用freeeMemory方法释放直接内存；

---

### 垃圾回收

**如何判断对象可以回收：**

①引用计数法，只要一个对象被其他变量引用，则计数加一，当一个对象计数为零，则可以对其进行垃圾回收；

但是，存在循环引用问题；

②可达性分析算法（Java虚拟机采用该算法），根对象，指的是不能被当作垃圾回收的对象，回收之前，会对堆中对象扫描，查看是否有对象被根对象直接或间接引用，如果有，则不能被回收，否则可以被回收；

MAT工具可以查看到哪些对象适合作为根对象（GcRoot），实用该工具要配合实用jmap抓取快照文件，

![image-20260321170404632](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321170404632.png)

>用于**生成 Java 进程的堆内存快照**，**`format=b`**：指定转储文件格式为 **二进制格式（binary）**，**`<PID>`**：目标 Java 进程的进程 ID，**`file=路径`**：指定生成的堆转储文件保存路径和文件名；

在MAT中导入快照文件，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321171140133.png" alt="image-20260321171140133" style="zoom: 33%;" />

根对象主要分配四类，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321171749472.png" alt="image-20260321171749472" style="zoom:50%;" />

**四种引用：**

![image-20260321173015404](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321173015404.png)

> **实线**表示强引用、**虚线**表示软/弱/终结器引用；
>
> 一个对象被GC Root强引用断开时，才能够被回收；
>
> 软引用的对象没有被直接强引用，只要发生回收，则有可能被回收（内存不够时）；
>
> 弱引用的对象没有被直接强引用，只要发生回收，都会被回收，不管内存是否足够；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321174544006.png" alt="image-20260321174544006" style="zoom:33%;" />
>
> > 软弱引用自身也是一个对象，当它们引用的对象被回收后，它们会被放入引用队列中，后续可以根据这个队列对引用占用的内存进行处理，
>
> 虚引用和终结器引用必须配合引用队列使用，它们创建时会自动关联引用队列，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321175252148.png" alt="image-20260321175252148" style="zoom:33%;" />
>
> > 情况1：虚引用引用的对象能够被java回收，但是自身无法被java回收，那么虚引用就需要进入引用队列中，会有单独线程对引用队列进行处理；
> >
> > 虚引用不同于软弱引用的点就是，软 / 弱引用的`get()`可以拿到原对象，这就给「对象复活」留下了可能，虚引用的`get()`被 JVM**强制写死为永远返回`null`**：你永远无法通过虚引用拿到原对象，复活原对象；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260321175836793.png" alt="image-20260321175836793" style="zoom:33%;" />
>
> > 所有的对象都继承了object类，object中有一个finallize终结方法，当子对象重写了该终结方法，那么子对象中的该终结方法会在自身所属对象被回收后依然没有执行，为了解决这个问题，就需要使用终结器引用；
>
> > 情况2：当没有强引用引用A4对象时（还未被回收），终结器引用会被放入引用队列，然后有一个优先级很低的线程来队列中处理终结器引用，处理逻辑就是找到终结器引用引用的对象A4，并调用其中的finalize()方法，下一次垃圾回收时就可以回收A4对象；

