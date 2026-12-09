### 垃圾回收调优

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326151631695.png" alt="image-20260326151558210" style="zoom: 33%;" />

![image-20260326151635958](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326151635958.png)

**调优领域**

内存、锁竞争、cpu占用、io

**调优目标**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326152345130.png" alt="image-20260326152345130" style="zoom:33%;" />

最快的GC是不发生GC，因此仅可能让内存占用小：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326152710918.png" alt="image-20260326152710918" style="zoom: 50%;" />

**新生代调优**

新生代特点，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326153751156.png" alt="image-20260326153751156" style="zoom: 50%;" />

> Java 中`new`一个对象的内存分配操作，开销极低，TLAB（Thread-Local Allocation Buffer，线程本地分配缓冲），正是 TLAB 让多线程并发场景下的`new`操作，依然能保持极低的分配开销；

①新生代的大小不是越大越好，其内存分配过大，会导致老年代内存不足，进而引发Full GC，并且空间过大会导致吞吐量下降，因为大空间会导致垃圾回收时间变长，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326155210356.png" alt="image-20260326155210356" style="zoom: 33%;" />

> 空间过大会导致吞吐量下降，但是下降不会特别明显，因为在新生代中，大量对象存活时间较短，因此回收时涉及到复制的对象数量较小，所以垃圾回收时间也不会变得特别长；

理想的新生代容量为并发量*（请求响应过程中所产生的对象容量）；

②幸存区的容量，要大到能够保存当前活跃对象和需要晋升对象，JVM根据幸存区大小动态调整对象晋升阈值，幸存区较小时，生存周期不够长的对象会被破格晋升到老年代中，会导致老年代内存占用变大；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326161219226.png" alt="image-20260326161219226" style="zoom: 50%;" />

> 第一个是设置最大晋升阈值，第二个是在垃圾回收时打印幸存区中的存活对象详情；
>
> 阈值设置既要保证存活时间不足的对象不被晋升，也要保证幸存区中长时间存活的对象尽早晋升，从而降低幸存区复制时的性能损耗；

**老年代调优**

![image-20260326161943027](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326161943027.png)

> 越大越好是为了避免浮动垃圾导致的垃圾回收失败；

**内存调优案例1：Full GC和Minor GC频繁**

原因，新生代内存不足，导致不合格对象晋升到老年代，进而导致老年代内存不足，尝试增大新生代内存；

**内存调优案例2：请求高峰期发生Full GC，单次暂停时间特别长（CMS）**

查看GC日志，查看耗时最长的阶段（初始标记、并发标记、重新标记），一般是重新标记耗时最长，可以在重新标记之前在新生代中进行一次垃圾回收，从而降低重新标记的扫描对象数量；

**内存调优案例3：老年代空间充足时，发生Full GC（CMS jdk1.7）**

原因，永久代的空间不足，导致Full GC；

----

### 类加载和字节码技术

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326165631189.png" alt="image-20260326165631189" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326165718673.png" alt="image-20260326165718673" style="zoom:50%;" />

>实现JAVA虚拟机时，必须遵从这个规范；
>
>u4指的是所占字节数；

①类文件第一个组成部分，魔数

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326171236743.png" alt="image-20260326171236743" style="zoom: 50%;" />

②版本

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326171414673.png" alt="image-20260326171414673" style="zoom:50%;" />

③常量池

常量类型表中标识常量类型：

![image-20260326171712586](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326171712586.png)

从第8个字节开始，表示常量池中内容，按照以下步骤，先查常量表获取信息类型，然后在常量池中，根据编码数获取具体数据，由此字节码文件就可以还原为完整代码：

![image-20260326171559268](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326171559268.png)

![image-20260326171838585](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326171838585.png)

>![image-20260326173853706](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326173853706.png)
>
>> 07表示Class信息，是通过查常量表得到的；
>
>> ![image-20260326173907795](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326173907795.png)
>>
>> ![image-20260326174743674](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260326174743674.png)



