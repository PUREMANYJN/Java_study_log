### 编译期处理：**语法糖**

**⑩try-with-resources**

这是对需要关闭的资源处理的特殊语法，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329104621000.png" alt="image-20260329104621000" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329104706122.png" alt="image-20260329104706122" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329104849414.png" alt="image-20260329104849414" style="zoom:50%;" />

> 判断资源是否为空就是为了辨别第一个try中的资源打开是否成功；
>
> t.addSuppressed()是将close产生的异常添加到变量t中，又称添加压制异常，作用是在<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329110332081.png" alt="image-20260329110332081" style="zoom:50%;" />中产生的异常与资源关闭的异常都可以保留下来；
>
> finally块中的代码就是关闭资源的逻辑；

**方法重写时的桥接方法**

方法重写时返回值分两种情况：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329113321874.png" alt="image-20260329113321874" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329113455708.png" alt="image-20260329113455708" style="zoom:50%;" />

> 该桥接方法仅对java虚拟机可见；

**匿名内部类**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329113845396.png" alt="image-20260329113845396" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329113937991.png" alt="image-20260329113937991" style="zoom:50%;" />

引用了局部变量的匿名内部类，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329114326978.png" alt="image-20260329114326978" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329114347331.png" alt="image-20260329114347331" style="zoom:50%;" />

> 语法上要求局部变量必须是final的原因，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329114832206.png" alt="image-20260329114832206" style="zoom:50%;" />

---

### 类加载阶段：加载

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329115504869.png" alt="image-20260329115504869" style="zoom:50%;" />

> 类镜像相当于是java对象与c++数据结构之间的桥梁；
>
> instanceKlass这样的元数据存储在方法区中，但是_java_mirror存储在堆中：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329115913512.png" alt="image-20260329115913512" style="zoom:50%;" />
>
> > 绿色是 Java 代码访问类元数据的入口，类的静态变量、指向元空间 `instanceKlass` 的地址（用于关联底层类元数据即图中红色区域）；
> >
> > 黄色为实例，对象头：存储类地址（指向 `Person.class`）、Mark Word（哈希码、GC 年龄、锁状态等），实例数据：对象的成员变量（每个实例独立存储）；
> >
> > `instanceKlass`（元空间） ↔ `Person.class`（堆）：通过 `_java_mirror` 双向绑定，实现了 “底层类元数据” 和 “Java 层 Class 对象” 的互通，让 Java 代码能通过 Class 对象访问类的结构信息；
> >
> > 图中箭头，实现了 “实例 → Class → 元数据” 的查找链路，支撑方法调用、属性访问等行为；

---

### 类加载阶段：连接

**①验证**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329120914358.png" alt="image-20260329120914358" style="zoom:50%;" />

**②准备**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329151743915.png" alt="image-20260329151743915" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329152123981.png" alt="image-20260329152123981" style="zoom:50%;" />

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329151501404.png" alt="image-20260329151501404" style="zoom:50%;" />
>
>> 这是准备阶段，static final的变量c在准备阶段赋值；
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329151712167.png" alt="image-20260329151712167" style="zoom:50%;" />
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329151551350.png" alt="image-20260329151551350" style="zoom:50%;" />
>
>> 上两图都是初始化阶段；
>>
>> static final的应用类型变量e，在初始化阶段赋值；

**③解析**

解析就是将常量池中的符号引用解析为直接引用，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329160009218.png" alt="image-20260329160009218" style="zoom:50%;" />

> 默认情况下，类懒惰加载，就是使用类C，但是没有使用到类D，那么D就不会被加载；

类未被解析的表现，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329155648287.png" alt="image-20260329155648287" style="zoom:50%;" />

> 这是类C的常量池；

类被解析（代码中不使用类加载器，使用new C()），表现为引用类的常量池中可以看到该类的内存地址：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329154642036.png" alt="image-20260329154642036" style="zoom: 50%;" />

> 也就是将常量池中的符号引用解析为直接引用；

>**查看运行类在虚拟机中的状态**
>
>保持代码运行，控制台输入jps查看运行线程号，
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329154237534.png" alt="image-20260329154237534" style="zoom: 50%;" />
>
>打开HSDB，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329154318251.png" alt="image-20260329154318251" style="zoom:50%;" />
>
>输入线程号，
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329154411740.png" alt="image-20260329154411740" style="zoom:50%;" />
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329154457224.png" alt="image-20260329154457224" style="zoom:50%;" />

**④初始化**

就是调用<cinit>()V，虚拟机会保证该类的构造方法的线程安全；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329160708285.png" alt="image-20260329160708285" style="zoom:50%;" />

> 类对象.class在加载阶段就完成了；
>
> Class.forName(String name, boolean initialize, ClassLoader loader)，第二个参数 `initialize = false` 的核心含义：加载并链接该类，但不执行类的初始化；

判断类是否初始化，就看类中的静态代码块是否执行；

**练习1**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329162821795.png" alt="image-20260329162821795" style="zoom:50%;" />

> a、b不会导致E初始化，因为它们在准备阶段赋值；
>
> c会导致E初始化，因为它需要在初始化阶段使用类型转换，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329163022523.png" alt="image-20260329163022523" style="zoom:50%;" />

**练习2**

自定义懒加载类：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329165405223.png" alt="image-20260329165405223" style="zoom:50%;" />

> 由于构造器为私有，外部无法调用，只能调用类内方法新建类实例，就可以保证该类只有在使用实例的时候（外部调用getInstance：Singleton.getInstance()）才会进行加载、连接、触发；
>
> 懒加载的体现：外部调用test方法，不会打印 `lazy holder init`，说明 `LazyHolder` 内部类没有被加载、初始化，单例实例也没有被创建；
>
> 静态方法或变量可以直接使用类名进行调用；

----

### 类加载器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329165802364.png" alt="image-20260329165802364" style="zoom:50%;" />

> 加载器在加载类之前，会询问上级加载器，当前类是否已经加载（双亲委派加载方式）；
>
> Bootstrap ClassLoader不是一个 Java 类，而是 JVM 内部的本地代码实现，因此在 Java 代码层面无法直接获取它的对象实例或调用它的方法；

**①启动类加载器（Bootstrap ClassLoader）**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329171039284.png" alt="image-20260329171039284" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329171220692.png" alt="image-20260329171220692" style="zoom:50%;" />

>命令行表示，使用java命令启动类；
>
>Class.forName可以完成类加载、做类的连接和初始化操作；
>
>打印类加载器名称，打印的如果是null，那么就是Bootstrap ClassLoader；

**②扩展类加载器**

应用程序的路径下和扩展类路径下存在同名类时，扩展类加载器会加载扩展类路径下的类，而应用程序加载器就不会加载应用程序的路径下的类，因为双亲委派加载方式；

添加扩展类（以jar包方式存在）方式：

![image-20260329173223399](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329173223399.png)

**双亲委派模式**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329173428006.png" alt="image-20260329173428006" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329173649176.png" alt="image-20260329173649176" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329173927834.png" alt="image-20260329173927834" style="zoom:50%;" />

> 进入第二个if说明父类加载器全部加载失败，需要调用findClass(name)这个自定义类加载器去重写具体的加载逻辑；
>
> findClass()根据传入的**类全限定名**（如 `java.lang.String`），从**自定义位置**读取类的字节码数据（`.class` 文件），并将字节码转换为 JVM 能识别的 `Class` 对象；
>
> 如果不重写该findClass()，自定义的类加载器无法加载任何类；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329174143278.png" alt="image-20260329174143278" style="zoom: 50%;" />

> 使用loadClass()加载类；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260329174310764.png" alt="image-20260329174310764" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330101547176.png" alt="image-20260330101547176" style="zoom:50%;" />
>
> ![image-20260330101710504](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260330101710504.png)
>
> > 上一级的loadClass逻辑与该逻辑一致；

