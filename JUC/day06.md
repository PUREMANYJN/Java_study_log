### 共享模型之无锁

**无锁实现案例**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425111825149.png" alt="image-20260425111825149" style="zoom:50%;" />

> jvm day10

**无锁效率更高**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425114840487.png" alt="image-20260425114840487" style="zoom:50%;" />

---

### 原子整数

**加减方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425115918227.png" alt="image-20260425115918227" style="zoom:50%;" />

> 方法都使用了cas保证数值操作的原子性，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425120216400.png" alt="image-20260425120216400" style="zoom:50%;" />

**乘除方法**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425121854599.png" alt="image-20260425121854599" style="zoom:50%;" />

>原理：
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425122808864.png" alt="image-20260425122808864" style="zoom:50%;" />
>
>>IntUnaryOperator是一个函数式接口，
>>
>><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425123044312.png" alt="image-20260425123044312" style="zoom:50%;" />
>>
>>> updateAndGet中的参数相当于重写了函数式接口中的applyAsInt方法；

---

### 原子引用（AtomicReference）

需要保护的数据不是整数类型时使用，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425141430145.png" alt="image-20260425141430145" style="zoom:50%;" />

> 不能直接把 `BigDecimal` 赋值给成员变量，必须包装进 `AtomicReference`；

**问题**

只要当前共享变量的值与最新的值一致，就无法感知共享变量被其他线程修改过，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425142252275.png" alt="image-20260425142252275" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425142313295.png" alt="image-20260425142313295" style="zoom:50%;" />

解决1

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425142538197.png" alt="image-20260425142538197" style="zoom:50%;" />

> 使用AtomicStampedReference；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425142830163.png" alt="image-20260425142830163" style="zoom: 67%;" />

解决2

使用AtomicMarkableReference，单纯关注是否被更改，不关注被更改过几次，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425150132414.png" alt="image-20260425150132414" style="zoom:67%;" />

>compareAndSet方法的第三、四个参数表示，仅当原对象的initialMark与ecpectedMark参数值一致（共享变量的值也不能发生变化）时，才对其进行更改，并将标记设置为false（newMark的值）；

---

### 原子数组

保护数组中的元素；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425151535613.png" alt="image-20260425151535613" style="zoom: 67%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425151701737.png" alt="image-20260425151701737" style="zoom: 67%;" />

> 运行结果显示，数组中元素无法被保护：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425153513494.png" alt="image-20260425153513494" style="zoom:50%;" />

可以创建原子数组并使用其中方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425153942709.png" alt="image-20260425153942709" style="zoom:50%;" />

----

### 字段更新器

保护对象中的成员变量的原子性，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425155005345.png" alt="image-20260425155005345" style="zoom: 67%;" />

> 被保护的属性必须添加volatile修饰；
>
> compareAndSet三个参数分别指示，旧值、期待值、更新值，仅当旧值与期待值一致才将更新值赋上；

---

### 原子累加器

**使用**

方式一：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425163443656.png" alt="image-20260425163443656" style="zoom:50%;" />

> 使用supplier创建累加器，使用consumer使用累加器；

方式二：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425164234466.png" alt="image-20260425164234466" style="zoom: 50%;" />

> 该方式的性能优于方式一，`AtomicLong` 内部只有 1 个共享变量 value，所有线程都争抢修改这同一个变量，`LongAdder` 抛弃了 “单变量竞争”，采用 **`base基础值 + Cell单元格数组`** 的设计，把 1 个热点变量拆成多个独立单元：
>
> 1. 低并发：直接修改基础变量`base`，性能和`AtomicLong`持平；
> 2. 高并发：每个线程会映射到专属 Cell 单元格，不同线程修改不同 Cell，互不干扰，几乎没有 CAS 冲突，最终结果 = `base值 + 所有Cell单元格的值`，汇总得到最终累加结果；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425164651628.png" alt="image-20260425164651628" style="zoom: 50%;" />

---

### LongAdder源码分析

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425165917981.png" alt="image-20260425165917981" style="zoom:50%;" />

**cas锁**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425170244362.png" alt="image-20260425170244362" style="zoom:50%;" />

> state就是有无锁的一个标记位，有锁为1、无锁为2；

**伪共享**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425172122172.png" alt="image-20260425172122172" style="zoom: 33%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425172156124.png" alt="image-20260425172156124" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425172854415.png" alt="image-20260425172854415" style="zoom:50%;" />

> `Cell[0]` 和 `Cell[1]` 在同一个缓存行里，Core‑0 修改其中一个，就会触发缓存一致性机制，让 Core‑1 手里的整条缓存行的副本直接失效；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425173153211.png" alt="image-20260425173153211" style="zoom:50%;" />

> 一个缓存行加入多个cell对象，就是伪共享，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425173333601.png" alt="image-20260425173333601" style="zoom:50%;" />

**源码分析**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425175005286.png" alt="image-20260425175005286" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425175023904.png" alt="image-20260425175023904" style="zoom:50%;" />
>
> ><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425175041120.png" alt="image-20260425175041120" style="zoom: 50%;" />
> >
> >><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520113003736.png" alt="image-20260520113003736" style="zoom:50%;" />
> >>
> >>`uncontended`：无竞争标记，默认 `true`，后续如果修改 Cell 时 CAS 失败，会把它改为 `false`，代表当前线程遇到了竞争；
> >>
> >>cell数组是懒加载，仅当对象有竞争时才创建；
> >
> >>casBase就是使用cas方法对变量进行累加；
> >
> >>第一个if是监测是否有竞争，如果有竞争就进入if中，就不走简单的 base 累加，切换到多 Cell 分散竞争模式；
> >
> >>第二个if是判断当前线程有没有对应的cell被创建<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425174807441.png" alt="image-20260425174807441" style="zoom:50%;" />，已经被创建则继续判断条件<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425174902053.png" alt="image-20260425174902053" style="zoom:50%;" />，执行累加单元的cas；
> >
> >>![image-20260425174941573](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260425174941573.png)

**longAccumulate源码**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520164259431.png" alt="image-20260520164259431" style="zoom:50%;" />

> cellsBusy只有两个状态：`0`：空闲无锁，允许操作数组，`1`：加锁占用，禁止其他线程修改数组结构；
>
> ①第一个if对应的是数组已经创建，线程对应的累加单元没有创建：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520165516670.png" alt="image-20260520165516670" style="zoom:50%;" />
>
> > 其中第**一**个子if，为数组对应槽位为空，可以将槽位中插入新元素，创建累加单元cell，将累加单元添加到cells数组中（需要确保cellsBusy为0），
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520165727627.png" alt="image-20260520165727627" style="zoom:50%;" />
> >
> > > 再次确保数组存在、数组槽位为空；
> >
> > 其中第**三**个子if对应的是数组存在且cell元素也已经创建好，就调用cas方法对cell进行累加，如果失败进入第**四**个子if，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520171124508.png" alt="image-20260520171124508" style="zoom:50%;" />
> >
> > 检查是否超过cpu核数上限，如果是下次循环就会进入第**五**个子if，不会进入第**六**个子if的扩容逻辑，
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520171451161.png" alt="image-20260520171451161" style="zoom:50%;" />
> >
> > >左移一位，相当于扩容两倍数组长度，将旧数组中的内容复制到新数组中；
> >
> > 最后会进入advanceProbe(h)为线程更改一个对应累加单元（失败太多次，换一个试试）；
>
> ②第二个if对应的就是cells数组未创建、未加锁、成功修改cellsBusy状态（加锁成功）：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520164718758.png" alt="image-20260520164718758" style="zoom:50%;" />
>
> > 再次判断是否有线程创建cells数组，如果没有，创建初始数组即第一个数组元素，元素值为需要累加的x（从实参传入）；
>
> ③第三个if，为数组加锁失败后，对base值进行累加；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520171720902.png" alt="image-20260520171720902" style="zoom:50%;" />

**示意图**

①第一个if判断为false

![image-20260520165131284](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520165131284.png)

②第一个if判断为true且其第一个子if判断也为true

![image-20260520170025542](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520170025542.png)

③第一个if判断为true且其第一个子if判断也为false

![image-20260520171811811](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260520171811811.png)









































