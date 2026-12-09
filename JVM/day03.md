### 四种引用

**强引用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322101435285.png" alt="image-20260322101435285" style="zoom:50%;" />

**软引用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322101835055.png" alt="image-20260322101835055" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322102413147.png" alt="image-20260322102413147" style="zoom:50%;" />

> list --> SoftReference --> byte[]，list和SoftReference 之间是强引用，SoftReference 和byte[]之间是软引用；
>
> > 两个对象间强引用：直接把对象赋值给变量，没有任何 `Reference` 包装类；
> >
> > 弱引用：代码里出现 `WeakReference<>`，对象放进这个包装类里；
> >
> > 软引用：代码里出现 `SoftReference<>`；
> >
> > 变量永远是强引用，包装类里面才是弱 / 软 / 虚引用！
> >
> > eg：WeakReference<Object> weak = new WeakReference<>(new Object()); weak强引用WeakReference包装对象，WeakReference内部弱引用new Object()；
>
> 运行结果可以看出，数据装填结束后，只有最后一次的数据保留了下来；
>
> 打印垃圾回收信息，
>
> ![image-20260322102602794](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322102602794.png)
>
> > 前三次存放时，发现内存快要满了，就触发软引用的内存回收策略（回收一次后如果还是空间不足，将软引用的空间回收，即前几次存储的数据被回收）；
>
> 清理软引用中数据为null的对象本身（集合中已经null的元素），需要使用到引用队列，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322104156203.png" alt="image-20260322104156203" style="zoom: 50%;" />
>
> > 实现后运行结果，
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322104246438.png" alt="image-20260322104246438" style="zoom:33%;" />

**弱引用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322104428712.png" alt="image-20260322104428712" style="zoom:50%;" />

> 运行结果，第四次添加时触发垃圾回收，
>
> ![image-20260322105726403](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322105726403.png)
>
> 弱引用自身的清理也需要使用引用队列，与软引用清理类似；

---

### 垃圾回收算法

**标记清除算法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322110700470.png" alt="image-20260322110700470" style="zoom:50%;" />

> 由于GC Root引用的对象不能被清除，所以需要**标记**出被GC Root引用的对象，然后**清除**没有被标记的对象；
>
> 优点：操作速度快，缺点：容易产生内存碎片；

**标记整理算法**

标记操作同上，清除后会对内存进行整理，

![image-20260322111003966](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322111003966.png)

> 优点：内存连续，不会有内存碎片，缺点：整理后，物理存储地址变化，需要完成的后续任务较多，速度慢；

**复制**

先标记，从from区域中存活的对象，复制到to区域，复制同时整理，然后一次性清空from区域，最后交换from和to；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322114234575.png" alt="image-20260322114234575" style="zoom:50%;" />

![image-20260322111548156](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322111548156.png)

**分代回收**

常使用的对象放入老年代，用完就丢弃的对象放入新生代中，

![image-20260322115047549](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322115047549.png)

> 对象先存放在伊甸园中，当伊甸园的内存不够时，触发内存回收，称为**Minor GC**，使用的清理方式为先标记然后复制，为被标记的对象从伊甸园到幸存区to再到幸存区from；
>
> 第二次Minor GC时，不仅需要检查伊甸园，还要检查幸存区并清除，如果幸存区中的对象再次存活，其相关属性加1，当该属性值超过设置的阈值（最大15），则该对象晋升到老年代中；
>
> 老年代中空间不足时，先尝试触发minor gc，如果执行后依然空间不足，触发Full GC（stop the world时间更长），会对新生代和老年代进行清理；
>
> minor gc会引发stop the world，暂停其他用户的线程，直到所有幸存对象进入幸存区from，用户线程才恢复运行；

**相关VM参数**

![image-20260322165332143](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322165332143.png)

> 幸存区比例指的是伊甸园与幸存区的比例；

![image-20260322171023095](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322171023095.png)

> 从上到下，新生代、伊甸园、幸存区from、幸存区to、老年代、元空间；

![image-20260322171646159](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322171646159.png)

> 新生代内存清理前后变化以及总容量和清理耗时、堆内存清理前后变化以及总容量和清理耗时；

大对象还可以直接进入老年代（新生代空间不够、老年代空间足够时）：

![image-20260322172417835](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322172417835.png)

![image-20260322172616130](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260322172616130.png)

> 当老年代空间不足时，先进行minor gc，不够继续进行full gc，不够再抛出异常；
>
> 如果在线程中执行该段代码，内存不足不会影响主进程运行；

