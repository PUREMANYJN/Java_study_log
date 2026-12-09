### Unsafe对象

**获取方式**

使用反射方式获取，

![image-20260426121609756](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426121609756.png)

**Unsafe CAS操作**

通过内存偏移量获取到保护对象的属性，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426122212374.png" alt="image-20260426122212374" style="zoom: 67%;" />

---

### 共享模型之不可变

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426123553899.png" alt="image-20260426123553899" style="zoom:50%;" />

> 代码运行时报错，多线程共享会数据错乱
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426123642158.png" alt="image-20260426123642158" style="zoom:50%;" />

**不可变类型使用**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426123857865.png" alt="image-20260426123857865" style="zoom:50%;" />

> 运行不会报错，多线程随便用都安全；

**不可变类设计**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426151053340.png" alt="image-20260426151053340" style="zoom:50%;" />

> string数组保证不可变性：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426151354163.png" alt="image-20260426151354163" style="zoom: 67%;" />
>
> > 将获取到的数组复制到其他地方（保护性拷贝defensive copy），防止外部调用构造方法时修改数组；

---

### 享元模式

保护性拷贝的问题就是可能创建过多的对象导致占用空间，因此不可变类都关联了享元模式；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426152106570.png" alt="image-20260426152106570" style="zoom:50%;" />

**运用体现**

①包装类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426152306079.png" alt="image-20260426152306079" style="zoom: 50%;" />

> cache数组是事先创建好了在-128~127范围内的256个对象，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426152750408.png" alt="image-20260426152750408" style="zoom:50%;" />

②String串池

③BigDecimal BigInteger

> 虽然这些类都使用了享元模式实现，但是不能保证在使用多个方法组合操作类对象时，依然保持原子，所以需要使用之前的那些原子类保护它们；

**应用：数据库连接池**

①连接池类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426160134836.png" alt="image-20260426160134836" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426160238921.png" alt="image-20260426160238921" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426160647383.png" alt="image-20260426160647383" style="zoom:50%;" />

> 归还时不需要使用cas方式设置连接使用状态；
>
> 借连接时，使用同步代码块wait的操作，是为了减少线程不停循环执行获取连接操作导致的对cpu的不合理占用；
>
> **享元模式**体现，构造方法初始化中，`MockConnection` 实例（数据库连接对象），属于可共享的 “享元”，连接对象不是 “每次需要时新建、用完就销毁”，而是一次性预创建固定数量的实例，之后所有线程都复用这些对象，彻底避免了频繁创建 / 销毁连接的开销；
>
> 使用同步代码块的原因：①语法强制：`wait()` 必须在 `synchronized` 同步块内
>
> ②防止唤醒信号丢失，避免线程永久死等：
>
> 1. 线程 A 遍历完所有连接，发现全部繁忙，正要执行 wait ()
> 2. 此时另一个线程 B 归还了连接，执行 `free()` 里的 `notifyAll()` 唤醒信号
> 3. 线程 A 才执行 wait()，线程 A 就永远接收不到刚才的唤醒信号，永久阻塞死等

②连接类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426160421702.png" alt="image-20260426160421702" style="zoom:50%;" />

③使用多线程测试连接池

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426161445208.png" alt="image-20260426161445208" style="zoom:50%;" />

---

### final原理

final 修饰变量的核心特点：只能赋值一次，赋值后引用 / 值不可重新修改；

**设置final变量原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426170238077.png" alt="image-20260426170238077" style="zoom:50%;" />

> 出现0的情况是，在a分配空间还没有被赋值情况下，线程直接读取a的值（a初始为0）；
>
> 写屏障的作用，`final` 变量的赋值操作，必须在对象引用被发布（赋值给外部变量）之前完成，其他线程看到对象引用时，`final a` 已经被初始化为 `20`，不可能再读到默认值 `0`；

**获取final变量原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426171703753.png" alt="image-20260426171703753" style="zoom:50%;" />

> 添加final时，读取变量，可以复制一份到读取类（UseFinal1）的栈中，性能较高；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426171927550.png" alt="image-20260426171927550" style="zoom:50%;" />
>
> > 不加final，需要到初始化的类（TestFinal）中获取变量值，这样性能就会低于上面的复制操作；

同理：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426172348218.png" alt="image-20260426172348218" style="zoom:50%;" />

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426172515381.png" alt="image-20260426172515381" style="zoom:50%;" />

---

### 自定义线程池

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426174739539.png" alt="image-20260426174739539" style="zoom:50%;" />

**阻塞队列实现**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426175123709.png" alt="image-20260426175123709" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426175623216.png" alt="image-20260426175623216" style="zoom:50%;" />
>
> > 带超时的阻塞获取：
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426180052664.png" alt="image-20260426180052664" style="zoom:50%;" />
> >
> > > awaitNanos方法会返回剩余等待时间；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426175450410.png" alt="image-20260426175450410" style="zoom:50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260426175527769.png" alt="image-20260426175527769" style="zoom:50%;" />

