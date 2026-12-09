### 类文件结构

**访问标识与继承信息**

该部分信息位于类文件的：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327104700138.png" alt="image-20260327104700138" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327104404793.png" alt="image-20260327104404793" style="zoom:50%;" />

![image-20260327104311964](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327104311964.png)

**成员变量信息**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327104829501.png" alt="image-20260327104829501" style="zoom:50%;" />

![image-20260327104851387](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327104851387.png)

**方法信息**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327105948690.png" alt="image-20260327105948690" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327110021388.png" alt="image-20260327110021388" style="zoom: 50%;" />

**附加属性**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327115106609.png" alt="image-20260327115106609" style="zoom:50%;" />

---

### 字节码指令

方法体内的字节码指令，就是jvm需要执行的方法代码（jvm内部的解释器将指令解释为机器码然后执行）；

**示例一：**

![image-20260327120626607](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327120626607.png)

> 指令都是十六进制的数；
>
> 解释器根据已有的jvm指令集解释指令，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327121400808.png" alt="image-20260327121400808" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327121430228.png" alt="image-20260327121430228" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327121451095.png" alt="image-20260327121451095" style="zoom:50%;" />
>
> 上面的字节码指令事实上就是通过this调用init函数；

**示例二：**

![image-20260327122309568](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327122309568.png)

> jvm解释器执行的顺序是先把对象和参数准备好，然后调方法；
>

**javap工具**

该工具可以，用于反编译class文件，降低分析类文件结构难度；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327122922388.png" alt="image-20260327122922388" style="zoom: 50%;" />

> `ACC_PUBLIC`：表示该类是`public`修饰，可被任意类访问；
>
> `ACC_SUPER`：JDK 1.0.2 之后的类默认带的标志，确保父类方法调用的正确性，现在所有新编译的类都会自动携带；
>
> 多层引用常量池的情况下，使用点的方式直接展示最终引用的目标，并显示引用具体内容；

末尾输出方法信息：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327123106485.png" alt="image-20260327123106485" style="zoom: 50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327123824031.png" alt="image-20260327123824031" style="zoom:50%;" />

> 包含：参数类型、访问修饰符、方法属性、字节码指令、源代码行数与字节码行数对应表、局部变量表、方法参数信息；
>
> 访问标志`ACC_PUBLIC, ACC_STATIC`对应方法修饰符， `ACC_PUBLIC`：公共方法，可被外部调用， `ACC_STATIC`：静态方法，无 `this` 隐式参数；
>
> 栈帧核心配置，Code:  stack=2, locals=1, args_size=1，操作数栈的**最大深度**为 2，局部变量表的槽数为 1，方法参数的**个数**为 1；
>
> LineNumberTable（行号表），`line 6: 0`：源码第 6 行对应字节码偏移量 `0`（即 `getstatic` 指令），对应源码中 `System.out.println("hello world");` 这一行；
>
> LocalVariableTable（局部变量表），记录方法中局部变量的信息；
>
> 方法参数表：MethodParameters，反射时可以直接获取参数名，本方法参数名为 `args`，`flags` 为空；

---

### 图解方法执行流程

1、原始java代码（常量值本来与字节码指令存储在一起，一但值超过了限度就会存入常量池中）<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327154049968.png" alt="image-20260327154049968" style="zoom: 50%;" />

2、编译后字节码文件

3、常量池载入运行时常量池

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327150205394.png" alt="image-20260327150205394" style="zoom:50%;" />

4、方法字节码载入方法区

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327150249704.png" alt="image-20260327150249704" style="zoom:50%;" />

5、main线程开始运行，分配栈帧内存

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327150956291.png" alt="image-20260327150956291" style="zoom:50%;" />

> 绿色代表局部变量表（4），蓝色代表操作数栈（2）；
>
>  <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327150847627.png" alt="image-20260327150847627" style="zoom: 50%;" />
>
> > 两项决定了两个表的大小；

6、执行引擎开始执行字节码

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151042715.png" alt="image-20260327151042715" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151354954.png" alt="image-20260327151354954" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151554589.png" alt="image-20260327151554589" style="zoom: 50%;" />

> istore_1，中的1表示将数据存放到局部变量表的槽位1中；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151711605.png" alt="image-20260327151711605" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151809301.png" alt="image-20260327151809301" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151837193.png" alt="image-20260327151837193" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327151954454.png" alt="image-20260327151954454" style="zoom:50%;" />

> 将槽位1中的数值读入栈帧，iload_2同理；
>
> iload等同于将槽位中的数据复制到操作数栈中，原槽位还有数据；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327152100871.png" alt="image-20260327152100871" style="zoom:50%;" />

>弹出操作栈中的数据并相加，将结果重新压入栈中；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327152236175.png" alt="image-20260327152236175" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327152453138.png" alt="image-20260327152453138" style="zoom:50%;" />

>到常量池中找到成员变量引用，图中的常量存储在堆内存中，所以到堆中找，找到之后将其引用存入操作栈；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327153302981.png" alt="image-20260327153302981" style="zoom:50%;" />

>新的栈帧限定为方法printIn；
>
>新栈帧的参数由之前的栈帧中的操作栈传入；
>
>箭头1，执行引擎根据`#5`，去**运行时常量池**中查找`PrintStream.println(I)V`的符号引用；
>
>箭头2，JVM 完成**符号引用→直接引用**的解析，把常量池中的符号引用，转换为方法区中`println`方法的直接内存地址；

><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327153623828.png" alt="image-20260327153623828" style="zoom:50%;" />

**a++**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327154141579.png" alt="image-20260327154141579" style="zoom:50%;" />

> ++a先执行iinc，然后iload；（因为++a需要将新值拿出来用，所以先在局部变量表中将数值加一，使用时从其中取出放入操作数栈中）
>
> iinc有两个参数，第一个参数指的是第几个槽位自增，第二个参数是自增几；

---

### 字节码指令

**条件判断指令**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327162133755.png" alt="image-20260327162133755" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327162235234.png" alt="image-20260327162235234" style="zoom:50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327162415750.png" alt="image-20260327162415750" style="zoom: 50%;" />
>
> > 如果比较成立就可以使用goto根据指定行号跳转；
>
> 不成立则会继续执行后续字节码，成立跳转到指定行；

**循环控制指令**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327163616897.png" alt="image-20260327163616897" style="zoom:50%;" />

> 判断条件成立，则跳转到指定行；

**题目**

**<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260327164657044.png" alt="image-20260327164657044" style="zoom:50%;" />**

> 结果为0，因为赋值操作实际上是用操作数栈中的数据覆盖局部变量表中的数据，图中x++是先iload_x，然后iinc x 1，所以操作数栈中的数据为初始值0，局部变量的值加1，每次x=x++，将局部变量中的x值都变为0，产生这种结果；
>
> ~~~java
> // 对应代码：x = x++;
> iload_2       // 1. 加载Slot2的x（0），压入操作数栈
> iinc 2, 1     // 2. 直接给Slot2的x +1 → x变为1（不碰操作数栈）
> istore_2      // 3. 弹出栈顶的0，存入Slot2 → x被覆盖回0
> ~~~

**构造方法cinit**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328102336655.png" alt="image-20260328102336655" style="zoom:50%;" />

**构造方法init**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328102938979.png" alt="image-20260328102938979" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328103149304.png" alt="image-20260328103149304" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328103802328.png" alt="image-20260328103802328" style="zoom: 50%;" />

> 28-35是源码中的构造方法；
>
> `aload_0`是实例方法的核心指令，用于获取当前对象引用（this）；
>
>  putfield #3，弹出栈顶的`s1`，再弹出`this`，将值写入`this`的`a`字段，`this.a = "s1"`，栈清空；

**方法调用**

不同的方法调用对应的字节码指令，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328105423866.png" alt="image-20260328105423866" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260328105709127.png" alt="image-20260328105709127" style="zoom:50%;" />

> 指令 0-7，对应`new Demo3_9()`；
>
> 指令 8-21，对应调用四个函数，aload_1从局部变量表 slot1 加载`obj`对象引用，压入操作数栈，用于调用方法，pop，弹出栈顶的`obj_ref`，清空操作数栈（避免多余元素影响后续执行）；
>
> invokestatic属于静态绑定，字节码指令生成时就知道如何找到哪个类的哪个方法，不需要对象引用（aload_1）；
>
> new成功后，就会将其引用的对象存入操作数栈中，dup把栈顶地址复制一份在栈中，后续`invokespecial`会消耗一个引用（调用构造），必须复制一份留作存储，否则对象引用会丢失；
>

