### semaphore

**②release原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509100642857.png" alt="image-20260509100642857" style="zoom: 50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509100702850.png" alt="image-20260509100702850" style="zoom:50%;" />
>
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509100746418.png" alt="image-20260509100746418" style="zoom:50%;" />
>
> ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509100908319.png" alt="image-20260509100908319" style="zoom:50%;" />
> >
> >> ws == SIGNAL（即状态-1），后继节点正在阻塞，需要唤醒，CAS 清除 SIGNAL 标记，把头节点状态从 `-1` 改为 `0`，unparkSuccessor(h)，唤醒头节点的后继线程；
> >>
> >> ws==0，头节点无唤醒标记，后继节点还未被标记阻塞，尝试将状态从 `0` 改为 `PROPAGATE(即状态-3)`，标记本次释放的唤醒动作需要向后传播，这一操作是为了防止有线程释放锁后查看头节点状态为0误以为队列中没有等待线程，直接退出，导致阻塞线程卡死；
> >>
> >> >eg：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260524115437520.png" alt="image-20260524115437520" style="zoom:50%;" />
> >> >
> >> >状态为PROPAGATE的情况会在线程入队后调用shouldParkAfterFailedAcquire单独处理，从而保证所有共享线程都被激活；
> >>
> >> 唤醒阻塞线程执行位置（与reentrantreadwritelock的释放、获取锁逻辑一致）：
> >>
> >> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509101040556.png" alt="image-20260509101040556" style="zoom:50%;" />
> >

示意图：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509101624936.png" alt="image-20260509101624936" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509101659577.png" alt="image-20260509101659577" style="zoom:50%;" />



---

### CountdownLatch

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509101531609.png" alt="image-20260509101531609" style="zoom:50%;" />

**源码**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509101913638.png" alt="image-20260509101913638" style="zoom:50%;" />

> 释放锁方法中，返回nextc == 0 ，是判断是否满足唤醒其他线程的条件，返回1说明计时结束，可以唤醒其他线程；

**使用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509102606407.png" alt="image-20260509102606407" style="zoom:50%;" />

> 当countDown方法执行次数达到设置值（倒计时）时，await方法处线程停止阻塞，开始运行；

与wait notify等方法相比，该方法使用更加方便；

**应用：等待多线程准备完毕**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509110032166.png" alt="image-20260509110032166" style="zoom:50%;" />

**应用：等待多个远程调用结束**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509110618416.png" alt="image-20260509110618416" style="zoom:50%;" />

> 线程执行结果无法返回到主线程；

线程之间返回结果，还是需要使用future：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509111429744.png" alt="image-20260509111429744" style="zoom:50%;" />

**CyclicBarrier**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509112105814.png" alt="image-20260509112105814" style="zoom:50%;" />

> 与CountdownLatch非常类似，不同的是CountdownLatch计时结束就需要重新创建一个对象，CyclicBarrier可以重复使用计时（计时器清零后，会再一次恢复到初始值）；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509115444401.png" alt="image-20260509115444401" style="zoom:50%;" />
>
> > 每调一次await方法，计时器就会减一；
> >
> > 构造方法中可以设置一个额外任务，等计时器为0时再执行；
> >
> > 线程池数量需要与计数设置一致才能产生效果，当线程池数量为3，计数为2时，线程池运行的会是第一次循环启动的两个线程以及第二次循环中的一个线程，由于任务1执行时间短，导致两次任务1先执行完毕，计数被减为0；

---

### 线程安全集合类

![image-20260509121114002](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509121114002.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509121606307.png" alt="image-20260509121606307" style="zoom:50%;" />

---

### 线程安全集合类：ConcurrentHashMap

**案例：多线程统计多文件中的字母个数**

![image-20260509122739059](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509122739059.png)

> 第一个参数是用于存放统计结果的map容器，第二个参数是用于编写接收读取结果以及将结果存放到容器中逻辑；
>
> 需要保证supplier在应对多线程操作的线程安全；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509163635236.png" alt="image-20260509163635236" style="zoom:50%;" />

>使用ConcurrentHashMap作为容器依然无法保证线程安全，因为单个方法原子，多个方法组合后就不一定可以保证原子性；

可以使用一个方法替换多个方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260509165109951.png" alt="image-20260509165109951" style="zoom:50%;" />

---

### ConcurrentHashMap原理

**JDK7 HashMap并发死链**

死链现象出现在多线程情况下，HashMap链表扩容；

HashMap中扩容的源码：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511101327793.png" alt="image-20260511101327793" style="zoom:50%;" />

> 一个线程进行扩容，另一个线程停在扩容前，扩容后链表结点信息会被改变，就会导致两个线程的结点信息不一致，这就是死链产生的原因：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511102519306.png" alt="image-20260511102519306" style="zoom: 50%;" />
>
> > (1)->(35)->(16)->null是一个hash桶中的链表；
> >
> > e指向链表中的第一个结点、next指向e结点的下一个结点；
> >
> > 扩容后，16被分配到其他hash桶中，头插法反转链表，Thread‑0 的局部变量引用地址完全没变：`e` 依旧指向节点 1，`next` 依旧指向节点 35，但是链表结构已经发生变化；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511103635580.png" alt="image-20260511103635580" style="zoom:50%;" />

**重要属性和内部类**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511104708065.png" alt="image-20260511104708065" style="zoom: 50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511104159878.png" alt="image-20260511104159878" style="zoom:50%;" />
>
> > 扩容时，fnode（ForwardingNode）标识哈希桶是否已经被处理完毕，线程到链表中获取数据时也可以通过识别该标识判断到扩容完毕的链表中获取数据；

---

### ConcurrentHashMap8源码分析

**构造方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511105345451.png" alt="image-20260511105345451" style="zoom:50%;" />

> 三个参数分别是初始大小、负载因子、并发数；

**get流程**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511105954040.png" alt="image-20260511105954040" style="zoom:50%;" />

> 无锁保证并发度；
>
> hash为负数说明为红黑树或已经扩容到新表中；
>
> `tabAt(tab, (n - 1) & h)`：通过 `Unsafe` 的 `volatile` 读获取桶的头节点，保证多线程下的可见性。`(n - 1) & h` 等价于取模运算，定位桶的索引；
>
> e.hash为hash桶，e.key为hash桶中链表结点；

**put流程**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511112807004.png" alt="image-20260511112807004" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511113118944.png" alt="image-20260511113118944" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511113702542.png" alt="image-20260511113702542" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511113931929.png" alt="image-20260511113931929" style="zoom:50%;" />

> 第三个参数标识出现同样数据时，是否使用新值覆盖旧值，false就覆盖；
>
> ForwardingNode的hash码是负数（MOVED），当这个判断为true，则说明该表正在扩容，线程就会帮忙扩容（先阻塞当前链表，保证线程安全）；
>
> for循环中，前三个if都是false，说明发生桶下标冲突，需要对hash表对应的hash桶加锁（锁住链表头）；
>
> binCount大于0，说明出现桶下标冲突，数据put结束前，检查该值，如果该值超过一定阈值，则需要将链表树化；

**初始化hash表流程（put中调用）：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511114007182.png" alt="image-20260511114007182" style="zoom:50%;" />

> sizeCtl小于0说明有其他线程正在创建hash表，使用yield让出cpu使用权；
>
> 成功cas将sizeCtl值设为-1，就可以进行创建hash表的逻辑；

**hash表元素计数（put中调用）：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511120314928.png" alt="image-20260511120314928" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511120241480.png" alt="image-20260511120241480" style="zoom:50%;" />

> 类似于LongAddr的累加方法，将计算拆分成多个进行，最后再合并在一起；
>
> check>=0，说明链表长度大于1，hash表就可能需要扩容，进入扩容逻辑；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511120747447.png" alt="image-20260511120747447" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511120939252.png" alt="image-20260511120939252" style="zoom: 50%;" />

**transfer流程（数组扩容）（addCount中调用）**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511121053949.png" alt="image-20260511121053949" style="zoom:50%;" />

> 创建新表：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511121217937.png" alt="image-20260511121217937" style="zoom:50%;" />
>
> 链表中有内容则需要加锁处理，分链表普通处理和红黑树处理；
>
> 多线程协作扩容，桶级锁 + 转发节点，无死链风险，按需退化红黑树；

---

### ConcurrentHashMap7源码分析

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511153827210.png" alt="image-20260511153827210" style="zoom:50%;" />

**构造器分析**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511153911478.png" alt="image-20260511153911478" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511153925565.png" alt="image-20260511153925565" style="zoom:50%;" />

> segments和segments[0]不是懒惰加载，其他segments对象都是懒惰加载；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511154120501.png" alt="image-20260511154120501" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511154449611.png" alt="image-20260511154449611" style="zoom:50%;" />

> 移动28位，是将hash码无符号右移（`>>>`），把高位补 0，右移 28 位；

**put流程**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511155152054.png" alt="image-20260511155152054" style="zoom:50%;" />

>在ensureSegment方法中新建segment对象；
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511155625389.png" alt="image-20260511155625389" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511160338706.png" alt="image-20260511160338706" style="zoom:50%;" />

**rehash流程**

在put中调用，已经获得锁，不需要考虑线程安全；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511161842184.png" alt="image-20260511161842184" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511162319622.png" alt="image-20260511162319622" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511163152599.png" alt="image-20260511163152599" style="zoom:50%;" />

> 当hash桶中只有一个元素时，直接移动到新表中；
>
> 桶内是链表使用复用优化，扩容后，链表中的节点可能被分到新表的同一个桶，形成连续同下标段。这段代码的优化逻辑是：
>
> 1. 定位 `lastRun` 段：遍历链表，找到从 `lastRun` 到链表尾的所有节点，它们在新表的哈希下标完全相同；
> 2. 直接复用 `lastRun` 段：将 `lastRun` 直接挂到新表的 `lastIdx` 位置，这段链表无需新建对象；
> 3. 迁移 `lastRun` 前的节点：对 `lastRun` 之前的节点，逐个新建 `HashEntry` 对象，按头插法放到新表的对应桶中。
>
> 加入新结点时，使用头插法；
>
>  if (k != lastIdx)判断当前节点的下标 `k`，是否和上一个节点的下标 `lastIdx` 不一样，如果 `k == lastIdx`：说明当前节点和上一个节点在新表中会分到同一个桶，属于 “连续同下标段”，不需要任何操作，如果 `k != lastIdx`：说明 “之前的连续同下标段断了”，需要更新基准；

**get流程**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511163309764.png" alt="image-20260511163309764" style="zoom:50%;" />

**size计算流程**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511163901332.png" alt="image-20260511163901332" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511163938499.png" alt="image-20260511163938499" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511164254967.png" alt="image-20260511164254967" style="zoom:50%;" />

> 该函数统计哈希表中元素总数；
>
> c<0 || (size += c) < 0说明累加数过大导致溢出；
>
> sum == last比较本次统计的 `sum` 和上一次的 `last`，为了检查累加过程中是否有其他线程破坏了累加原子性；
>
> 超过重试次数加锁，是因为加锁后统计size更准确；
>
> `modCount` 和 `count` 是每个 Segment 独立维护的两个核心变量，作用完全不同，一个统计元素数量，一个记录修改次数；
>
> `segmentAt(segments, j)` 是一个并发安全的工具方法 ，作用是：从 Segment数组中，获取索引为 `j` 的 Segment 对象 ；

---

### LinkedBlockingQueue原理

**基本的入队出队**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511165948899.png" alt="image-20260511165948899" style="zoom:50%;" />

> next分为三种情况；

①入队

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511170237083.png" alt="image-20260511170237083" style="zoom:50%;" />

②出队

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511170406730.png" alt="image-20260511170406730" style="zoom:50%;" />

> 这里就产生了next为自己的情况；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511170628791.png" alt="image-20260511170628791" style="zoom:50%;" />

> first.item = null是让该结点转换为占位结点，不保存数据；

**加锁分析**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511171205077.png" alt="image-20260511171205077" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511171258597.png" alt="image-20260511171258597" style="zoom:50%;" />

**put操作**（入队）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511171858050.png" alt="image-20260511171858050" style="zoom:50%;" />

> 自己唤醒自己；
>
> 只有当队列为空时，take线程才会阻塞，因此c == 0 为true，才有必要唤醒take线程；
>
> signalNotEmpty和notFull.signal的区别就是二者所属的Condition不同一个是notFull一个是notEmpty；

**take操作**（出队）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511172314314.png" alt="image-20260511172314314" style="zoom:50%;" />

> 与put操作相反；
>
> 只有当 `take` 前队列是满的（`c == capacity`），take 后才会出现 “空位”，此时才会执行唤醒逻辑，其他时候队列本来就有空位，生产者线程无需等待，唤醒是多余的；

**性能比较**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511173501656.png" alt="image-20260511173501656" style="zoom:50%;" />

---

### ConcurrentLinkedQueue

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511173701259.png" alt="image-20260511173701259" style="zoom: 50%;" />

---

### CopyOnWriteArrayList

CopyOnWriteArraySet是CopyOnWriteArrayList的马甲：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511174012904.png" alt="image-20260511174012904" style="zoom:50%;" />

>CopyOnWriteArraySet的很多方法都是调用的CopyOnWriteArrayList的相关方法；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511174451163.png" alt="image-20260511174451163" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511174530469.png" alt="image-20260511174530469" style="zoom:50%;" />

> 读多写少；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511174821112.png" alt="image-20260511174821112" style="zoom:50%;" />

> 线程1修改完毕后，直接将旧数组引用改为新数组；
>
> 线程0引用的依然是旧数组的引用，因此线程0就获取不到线程1的修改；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260511175123344.png" alt="image-20260511175123344" style="zoom:50%;" />

> 迭代器获取到的数组引用与修改后的新数组的引用不一致，导致两次打印结果不同；
