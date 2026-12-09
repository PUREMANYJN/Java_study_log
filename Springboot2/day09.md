### bean的加载方式

**方法一：**XML+注解方式声明，使用注解添加bean时，需要在xml文件中进行额外配置：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251012114507744.png" alt="image-20251012114507744" style="zoom: 50%;" />

> 新建命名空间context，共需要修改5处；
>
> 标签context中，指定加载bean所在的位置；

**方法二：**在XML文件中使用bean标签，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260114122231624.png" alt="image-20260114122231624" style="zoom: 80%;" />

**方法三（配置类+扫描+注解）：**使用配置类替代配置文件XML，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260114142045263.png" alt="image-20260114142045263" style="zoom:50%;" />

![image-20251012120102378](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251012120102378.png)

> 启动类中需要标明使用的配置类；
>
> 第三方bean配置时的方法名就是bean名称；

**方法四：**使用bean工厂：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251012121403793.png" alt="image-20251012121403793" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260114143630454.png" alt="image-20260114143630454" style="zoom: 67%;" />

> 造出来的bean类型与工厂类的泛型一致；
>
> 三个实现的接口函数：1、创建并返回由该工厂类生产的 Bean 实例；2、返回当前工厂类所生产的 Bean 的类型；3、创建的bean是否单例；
>
> 优点：可以在工厂中为bean进行初始化操作；

**方法五：**在配置类中使用注解@Import、@ImportResource：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013110801583.png" alt="image-20251013110801583" style="zoom: 50%;" />

> 如果导入的是配置类，不仅仅配置类会被加载为bean，其下所包含的方法也会被加载为bean；
>
> 启动类中使用SpringConfig5：![image-20251013115915660](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013115915660.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013121246102.png" alt="image-20251013121246102" style="zoom:50%;" />

>@ImportResource用于摘取配置文件中的bean；

配置注解的属性： 

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013110016062.png" alt="image-20251013110016062" style="zoom: 50%;" />

该属性为true时，表示调用类中方法，返回的对象是从容器中获取到的（容器中存在该对象时），而不是重新创建的；

**方法六：**启动类中手动添加bean：

![image-20251013111913952](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013111913952.png)

> 同名bean按照最后一个为准；

**方法七：**（使用方式，将实现了接口的类import到配置类中）

实现对容器中bean的裁定，例如，对现有bean覆盖，进而达成不修改源代码的情况下更换实现的效果；

![image-20251013144919843](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013144919843.png)

> 通过`getBeanDefinition()`得到描述`Dog`类型 Bean 的元数据对象；
>
> `registerBeanDefinition("yellow", beanDefinition)`：把前面构建好的`Dog`类型 Bean 定义，以 yellow的标识注册到 Spring 容器中；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013144946904.png" alt="image-20251013144946904" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013145014484.png" alt="image-20251013145014484" style="zoom:67%;" />

> 自定义类继承接口--》在配置类中导入自定义类--》在启动类中传入配置类；

**方法八：**bean定义注册的后处理器，等系统的bean定义全部完成，才开始执行，对于容器中的bean有最终裁定权 （对于之前注册的bean可以起到覆盖的作用，eg，先用任意的方式注册一个名为bookService的bean，在后处理器中又注册了一个同名bean，则后处理器中注册的bean生效）；![image-20251013150913424](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013150913424.png)

> 通常将接口的实现类作为bean去加载；

**方法九：**（使用方式，将实现了接口的类import到配置类中）![image-20260114163231938](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260114163231938.png)

> string数组中存储的是需要加载为bean的类的全路径类名；

在配置类中import(MyImportSelector.class)，`metadata`参数，就对应MyImportSelector.class这个配置类的注解相关信息（比如该类有没有某个注解、注解的属性是什么等）；

使用该方法可以实现，在类加载为bean之前，对该类进行判断，只有该类满足要求才能将类加载为bean；

---

### bean加载控制

加载控制，选择性加载bean；

**编程式加载bean：**

所有加载方式中，只有4种方式能够使用编程式加载bean；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260115210901802.png" alt="image-20260115210901802" style="zoom:50%;" />

使用实例：

新建一个类，实现接口ImportSelector的方法selectImports，![image-20251013114842976](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013114842976.png)

metadata的指向为导入该类的类名：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251013115015365.png" alt="image-20251013115015365" style="zoom:67%;" />

> 该情况中，metadata代表着SpringConfig6；

**注解式加载bean：**

可以使用注解控制bean加载，注解添加在需要注入为bean的类上：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251014104838905.png" alt="image-20251014104838905" style="zoom:50%;" />

> conditional注解有许多派生注解，可以根据需求选择，第二、三个注解分别为当存在某类、不存在某类时加载tom为bean；

---

### bean依赖的属性配置（升级版）

**原版：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251014113832062.png" alt="image-20251014113832062" style="zoom:50%;" />

![image-20260116101742026](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116101742026.png)

**升级版：**

创建一个专门用于封装卡通类属性的类：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116102649970.png" alt="image-20260116102649970" style="zoom:50%;" />

然后在卡通类中注入该类的bean，即可实现属性配置：

![image-20260116103201101](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116103201101.png)

> 升级版优点：类，可以有选择性的使用自己设置的属性值或使用从配置文件中导入的属性值；

---

### 自动配置原理

![image-20251014120104743](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251014120104743.png)

**源码分析：**

从启动类中的@SpringBootApplication开始分析，其下包含的所有注解及子注解：

![image-20260116110840568](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116110840568.png)

其中，![image-20260116111311632](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116111311632.png)

Spring 用来扫描标注了 @Component、@Service、@Controller、@Repository 等注解的类，同时使用excludeFilters属性，让 Spring 扫描时跳过某些类，不将其注册为 Bean；

需要重点关注的是：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116111559298.png" alt="image-20260116111559298" style="zoom: 67%;" />

**1、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116113751551.png" alt="image-20260116113751551" style="zoom:33%;" />解读：**

![屏幕截图 2026-01-16 112724](C:\Users\y\Pictures\Screenshots\屏幕截图 2026-01-16 112724.png)

> 使用的是一种bean加载方式；
>
> **①register()**，两个参数，第一个参数为bean注册器，第二个参数为获取启动类所在包路径：
>
> ![image-20260116113142552](C:\Users\y\Pictures\Screenshots\屏幕截图 2026-01-16 113141.png)
>
> register()中的BEAN为当前函数所在位置的包路径；先判断是否加载过BEAN，如果没有加载过则使用bean注册器，注册BEAN路径下类的bean；
>
> **②BasePackagesBeanDefinition()，**
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116113916114.png" alt="image-20260116113916114" style="zoom: 67%;" />
>
> 其中三个函数，第三个函数将传入的包路径记录下来，方便下次扫描使用；

总结，该导入类，设置当前配置所在的包作为扫描包，后续要针对当前包进行扫描；

**2、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116121115010.png" alt="image-20260116121115010" style="zoom:50%;" />解读：**

![image-20260116121215144](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116121215144.png)



实现的接口分为三大类：以Aware结尾的、DeferredImportSelector、Ordered；

**①Aware**，能够让普通功能类，获取到更多非常规资源：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116122121745.png" alt="image-20260116122121745" style="zoom: 50%;" />

所有Aware的接口都有一个实现方法setXXXXX；

**②Ordered**，管理大量类在加载为bean时的加载顺序；

**③DeferredImportSelector**，该类中定义了全新接口Group，该接口的实现函数中，有一个process()：

![屏幕截图 2026-01-16 150003](C:\Users\y\Pictures\Screenshots\屏幕截图 2026-01-16 150003.png)

a、该函数为主体方法，![image-20260116150748066](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116150748066.png)

> 先判断原注解（@SpringBootApplication）是否为可用注解，
>
> 然后获取原注解的所有属性（实际是@EnableAutoConfiguration的内部属性，指定配置技术集时使用字符串名称配还是class类形式配），
>
> getCandidateConfigurations()，
>
> ![image-20260116151811729](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116151811729.png)
>
> >使用loadFactoryNames方法得到集合：![image-20260116151844915](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116151844915.png)
> >
> >> LoadSpringFactories，
> >>
> >> ![屏幕截图 2026-01-16 152200](C:\Users\y\Pictures\Screenshots\屏幕截图 2026-01-16 152200.png)
> >>
> >> 通过类加载器获取Resources外部资源（**4、获取技术集中的所有信息**💕💕💕），其中的常量为"META-INF/spring.factories"文件名称，其中配置了大量factory工厂： ![image-20260116153200333](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116153200333.png)

自动配置实例：

1、factory工厂文件中存有一个加载项

![image-20260116155743873](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116155743873.png)

2、搜索到类RedisAutoConfiguration

![image-20260116155927446](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116155927446.png)

> ①加载bean的前提为存在RedisOperations.class类，加上redis的pom依赖后，RedisOperations.class类才会出现（**5、将技术集中具有使用条件的技术约定出来**💕💕💕）
>
> ②使用升级版bean依赖的属性配置，将配置文件中的配置信息加载到redis相关bean中（**6、将设置集作为默认配置加载**💕💕💕）
>
> ③只有导入相关字节码文件，才能有效为相应对象配置属性：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116160908352.png" alt="image-20260116160908352" style="zoom:50%;" />

**总结：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116162405520.png" alt="image-20260116162405520" style="zoom:67%;" />

---

### 自定义自动配置

**新增自动配置：**

1、新建spring.factories文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116162757026.png" alt="image-20260116162757026" style="zoom: 67%;" />

2、编辑文件

![image-20260116163034316](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116163034316.png)

![image-20260116163107102](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116163107102.png)

3、启动类即可做到：在不手动导入CartoonCatAndMouse.class的情况下，依然可以加载到该类的bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116163223595.png" alt="image-20260116163223595" style="zoom:67%;" />

**修改原有自动配置：**

在配置文件中设置，

![image-20260116163953167](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260116163953167.png)
