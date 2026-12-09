### 自定义starter（自动配置原理运用）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117154207213.png" alt="image-20260117154207213" style="zoom:50%;" />

1、新建一个工程，删除其中的测试板块、初始化pom文件：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117161442839.png" alt="image-20260117161442839" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117155108677.png" alt="image-20260117155108677" style="zoom:50%;" />

2、新建类，编写业务代码

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117160203629.png" alt="image-20260117160203629" style="zoom: 50%;" />

3、新建一个自动配置类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117160620043.png" alt="image-20260117160620043" style="zoom:50%;" />

4、新建resources   spring.factories文件，在其中加载自动配置类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117160547093.png" alt="image-20260117160547093" style="zoom:50%;" />

![image-20260117160603516](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117160603516.png)

5、对工程执行安装操作

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117161242545.png" alt="image-20260117161242545" style="zoom:50%;" />

6、在需要使用的工程中，导入坐标

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117161413087.png" alt="image-20260117161413087" style="zoom: 67%;" />

> artifactId标签包裹这的是自定义starter的所在工程名；

然后在需要使用的业务中，使用Autowired导入即可：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117161721066.png" alt="image-20260117161721066" style="zoom:67%;" />

> 导入类名与自定义starter中定义的业务方法名相同；

---

### 自定义starter中使用属性配置设置功能参数

**设置步骤：**

1、新建用于设置属性值的类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117164956843.png" alt="image-20260117164956843" style="zoom: 50%;" />

2、使用注解绑定配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117165236720.png" alt="image-20260117165236720" style="zoom:50%;" />

在自动配置类中需要使用注解启用绑定配置的注解：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117170418706.png" alt="image-20260117170418706" style="zoom:50%;" />

>tools.ip不是配置文件名，而是配置前缀：
>
><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117165933303.png" alt="image-20260117165933303" style="zoom:50%;" />

3、使用时，

~~~java
@Autowired
private IpProperties ipProperties

int cc = ipProperties.cycle
~~~

问题1：业务在使用配置文件中的数据时，可以直接使用点点的形式获取<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117171908003.png" alt="image-20260117171908003" style="zoom: 67%;" />，那么IpProperties.java（用于接收配置文件中参数的类）的作用就失去了；

解决：将用于接收配置文件中参数的类加载为bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117172416509.png" alt="image-20260117172416509" style="zoom:67%;" />，业务类就可以使用获取bean中参数的方式获取数据：



<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117172758878.png" alt="image-20260117172758878" style="zoom: 67%;" />

问题2：也无法使用常规形式进行获取数据：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117174205684.png" alt="image-20260117174205684" style="zoom:67%;" />

解决：可以将用于接收配置文件中参数的类注册为自定义名称的bean，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117175540458.png" alt="image-20260117175540458" style="zoom: 67%;" />

> 只有关掉之前在自动配置类中的注解才可以使得bean成功创建：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117175828281.png" alt="image-20260117175828281" style="zoom:67%;" />
>
> 因为@EnableConfigurationProperties(IpProperties.class)，强制创建一个 `IpProperties` 类型的 Bean（即使该类没有 `@Component` 等注册注解），**重复注册 Bean**；

即可正常使用，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260117175608117.png" alt="image-20260117175608117" style="zoom: 67%;" />

**可以设置拦截器，让大量业务使用到自定义starter的内容：**

在starter中定义拦截器，而不是在调用starter的业务工程中定义；

**开启yml提示功能：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119152919992.png" alt="image-20260119152919992" style="zoom: 67%;" />

1、在自定义starter中添加依赖，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119152738664.png" alt="image-20260119152738664" style="zoom: 67%;" />

2、运行自定义starter工程，发现多了一个文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119153056185.png" alt="image-20260119153056185" style="zoom:67%;" />

在yml文件中配置信息时，出现两组提示

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119153228314.png" alt="image-20260119153228314" style="zoom:50%;" />

3、将之前添加的依赖去除，属性maven，在yml文件中配置信息时，出现一组提示；

> 想要在提示中给出配置信息选项，需要编辑json文件：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119153739957.png" alt="image-20260119153739957" style="zoom:50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119154012911.png" alt="image-20260119154012911" style="zoom:50%;" />
