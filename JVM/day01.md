### JVM

Java Virtual Machine - Java程序的运行环境（java二进制字节码的运行环境）；

**好处**：

一次编写，到处运行；

自动内存管理机制，有垃圾回收功能；

数组下标越界检查；

多态，使用虚函数表实现；

**比较**：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320102027565.png" alt="image-20260320102027565" style="zoom: 33%;" />

> JRE为java运行时环境；

JVM可以帮助我们理解底层实现原理；

**常见JVM**：

![image-20260320102824404](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320102824404.png)

**学习路线（JVM组成部分）**：

![image-20260320110108181](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320110108181.png)

> java源码编译为字节码后，进入类加载器，然后进入JVM中运行，方法区中存放类，类创建的实例或对象放入堆，对象调用方法时用到虚拟机栈、程序计数器、本地方法栈；
>
> 方法执行时，由执行引擎中的解释器对代码进行逐行执行；
>
> 方法中的热点代码，由即时编译器负责编译；
>
> 垃圾回收负责清理堆中一些不在被使用的对象；
>
> 通过本地方法接口，调用操作系统中的一些功能和方法；

---

### 内存结构

**1、程序计数器**（寄存器，Program Counter Register），用来记住下一条jvm指令的执行地址，解释器向计数器获取需要解释的代码位置；

![image-20260320111054070](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320111054070.png)

> 计数器的物理实现方式实际上是寄存器；

特点：

①线程私有，每个线程都有自己的程序计数器；

②不会存在内存溢出；

**2、虚拟机栈**

栈，线程运行需要的内存空间，一个线程就要有一个栈；

栈中的元素被称为栈帧，一个方法运行时需要的内存（参数、局部变量、返回地址等）就是一个栈帧，方法运行结束后，栈帧出栈；

①方法变量的线程安全问题：

如果是局部变量则线程安全，全局变量线程不安全，变量如果逃离了本方法的作用范围（变量使用过形参传入的、变量会被返回），则线程不安全；

②栈内存溢出：

栈帧过多导致的<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320120641738.png" alt="image-20260320120641738" style="zoom:50%;" />、栈帧过大导致的；

> 设置栈内存大小，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320120819574.png" alt="image-20260320120819574" style="zoom: 50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320120847927.png" alt="image-20260320120847927" style="zoom:50%;" />

③线程运行诊断：

![image-20260320145512439](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320145512439.png)

**3、本地方法栈**

在java虚拟机调用本地方法（指直接与操作系统底层打交道的、不是用java编写的方法）时，其运行的空间；

**4、堆**

通过new关键字，创建对象都会使用堆内存；

它是线程共享的，堆中对象都需要考虑线程安全问题，有垃圾回收机制；

①堆内存溢出问题：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320153157986.png" alt="image-20260320153157986" style="zoom:50%;" />

自定义堆空间大小，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320153749729.png" alt="image-20260320153749729" style="zoom: 50%;" />

②堆内存诊断

三种检测工具，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320155127951.png" alt="image-20260320155127951" style="zoom:50%;" />

> 在命令行窗口中使用工具，使用“jmap -heap 进程号“命令，就可以查看堆内存占用情况；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320160707153.png" alt="image-20260320160707153" style="zoom:50%;" />

> jconsole使用，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320160357377.png" alt="image-20260320160357377" style="zoom:33%;" />

案例分析，垃圾回收后，内存依然高，解决方法：

进入JVM可视化工具，使用堆dump功能，可以查看堆中占用内存最大的n个对象<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320161904270.png" alt="image-20260320161904270" style="zoom: 33%;" />![image-20260320162031335](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320162031335.png)

> 从图中可以看出，内存占用高的原因是`java.util.ArrayList`这个集合对象，**持有了约 200 个超大的 Student 对象**（每个 1MB），导致堆内存被大量占用；

> 命令行工具中输入jvisualvm可以进入JVM可视化工具，
>
> ![image-20260320161231262](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320161231262.png)
>
> 可以右键单机目标进程，选择堆dump，即可打开堆dump功能界面，从而查看堆中的详细信息；

**5、方法区**

是所有java虚拟机线程共享的，存储类结构相关信息（成员变量、方法数据、成员方法以及构造器代码），方法区在JVM启动时创建；

逻辑上是堆的一部分，具体实现上不一定；

方法区的实现叫做元空间，使用的是本地内存（1.8之前的JDK，实现方法区的方法叫做永久代）；

![image-20260320163908597](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320163908597.png)

> 方法去是一个抽象的内存区域定义，元空间是对方法区的具体物理实现，方法区是房子的设计图纸永久代 / 元空间是按图纸盖出来的实际房子；

①方法区内存溢出

![image-20260320170638322](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320170638322.png)

> 通过自定义类加载器动态生成并加载大量类，元空间内存被持续占用，最终耗尽本地内存；
>
> 动态加载类（程序运行阶段才加载类）是被广泛运用的技术；

手动设置元空间大小，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320170833900.png" alt="image-20260320170833900" style="zoom:33%;" />

空间不足报错，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320170855173.png" alt="image-20260320170855173" style="zoom:50%;" />

②运行时常量池

是方法区的核心组成部分，存储的是每个类的编译期常量 + 运行期动态常量的集合；

二进制字节码组成：类基本信息、类常量池、类方法定义（包含虚拟机指令）；

可以在控制台中使用命令"javap -c 类名.class"对类进行反编译，可以勉强读懂二进制字节码；

类基本信息：

![image-20260320175552770](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320175552770.png)

方法中包含的虚拟机指令：![image-20260320175230432](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320175230432.png)

>解释器执行指令时，根据"#数字"，到常量池中进行查表翻译；

常量池：![image-20260320175250493](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320175250493.png)

类方法定义：

![image-20260320175639324](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260320175639324.png)