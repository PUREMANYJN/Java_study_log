### 属性

可以使用变量表示坐标参数；

1、定义属性

~~~java
<properties>
    <spring.version>5.2.10.RELEASE</spring.version>
</properties>
~~~

2、引用属性

~~~java
<dependency>
	<groupId>..</groupId>  
    <artifactId>..</artifactId>
    <version>spring.version</version>
</dependency>
~~~

*版本管理：*

![image-20250712091113333](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712091113333.png)

---

### 多环境开发（maven）

1、定义多环境

在pom文件中设置；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712091721971.png" alt="image-20250712091721971" style="zoom: 50%;" />

2、使用多环境

手动指定使用哪个环境：点击右侧maven按钮，执行命令

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712091843188.png" alt="image-20250712091843188" style="zoom: 50%;" />

> 执行右侧功能时，会默认先完成测试，可以通过执行指令或在配置文件中编写代码，跳过指定测试程序；

---

### 私服

是一台独立的服务器，用于解决团队内部的资源共享与资源同步问题；

**私服仓库分类：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712094400709.png" alt="image-20250712094400709" style="zoom: 50%;" />

> 一个仓库组中有若干个宿主仓库，所有仓库组共用一个代理仓库；

**资源上传与下载：**

实际的开发成果需要通过本地仓库上传到私服仓库；

上传和下载时，都需要知道私服的用户名和密码，下载时还需要知道仓库组地址；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712100014293.png" alt="image-20250712100014293" style="zoom: 67%;" />

**在setting.xml文件中配置这些信息：**

1、配置本地访问仓库权限

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712100558013.png" alt="image-20250712100558013" style="zoom: 67%;" />

> id指明可以访问的库名，其他两个属性指明可以访问的用户名和密码；

2、指明私服访问路径

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712100830575.png" alt="image-20250712100830575" style="zoom: 67%;" />

> id指明仓库组id；

**在pom文件中配置，当前工程应该存入哪个仓库：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712101904273.png" alt="image-20250712101904273" style="zoom:50%;" />

> 标签repository和snapshotRepository指的是正式版和临时版仓库；

**点击右侧deploy按钮，将工程部署到私服中：**

> 代理仓库可以设置访问哪一个中央仓库：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712102738643.png" alt="image-20250712102738643" style="zoom: 33%;" />

---

### SpringBoot

用于简化Spring程序的初始搭建及开发过程；

**Spring程序和SpringBoot程序对比：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712104748864.png" alt="image-20250712104748864" style="zoom: 50%;" />

**项目快速启动：**

1、使用右侧打包按钮，将整个项目打包

2、打包生成jar包

3、在jar包目录下，调出cmd，输入java -jar 文件名，即可运行项目

**项目运行基础：**

起步依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712112358768.png" alt="image-20250712112358768" style="zoom: 50%;" />

> 其中包含一套依赖坐标及版本号

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712112409984.png" alt="image-20250712112409984" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712112634563.png" alt="image-20250712112634563" style="zoom:50%;" />

可以通过排除继承依赖，来变更起步依赖项：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712113320579.png" alt="image-20250712113320579" style="zoom: 50%;" />

**配置文件：**

*共有三种配置方式：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712134956665.png" alt="image-20250712134956665" style="zoom: 50%;" />

> 当三种文件都存在时，properties->yml->yaml顺序加载，不同的配置信息都会保留；
>
> 主要使用yml方式；
>
> 如果属性值中出现转义字符，需要使用双引号包裹；

*yaml语法规则：*大小写敏感、层级使用多行和缩进表示（使用空格控制缩进）、属性值前面必须有空格；

***获取配置文件中数据方法：***

①使用@Value读取单个数据

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712140913236.png" alt="image-20250712140913236" style="zoom:50%;" />

②封装全部数据到Environment对象

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712141020345.png" alt="image-20250712141020345" style="zoom:50%;" />

③自定义对象封装（最常用）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712141142114.png" alt="image-20250712141142114" style="zoom:50%;" />

> prefix指定读取数据的位置；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250714111104755.png" alt="image-20250714111104755" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713084950982.png" alt="image-20250713084950982" style="zoom:50%;" />

> 自定义的成员变量与配置文件中的变量名一致；

**配置多环境（SpringBoot）：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712142136554.png" alt="image-20250712142136554" style="zoom:50%;" />

> 上半部分指定环境名，下半部分为具体参数；
>
> 开发环境为流行格式，其它环境格式是过时的，都可以使用；
>
> ---是用来区分不同的环境的；

为了便于维护和隐藏信息，可以将每个环境都设置一个配置文件：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821142007608.png" alt="image-20250821142007608" style="zoom: 50%;" />

> 文件名中的横线后跟随的名称就是环境名，因此在这些文件中就不需要设置环境名；

---

### Maven与SpringBoot多环境设置

多环境时，二者都分别配置了默认启动环境，为了使两个设置同步，需要让SpringBoot读取Maven的配置；

1、在pom文件的多环境配置语句中，添加标签

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712144956852.png" alt="image-20250712144956852" style="zoom:50%;" />

2、在SpringBoot中引用Maven属性

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712144905594.png" alt="image-20250712144905594" style="zoom: 50%;" />

> 打包后，实际显示的代码为：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821144954474.png" alt="image-20250821144954474" style="zoom:50%;" />

3、需要添加插件实现对资源文件对默认占位符的解析

否则${}无法完成解析；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250712145147639.png" alt="image-20250712145147639" style="zoom:50%;" />

​	 