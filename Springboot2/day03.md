### 异常处理 ssm day5

---

### 多条件查询前端请求

![image-20250821103116698](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821103116698.png)

组织查询参数，拼接到url请求地址中；

在后端，可以使用方法形参直接接收url中的参数值：

*表现层：*

![image-20250821103951647](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821103951647.png)

*业务层：*

![image-20250821103811362](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821103811362.png)

---

### SpringBoot项目快速打包运行

**Windows系统下：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821110351291.png" alt="image-20250821110351291" style="zoom: 33%;" />

使用maven插件可以保证打包得出的jar包可以被正常运行，因为打包时，项目依赖的jar包以及jar包描述文件（MANIFEST.MF其中标识主启动器类）也会被打包；![image-20250821111541408](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821111541408.png)

  *运行时显示端口被占用：*处理方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821112135274.png" alt="image-20250821112135274" style="zoom:50%;" />

**临时属性：**可以在运行jar包时，设置临时属性；

![image-20250821124833865](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821124833865.png)

设置多个属性时，需要使用空格分隔开；

> 命令行中配置的信息优先级高于配置文件中信息；

启动类接收的参数（args）就是程序运行的相关配置参数：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821125905950.png" alt="image-20250821125905950" style="zoom: 50%;" />

**配置文件分类：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821134921230.png" alt="image-20250821134921230" style="zoom: 50%;" />

①开发时，可以有两个级别的配置文件，一个是开发时使用的，另一个是项目经理做最终程序总控的：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821130526883.png" alt="image-20250821130526883" style="zoom:50%;" />

②运维时，项目被打包为jar包后，同层目录下也可以有一个配置文件（运维人员使用），该配置文件覆盖项目中的所有配置；另一个是在同层目录下建立一个config文件夹，其中存放一个配置文件（运维组长使用）；

> 不同种类的配置文件中的配置信息相互叠加，冲突的属性高级别文件覆盖低级别文件；

**自定义配置文件名：**

需要设置配置文件的名称：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821135952661.png" alt="image-20250821135952661" style="zoom: 50%;" />

设置方法1：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821140021057.png" alt="image-20250821140021057" style="zoom: 50%;" />

设置方法2：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821140209850.png" alt="image-20250821140209850" style="zoom: 50%;" />

> 可以同时设置多个配置文件路径，设置在后的优先生效；

---

### 多环境开发   ssm day6

 可以根据功能对配置文件进行拆分：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821142843788.png" alt="image-20250821142843788" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821143548873.png" alt="image-20250821143548873" style="zoom:50%;" />

启动一个环境时，会同时启动其对应的环境组；

---

### 日志

**作用：**<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821145715743.png" alt="image-20250821145715743" style="zoom: 50%;" />

~~~java
//在需要记录日志的类中，创建记录日志对象
private static final Logger log = LoggerFactory.getLogger(BookController.class)
~~~

共有四个常用日志级别：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821150226960.png" alt="image-20250821150226960" style="zoom:50%;" />

> 控制台默认仅显示info以上级别日志，debug无法显示；
>
> 可以在配置文件中添加配置，使得debug可以显示：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821150635732.png" alt="image-20250821150635732" style="zoom: 50%;" />

可以在配置文

件中为指定包设置日志级别：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821151258659.png" alt="image-20250821151258659" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821151223817.png" alt="image-20250821151223817" style="zoom:50%;" />