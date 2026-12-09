### 日志

可以使用lombok提供的注解**@Slf4j**替代生成日志对象的代码；

**日志格式：**

![image-20250822100526278](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822100526278.png)

设置日志格式（在配置文件中设置）：

~~~java
pattern:
  console:“%d %clr(%5p) --- [%16t] %n”
~~~

> %d时间，%m日志内容，%clr()为输出添加颜色，%p日志级别，%t线程，%n换行，%c类名；
>
> %-40.40c，指的是左对齐占40位，输出内容截断显示40位；

设置日志文件存放位置：

~~~java
file:
 name: server.log
~~~

设置文件名称及单文件最大容量：

~~~java
file:
 name: server.log
 logback:
	rollingpolicy:
		max-file-size: 4kb
			file-name-pattern: server.%d{yyy-mm-dd}.%i.log
~~~

> 其中的i为循环遍量；

---

### 热部署

修改代码后，无需重新启动项目也可以看见实际运行变化；

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822104025957.png" alt="image-20250822104025957" style="zoom: 50%;" />

2、使用构建项目按钮启动热部署，ctrl+F9

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822104228275.png" alt="image-20250822104228275" style="zoom: 50%;" />

> 可以设置自动构建项目；

**原理：**

![image-20250822104628686](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822104628686.png)

重载项目时，包含了重启和重载两个步骤，而热部署仅进行重启；

**默认不触发热部署的目录：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822110454914.png" alt="image-20250822110454914" style="zoom: 50%;" />

自定义不参与热部署目录：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822111003996.png" alt="image-20250822111003996" style="zoom:50%;" />

> 在spring下进行配置；

可以设置关闭热部署：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822111435012.png" alt="image-20250822111435012" style="zoom:50%;" />

> 为了防止设置被覆盖，可以使用更高优先级的设置方式，eg，系统变量<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822111602246.png" alt="image-20250822111602246" style="zoom:50%;" />

---

### @ConfigurationProperties

用于将配置文件中的数据封装到一个类中：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822112729454.png" alt="image-20250822112729454" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822112745778.png" alt="image-20250822112745778" style="zoom:50%;" />

配置文件中的变量与类中变量匹配时，变量名只要字母对应即可，不需要格式一致（**宽松绑定**）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822125033459.png" alt="image-20250822125033459" style="zoom: 50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822125650211.png" alt="image-20250822125650211" style="zoom:50%;" />

> 还可以为第三方bean绑定属性：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822113410416.png" alt="image-20250822113410416" style="zoom: 50%;" />

@EnableConfigurationProperties，与上面的注解配合使用，告诉bean容器，有哪些类需要加载配置信息，同时这些类也被自动转化为bean（所以对应类中就不需要使用@Component）：

~~~java
@EnableConfigurationProperties(ServletConfig.class)
~~~

---

### 常用计量单位

可以根据需要选用接收数据（数据来源于配置文件）的时间单位：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822130204660.png" alt="image-20250822130204660" style="zoom: 67%;" />

​                 存储空间单位：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822130509049.png" alt="image-20250822130509049" style="zoom: 67%;" />

---

### 数据校验（数据来源于配置文件）

1、导入JSR303规范

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822130932948.png" alt="image-20250822130932948" style="zoom:50%;" />

2、开启对当前bean的属性注入校验

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822131101477.png" alt="image-20250822131101477" style="zoom:50%;" />

3、为变量设置具体规则

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822134921491.png" alt="image-20250822134921491" style="zoom: 67%;" />

4、使用技术框架提供的校验器做实现类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822135220925.png" alt="image-20250822135220925" style="zoom:50%;" />

---

### 测试

**为当前的测试环境添加临时属性，影响范围小：**

方式一：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822140906203.png" alt="image-20250822140906203" style="zoom:50%;" />

方式二：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822141353755.png" alt="image-20250822141353755" style="zoom: 67%;" />属于命令行参数

如果配置文件中有相同配置，则临时配置的属性生效；

**为测试环境添加外部bean：**

1、需要在test目录下的相应目录下创建出交给Spring管理的类：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822142230375.png" alt="image-20250822142230375" style="zoom:50%;" />

2、使用bean时，需要导入类：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822142435299.png" alt="image-20250822142435299" style="zoom: 67%;" />

**在test中测试表现层接口：**

1、启动web服务器

![image-20250822144944277](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822144944277.png)

指定服务器的端口：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822143642981.png" alt="image-20250822143642981" style="zoom:33%;" />

2、使用注解开启MVC虚拟调用

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822144155835.png" alt="image-20250822144155835" style="zoom: 67%;" />

3、创虚拟请求并发送

![image-20250822144618630](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822144618630.png)

>@Autowired MockMvc mvc是注入一个虚拟调用的对象（有@AutoConfigureMockMvc），用来调用测试接口；

4、将预期值与真实值进行比较（依然在testWeb的方法中）

①测试状态

![image-20250822145710531](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822145710531.png)

> 关键：先定义一个执行结果匹配器，然后使用执行结果匹配器的对象设定预期值，最后与测试结果进行比较；

②测试响应体内容

![image-20250822150912434](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250822150912434.png)

