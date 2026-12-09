### 多态的原理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260405164430373.png" alt="image-20260405164430373" style="zoom: 67%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260405164453429.png" alt="image-20260405164453429" style="zoom:67%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260405164704972.png" alt="image-20260405164704972" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328112453131.png" alt="image-20260328112453131" style="zoom:50%;" />

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260405164834543.png" alt="image-20260405164834543" style="zoom:50%;" />

在jvm中使用sql语法寻找Dog类对象，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328113524666.png" alt="image-20260328113524666" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328113550308.png" alt="image-20260328113550308" style="zoom: 50%;" />

对象在内存中的实际表示，**地址 `0x00000001299b6c98`**：这是该 `Dog` 对象在堆内存中的**起始地址**，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328113801602.png" alt="image-20260328113801602" style="zoom:50%;" />

> 对象的元数据视图，展示了对象头（Header）和类型指针的结构，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328114155547.png" alt="image-20260328114155547" style="zoom:50%;" />

查看内存实际地址，先查看想要获取的类型的内存地址，

![image-20260328114210130](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328114210130.png)

> 命令含义：从地址 `0x00000001299b6c98` 开始，读取 **2 个机器字长**（Word）的数据；
>
> 0x00000001c794028，这是一个**指针**，指向方法区中该类的元数据信息；

在inspector中输入上面获取到的地址，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328120359006.png" alt="image-20260328120359006" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328120447038.png" alt="image-20260328120447038" style="zoom:50%;" />

> dog类在jvm中的实际情况，包含常量池的指针地址等；

类中的多态方法存放在虚方法表中，虚方法表的实际内存地址与class地址存在偏移量为1B8，因此要在028基础上加上1B8才能获取到地址，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328121206012.png" alt="image-20260328121206012" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328121217409.png" alt="image-20260328121217409" style="zoom:50%;" />，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328121307149.png" alt="image-20260328121307149" style="zoom:50%;" />

> 获取到真是虚方法表地址后，根据表长，可以获取到表中信息，也就是支持方法重写的方法地址；

为了查看虚拟表实际的方法地址与类是否有关系，需要查看dog类，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328121811217.png" alt="image-20260328121811217" style="zoom:50%;" />

> 可以看到dog中的eat方法与虚方法表中实际的方法地址（最后一行）一致，其他类同理；
>
> 通过对象找到其class类，再通过class类获取到虚方法表，表中记录的实际上就是类中方法的实际入口地址：
>
> ![image-20260328122542420](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328122542420.png)
>
> 虚方法表在类加载连接过程中就会生成；

**总结**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328145129339.png" alt="image-20260328145129339" style="zoom: 50%;" />

> jvm有专门使用方法优化了查找；

---

### 异常处理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328145612064.png" alt="image-20260328145612064" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328145842319.png" alt="image-20260328145842319" style="zoom:50%;" />

> 8到11是catch中的逻辑，由异常表（Exception table）进行操控，from to指的是监测代码范围，如果监测代码出现异常，则与type中的异常进行匹配，如果一致进入target指定的行数开始执行；
>
> astore_2是将栈顶的异常对象引用弹出，存入局部变量表 `slot 2`，对应代码中的catch (Exception e)里的异常变量 e；

**多个catch块情况**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328150716319.png" alt="image-20260328150716319" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328150731291.png" alt="image-20260328150731291" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328151131990.png" alt="image-20260328151131990" style="zoom:50%;" />

> from 2 to 5是监测2到4行；
>
> 因为异常出现时，只能进入Exception table中一个分支，所以局部变量表slot 2位置被共用；

**multi-catch情况**

多个异常可以写在一起；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328151302320.png" alt="image-20260328151302320" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328151328559.png" alt="image-20260328151328559" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328151601601.png" alt="image-20260328151601601" style="zoom: 50%;" />

> 让三个不同类型的异常的入口一致；

**finally**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328151656308.png" alt="image-20260328151656308" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328151732639.png" alt="image-20260328151732639" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328153305243.png" alt="image-20260328153305243" style="zoom:50%;" />

> finally块中的字节码会出现在所有分支中；
>
> 为了确保finally块中的代码可以在业务代码出现任何错误（错误无法被catch匹配）的情况下都能够被运行，  需要添加监测，跳转到21行，将异常存储到slot3（无法看到但是存在 ）中，执行finally的代码，然后将slot3中的引用放入操作栈，最后throw出去，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328153328432.png" alt="image-20260328153328432" style="zoom:50%;" />

**面试题1**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328153912017.png" alt="image-20260328153912017" style="zoom:50%;" />

> 打印20；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328154319565.png" alt="image-20260328154319565" style="zoom:50%;" />

>
> return 10在字节码里**留下了 “准备值 + 暂存” 的痕迹**，但因为 `finally` 里的 `return 20` 会直接终止方法，编译器直接删掉了 `return 10` 对应的返回指令，所以你看不到它的 `ireturn`，最终方法只会返回 20；
>
> 如果finally块中有return，则字节码中会有ireturn，athrow就不会出现，导致异常会被吞掉（异常会被finally块中的ireturn吞掉），
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328155347294.png" alt="image-20260328155347294" style="zoom:50%;" />
>
> 上图代码就不会打印任何错误信息；

**面试题2**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328155459928.png" alt="image-20260328155459928" style="zoom:50%;" />

> 打印10；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328155606077.png" alt="image-20260328155606077" style="zoom:50%;" />

> 结果为10的关键原因是，返回值会被暂存到局部变量表中，后续的值修改不会影响它；

**synchronized**

加锁以及出现异常后如何解锁，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328161842037.png" alt="image-20260328161842037" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328161954065.png" alt="image-20260328161954065" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328162732657.png" alt="image-20260328162732657" style="zoom:50%;" />

> 0-7为new Object();；
>
> monitorenter对lock引用的对象执行加锁；
>
> monitorexit解锁；
>
> 异常表监测同步代码块中代码，出现异常，执行25-28行字节码，存储异常信息、取出lock引用、调用monitorexit解锁；

---

### 编译期处理：**语法糖**

![image-20260328163203859](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328163203859.png)

以下代码都是借助了javap工具对源码进行反编译，得到结果都是class字节码，为了方便阅读将使用伪代码的方式展示：

**①默认构造器**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328163446251.png" alt="image-20260328163446251" style="zoom:50%;" />

**②自动拆装箱**

integer转为int，生成代码自动转换，

![image-20260328164632770](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328164632770.png)

**③泛型集合取值**

![image-20260328165154551](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328165154551.png)

![image-20260328165036411](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328165036411.png)

> 真正的字节码文件中可以看到执行时所有类型都被转换为Object类型；

虽然有泛型擦除，但是有LocalVariableTypeTable（局部变量类型表）记录，方法中参数的一些信息，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328165846142.png" alt="image-20260328165846142" style="zoom:50%;" />

**④泛型反射**

方法的参数和返回值上泛型信息能够通过反射机制获取，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328170315314.png" alt="image-20260328170315314" style="zoom: 50%;" />

> 泛型参数就是源码中尖角号里面的类型信息；
>
> LocalVariableTypeTable（局部变量类型表）中的泛型信息无法通过反射机制获取；

**⑤可变参数**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328170733679.png" alt="image-20260328170733679" style="zoom:50%;" />

> 变换后代码中的数组长度根据输入参数个数决定；
>
> 如果传入参数为null，则会创建一个空数组，而不是将null传入；

**⑥foreach循环**

整数数组遍历：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328170928431.png" alt="image-20260328170928431" style="zoom:50%;" />

List数组遍历：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328171313022.png" alt="image-20260328171313022" style="zoom:50%;" />

>foreach循环写法，能够配合数组，以及所有实现了Iterable接口的集合类一起使用，其中Iterable用来获取集合的迭代器(Iterator)，
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328172829702.png" alt="image-20260328172829702" style="zoom:50%;" />

**⑦switch字符串**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328173128003.png" alt="image-20260328173128003" style="zoom:50%;" />

源码被编译器转换后：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328173419002.png" alt="image-20260328173419002" style="zoom: 50%;" />

> 在第一个switch中，既有hashCode又有equals，hashCode是为了提高效率，减少可能的比较（因为大部分的字符串hashCode都不一样），而equals是为了防止hashCode冲突，例如BM和c，这两个字符串的hashCode值都是2123；

**⑧switch枚举类**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328174134000.png" alt="image-20260328174134000" style="zoom:50%;" />

转换后，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328174443774.png" alt="image-20260328174443774" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328174503293.png" alt="image-20260328174503293" style="zoom:50%;" />

> foo中接收到的参数为Sex.MALE或Sex.FEMALE；

**⑨枚举类**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328175203206.png" alt="image-20260328175203206" style="zoom: 50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328175724636.png" alt="image-20260328175724636" style="zoom:50%;" />     

> 继承 `Enum<Sex>`：所有 Java 枚举都隐式继承 `java.lang.Enum<E>`，这是枚举的父类，提供了 `name()`、`ordinal()` 等核心方法，这两个方法提供了名称、序号等基础能力，这是枚举功能的底层支持。
>
> super(name,ordinal)是调用父类 `Enum` 的构造器，将枚举常量的**名字**（`name`）和**序号**（`ordinal`）传递给父类，这两个值会被 `Enum.name()` 和 `Enum.ordinal()` 方法使用。
>
> `values()` 方法：获取所有枚举常量，返回 **`$VALUES` 数组的克隆副本 ：**
>
> - 保证外部无法修改内部的 `$VALUES` 数组，避免破坏枚举常量的完整性。
>- 调用方可以遍历返回的数组，获取所有枚举常量。
> 
> `valueOf(String name)` 方法：通过名字查找枚举，（如 `Sex.valueOf("MALE")` 返回 `MALE` 实例，实例结构为`name`（`"MALE"`）和 `ordinal`（`0`）标识）；

