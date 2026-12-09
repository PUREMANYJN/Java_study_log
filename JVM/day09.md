### 类加载器

**③线程上下文类加载器**

 双亲委派模型（PDM） 的一个致命缺陷：父类无法访问子类加载器加载的类；

例子：Java 核心库（rt.jar）定义了数据库驱动的接口 `java.sql.Driver`（由Bootstrap 类加载器加载），

但具体的数据库实现（如 MySQL 的 `com.mysql.cj.jdbc.Driver`）通常在应用类路径（Classpath）下，由系统类加载器（AppClassLoader） 加载，

核心库中的 `DriverManager`（Bootstrap 加载）需要去遍历并加载具体的驱动类（AppClassLoader 加载）。

但是，根据双亲委派，Bootstrap 类加载器只会委托父类加载，它只能看到 rt.jar 里的类，完全看不到 Classpath 下的由AppClassLoader负责加载的MySQL 驱动类如果严格执行双亲委派，`DriverManager` 根本无法找到具体的数据库驱动，数据库连接就失败了。

JDK 设计者引入了 线程上下文类加载器：

- 每个线程都有一个关联的类加载器引用。
- 线程创建时，默认继承父线程的上下文类加载器。
- 默认情况下：主线程的上下文类加载器就是 系统类加载器（AppClassLoader）。
- 核心作用：让核心类（Bootstrap）能够通过线程上下文，获取到应用类加载器（AppClassLoader），从而加载 Classpath 下的实现类。

**④自定义类加载器**

使用场景：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330112140084.png" alt="image-20260330112140084" style="zoom:50%;" />

> 2)，面向接口编程 + 自定义类加载器动态加载；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330112419443.png" alt="image-20260330112419443" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330113620942.png" alt="image-20260330113620942" style="zoom:50%;" />

使用：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330113710649.png" alt="image-20260330113710649" style="zoom:50%;" />

如果使用不同的类加载器加载对象，则加载出的对象不一致：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330114010715.png" alt="image-20260330114010715" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330114028976.png" alt="image-20260330114028976" style="zoom: 50%;" />

---

### 运行期优化

**①逃逸分析**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330114623121.png" alt="image-20260330114623121" style="zoom:50%;" />

> 循环的运行时间，刚开始执行较慢，运行一段时间后，运行耗时降低：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330114724625.png" alt="image-20260330114724625" style="zoom:50%;" />

原因：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330114745694.png" alt="image-20260330114745694" style="zoom:50%;" />

> 当字节码反复调用时，就会使用编译器，从0层逐步上升；
>
> 0层使用的是解释器；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330115507131.png" alt="image-20260330115507131" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330115559042.png" alt="image-20260330115559042" style="zoom: 50%;" />

> 逃逸分析：分析循环中的对象，会不会在循环外被使用到，如果不会使用到（不会逃逸），则使用C2编译器将该对象的创建字节码编译为机器码，实际上产生的效果是直接不创建对象，从而提升运行效率；

手动关闭逃逸分析：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330120010568.png" alt="image-20260330120010568" style="zoom:50%;" />

**②方法内联**

当发现一个方法比较短，且是热点方法，则会进行方法内联；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330120307273.png" alt="image-20260330120307273" style="zoom:50%;" />

打印是否进行内联：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330120838210.png" alt="image-20260330120838210" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330121017911.png" alt="image-20260330121017911" style="zoom:50%;" />

> 内联情况打印显示；

禁用某个方法内联：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330121108150.png" alt="image-20260330121108150" style="zoom: 67%;" />

> JIT2为类名，*表示包名通配符；

**③字段优化**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330151358610.png" alt="image-20260330151358610" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330151523392.png" alt="image-20260330151523392" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330151612681.png" alt="image-20260330151612681" style="zoom:50%;" />

> 这段代码是基于 **JMH（Java Microbenchmark Harness，Java 微基准测试框架）** 编写的**基准测试启动代码**，用于精准测量 Java 代码的性能；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330151206774.png" alt="image-20260330151206774" style="zoom:50%;" />

> test02和test03使用内联后，性能相差不大，因为它们实际上和test1优化后代码几乎一致，已经将需要多次使用的变量读取到本地，无需到class元数据中寻找；

**④反射优化**

反射调用次数超过一定值，调用性能会大幅提高，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330170203678.png" alt="image-20260330170203678" style="zoom:50%;" />

>Reflect1.class.getMethod为使用类对象获得方法对象；
>
>foo.invoke(null)为反射调用；
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330170437483.png" alt="image-20260330170437483" style="zoom:50%;" />
>
>>MethodAccessor的实现，MethodAccessor 是 JDK 定义的方法访问器接口，是反射调用的底层实现，![image-20260330171313834](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330171313834.png)
>>
>>>一旦调用该函数的次数达到一定值，会生成一个新的MethodAccessorGenerator；
>>
>>>native标识该方法为本地方法，实现方法为C++；
>

使用工具对正在运行的类进行反编译，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330172026110.png" alt="image-20260330172026110" style="zoom:50%;" />

> 这是新的MethodAccessorGenerator；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330172216990.png" alt="image-20260330172216990" style="zoom:50%;" />

> 可以看到新的MethodAccessorGenerator将反射调用变成了正常的调用方式，从而提升调用性能；

可以手动设置膨胀阈值（规定反射调用多少次就生成一个新的MethodAccessorGenerator）：

![image-20260330172502202](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330172502202.png)

---

### 内存模型

java内存结构与java内存模型（JMM）不一样；

JMM定义了一套在多线程读写共享数据（成员变量、数组）时，对数据的可见性、有序性和原子性的规则和保障；

---

### 内存模型-原子性

**问题提出**

两个线程对初始值为0的静态变量一个做自增，一个做自减，各做5000次，结果不一定为0；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402143711651.png" alt="image-20260402143711651" style="zoom: 50%;" />

> 静态变量的自增是在操作数栈上进行的；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402143938193.png" alt="image-20260402143938193" style="zoom: 50%;" />

> 单线程情况下，字节码不会交错执行，不会出错；
>
> 多线程情况下，交错运行，出现错误，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260402145217116.png" alt="image-20260402145217116" style="zoom:50%;" />

**解决方法**

使用同步代码块，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330175506438.png" alt="image-20260330175506438" style="zoom:33%;" />

运用同步代码块实现并发控制，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330175538780.png" alt="image-20260330175538780" style="zoom:50%;" />

> 不同的线程无法同时对一个对象进行操作；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330175351458.png" alt="image-20260330175351458" style="zoom: 33%;" />

>每个对象都有一个monitor区域，只有使用了同步关键字monitor区域才会生效，当有线程进入对象，发现Owner中没有线程，则直接进入Owner，操作对象中的数据，如果Owner中有线程，进入EntryList等待，直到Owner中的线程执行完毕会执行一个指令，然后通知EntryList中的线程，争抢进入Owner；

