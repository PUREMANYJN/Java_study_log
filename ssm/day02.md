### 依赖注入方法

注入：当一个类变成bean时，如何将数据赋值到其成员变量；

1、setter注入-简单类型

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706090448019.png" alt="image-20250706090448019" style="zoom:50%;" />

2、构造器注入-引用类型

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706091358041.png" alt="image-20250706091358041" style="zoom:50%;" />

3、构造器注入-简单类型

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706091434873.png" alt="image-20250706091434873" style="zoom:50%;" />

> 注：setConnectionNuber应该为构造方法BookDaoImpl；

> 为了降低形参名称与实参名称间的耦合度，可以使用指定参数类型或参数位置的方式注入，属性分别为：type、index（替代name属性）（index指的是setter方法中的形参位置）；

> 自己开发的模块推荐使用setter注入；

---

### 依赖自动装配

![image-20250706092724510](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706092724510.png)

> 上图，将bookDao装配进入bookService，bookService中需要有bookDao的setter方法；
>
> 仅适用于引用类型依赖注入；
>
> 按类型注入时，必须保证同一类型的bean在配置中仅有一个，否则必须按名称注入（名称（id）与变量名耦合度高，不推荐使用该方法）；
>
> 自动装配优先级低于setter注入和构造器注入；

---

### 注入集合对象

在bean标签包围下：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706093726159.png" alt="image-20250706093726159" style="zoom: 33%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706093745787.png" alt="image-20250706093745787" style="zoom: 33%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706093813864.png" alt="image-20250706093813864" style="zoom: 33%;" />

---

### 加载properties文件

1、开辟命名空间

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706100014987.png" alt="image-20250706100014987" style="zoom:67%;" />

2、使用空间加载文件

~~~java
<context:property-placeholder location="jdbc.properties">
~~~

> 可以加载多个文件，使用逗号分隔文件名；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706101043321.png" alt="image-20250706101043321" style="zoom: 50%;" />

3、使用属性占位符${}读取文件中属性

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706100410212.png" alt="image-20250706100410212" style="zoom: 67%;" />

---

### 容器

1、创建容器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706101510937.png" alt="image-20250706101510937" style="zoom:50%;" />

**获取bean：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706101625802.png" alt="image-20250706101625802" style="zoom:50%;" />

> BeanFactory时IOC容器的顶层接口，初始化其对象时，加载的bean延迟加载；

---

### 注解开发

*1、使用@Component定义bean：*

在需要注入的类上加上注解，可以在括号中为其起别名；

在配置文件中通过组件扫描加载bean：

~~~java
<context:component-scan base-package="com.itheima"/>
~~~

> com.itheima为目标类所在包

*2、纯注解开发(使用注解代替配置文件)：*

![image-20250706104705117](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706104705117.png)

> @Configuration用于设定当前类为配置类，@ComponentScan用于设定扫描路径；

初始化容器语句也需要修改

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706105010145.png" alt="image-20250706105010145" style="zoom: 50%;" />

*3、其他关键注解：*

@scope  指定bean范围；

> 在类上使用；

@PostConstruct  指定方法在构造方法后运行；

@PreDestroy  指定彻底销毁前运行的方法；

@Autowired  当在一个类中需要使用其他类的对象，可以在其上加上该注解，并且可以去除setter方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706110139265.png" alt="image-20250706110139265" style="zoom:50%;" />

> 可以使用@qualifier("")指定注入bean的名称；

@Value  实现简单类型注入

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706110639965.png" alt="image-20250706110639965" style="zoom:50%;" />

> 可以使用properties文件中的数据：在配置类上使用@PropertySource("")指定properties文件，然后使用${}使用数据即可；
>
> 多文件配置不可以使用通配符，需要使用数组形式；

---

### 第三方bean

1、在配置类（单独建立配置类）中定义一个方法获得要管理的对象

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706111804272.png" alt="image-20250706111804272" style="zoom: 50%;" />

2、在该方法上，添加@Bean注解，表示当前方法的返回值是一个bean

3、在主配置类中加上@Import注解，导入新的配置类

> bean引用类型注入：在方法的形参位置写上需要注入的bean的类型和名称（自动装配）；

----

### Spring整合MyBatis

将配置文件转换为配置类：

![image-20250706140425912](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706140425912.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706140501670.png" alt="image-20250706140501670" style="zoom:67%;" />

---

### 整合JUnit

在启动类上加上注解：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250706141058121.png" alt="image-20250706141058121" style="zoom: 50%;" />

> 分别指定专用类运行器以及配置类所在位置；

---

