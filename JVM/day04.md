### 垃圾回收器

**分类**

1、串行

单线程，适用于堆内存较小，个人电脑；

2、吞吐量优先

多线程，适用于堆内存较大的，需要多核cpu支持，让**单位时间**内的STW时间最短；

> 单位时间内时间最短，指的是在一段时间内（1小时、1天），使GC占用时间比例最小；

3、响应时间优先

多线程，适用于堆内存较大的，需要多核cpu支持，注重让STW的**单次时间**尽可能短；

**串行垃圾回收器**

设置参数，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323101858556.png" alt="image-20260323101858556" style="zoom: 67%;" />

回收器分为两部分，第一部分在新生代工作，采用复制算法，第二部分在老年代工作，采用标记加整理算法；

![image-20260323102348586](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323102348586.png)

> 垃圾回收时，所有核的cpu都停止等待，因为垃圾回收可能导致数据物理内存变化；

**吞吐量优先垃圾回收器**

设置参数，jdk默认，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323104217291.png" alt="image-20260323104217291" style="zoom:50%;" />

> ①设置使用吞吐量优先垃圾回收器，前后两个指令只要开启一个，另一个也会同步开启；
>
> ②设置新生代内存大小的动态调整策略；
>
> ③调整吞吐量，该值会经过一个公式运算（1/1+ratio），得到的结果就是垃圾回收时间不能超过总时间的比例，当该目标无法达到时，回收器会通过调整堆大小来达到该目标；
>
> ④垃圾回收暂停时间设置；
>
> ⑤垃圾回收线程数量；

**响应时间优先（CMS (Concurrent Mark Sweep)）垃圾回收器**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323111123897.png" alt="image-20260323111123897" style="zoom:50%;" />

> ①分别启用**CMS 老年代回收器**（分四阶段）、新生代使用**ParNew 并行回收器**（基于复制算法）、CMS 的**后备回收器**，当 CMS 出现并发模式失败时，就会自动降级为 Serial Old（串行回收垃圾）；
>
> ②设置并行和并发线程数；
>
> ③控制CMS垃圾回收时机，当内存占用到达设定的比例时，执行垃圾回收，因为并发清理的同时会产生新垃圾（浮动垃圾），设置该百分比时，需要为这些新垃圾预留空间；
>
> ④重新标记时，需要从新生代对象中，找到其引用的老年代中的对象，但是新生代中的对象可能就要被清除，那么到老年代中寻找对象的过程就是多余的，因此可以在重新标记之前对新生代做一次垃圾回收，该属性就是开启此功能；

![image-20260323111214670](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323111214670.png)

> 由于垃圾清理会占用一个线程，所以会在占用期间对其他线程的运行产生性能影响；
>
> 所有线程全部重新标记的原因是，之前并发标记时，其他线程依然运行，可能导致对象物理内存变化；
>
> ![image-20260323114138064](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323114138064.png)
>
> 三个标记阶段，标记的对象都是要被保留的，清理的是没有被标记的内容；

**Remark（重新标记）作用及原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323170448718.png" alt="image-20260323170448718" style="zoom:50%;" />

> 并发标记时，对象的处理状态，黑色已经处理完、灰色正在处理、白色还没有处理；
>
> 当所有对象都被处理完成后，不被回收的对象标为黑色，会被处理的对象标为白色；

问题，在处理过程中，对象的引用状态会发生变化，因为是并发标记，①状态为对象C已经被处理完成，没有对象引用，即将被处理，但是状态②，有线程让对象A重新引用C，接着C会被清除，则会出现异常；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323170717841.png" alt="image-20260323170717841" style="zoom: 33%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323170819880.png" alt="image-20260323170819880" style="zoom:33%;" />

为了解决上述问题，就需要使用**Remark**，当对象引用发生改变，JVM会为对象添加写屏障，将该对象加入到一个队列中，并将处理状态改为灰色，即正在处理，接着进入重新标记，则重新标记线程会将队列中的对象取出，再次检查；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323171504992.png" alt="image-20260323171504992" style="zoom:50%;" />

---

### G1

Garbage First，一种垃圾分类器；

![image-20260323114307107](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323114307107.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323114601896.png" alt="image-20260323114601896" style="zoom:50%;" />

>`-XX:MaxGCPauseMillis=time`设置 **期望的最大 GC 停顿时间（毫秒）**，是 G1 的核心调优目标；

**G1垃圾回收阶段**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323115351808.png" alt="image-20260323115351808" style="zoom: 33%;" />

①Young Collection

会STW，初始只为伊甸园分配内存，当伊甸园内存满了后，新生代垃圾回收（Young GC），并将幸存对象拷贝放入幸存区

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323115813348.png" alt="image-20260323115813348" style="zoom: 33%;" />

当幸存区中对象较多或存活年龄超过一定时间，再次新生代垃圾回收，一部分对象晋升老年代，一部分对象拷贝到新的幸存区中，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323120155902.png" alt="image-20260323120155902" style="zoom:33%;" />

②Young Collection + CM

![image-20260323120407243](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323120407243.png)

③Mixed Collection

必须在上一步的并发标记完全完成后才能触发；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323150517876.png" alt="image-20260323150517876" style="zoom: 50%;" />

> 红色的箭头表示老年代采用复制算法将其中幸存对象复制到新的老年代中（使用复制算法，无内存碎片），垃圾回收器会根据设置的垃圾回收时间有选择的回收（挑选回收价值较高的对象回收，即回收后，释放的空间较多）；
>
> E、S、O全面回收不是一次回收所有老年代，而是Eden+Survivor + 选中的高价值老年代 Region，分多次增量回收，最终覆盖老年代（**绝对不一次回收所有老年代 Region**，而是把老年代回收拆成 N 次小任务，每次 Mixed GC，只选**N 个高价值老年代 Region**；Eden+Survivor 这部分的回收逻辑和普通 YGC 完全一致）；

**Full GC**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323151701273.png" alt="image-20260323151701273" style="zoom:50%;" />

> 老年代达到回收阈值 ，**CMS 并发 GC**，老年代真不够用（放不下晋升对象 / 并发回收赶不上），**Full GC（Serial Old）**；
>
> G1老年代内存不足时，回收速度比新垃圾产生速度快，那么依然是并发收集，但是速度跟不上时，会使用full gc（串行收集）；

**Young Collection跨代引用**

为了更加快速的找到老年代中有哪些对象引用了新生代中的对象，老年代被划分为多个卡，当一个卡中有对象引用了新生代中的对象，那么该卡会被标记，下次遍历时，只需遍历这些被标记的卡即可，

![image-20260323152451704](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323152451704.png)

![image-20260323152725896](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323152725896.png)

> remembered set用来记录有引用的卡，有单独线程负责更新remembered set；

**JDK 8u20字符串去重**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323172031903.png" alt="image-20260323172031903" style="zoom:50%;" />

> s1的内存被回收后，会引用与s2相同的内存；

**JDK 8u40并发标记类卸载**

![image-20260323172607358](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323172607358.png)

> 可以避免元空间被大量动态加载的类占满；

**JDK 8u60回收巨型对象**

![image-20260323172951188](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323172951188.png)

>![image-20260323173153750](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323173153750.png)
>
>> incoming引用指的是老年代中对象对新生代中对象引用数，eg，上图中的①incoming数为2；

**JDK9并发标记起始时间的调整**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323174809644.png" alt="image-20260323174809644" style="zoom:50%;" />

>在 JDK9 之前（如 JDK8），并发标记的启动时机是**固定死的**：必须手动配置参数 `-XX:InitiatingHeapOccupancyPercent=X`（简称 IHOP），当堆内存使用率达到 X% 时，启动并发标记，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323175406925.png" alt="image-20260323175406925" style="zoom:50%;" />
>
>`-XX:InitiatingHeapOccupancyPercent` 不再是最终阈值，只是**初始参考值**；

**JDK9更高效的回收**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260323175705357.png" alt="image-20260323175705357" style="zoom: 50%;" />

