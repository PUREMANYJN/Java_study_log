### SpringBoot启动流程

![image-20260119155104037](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119155104037.png)

![image-20260119173439567](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119173439567.png)

> ![image-20260119174432874](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119174432874.png)
>
> 红框中代码对应的是SpringApplication(primarySources)，run(args)为另一套流程；

**红框中代码主要是加载各种配置信息：**

①红框第一句：

![image-20260119161016705](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119161016705.png)

> 扩大资源加载器的作用范围；

②红框第三句：

![image-20260119161230489](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119161230489.png)

> 将传入的配置类去重、转换为集合对象，方便后续使用；

③红框第四句：

![image-20260119162152471](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119162152471.png)

>通过条件判断，确定加载web容器类型；

④红框第五句：

![image-20260119163240125](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119163240125.png)

> 获取系统配置引导信息
>
> ![image-20260119164151889](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119164151889.png)
>
> ```
> getSpringFactoriesInstances(Bootstrapper.class)
> ```
>
> 通过 Spring Factories 机制，加载所有在 `META-INF/spring.factories` 中配置的 `Bootstrapper` 接口实现类实例。

⑤红框第六句：

![image-20260119165031889](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119165031889.png)

>获取ApplicationContextInitializer.class对应的实例
>
>![image-20260119165344559](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119165344559.png)
>
>> 该方法常用，为spring工厂向外造对象的方法；

⑥红框第七句：

![image-20260119165628835](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119165628835.png)

>初始化监听器，对初始化过程以及运行过程进行干预；
>
>**自定义监听器：**
>
>在继承接口时，写好监听器干预的事件泛型，否则监听器会干预所有事件，
>
>![image-20260119170959748](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119170959748.png)

⑦红框最后一句：

![image-20260119172752093](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119172752093.png)

> 初始化启动类（引导类）类名；

**run(args)对应操作，加载各种配置，创建Spring容器对象：**

其中核心代码：

![image-20260119174902513](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119174902513.png)

①创建、启动计时器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119175135845.png" alt="image-20260119175135845" style="zoom:50%;" />

②判断是否开启记录时间日志功能，创建日志对应对象，输出日志信息

![image-20260119175447375](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119175447375.png)

③将之前配置的系统引导信息，封装成上下文对象

![image-20260119175722714](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119175722714.png)

④模拟输入输出信号，避免出现因缺少外设导致的信号传输失败，进而引发错误

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119175903105.png" alt="image-20260119175903105" style="zoom:67%;" />

![image-20260119180535824](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260119180535824.png)

> headless为true；

 ⑤获取之前注册的监听器![image-20260120100852715](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120100852715.png)

⑥监听器执行相应步骤

![image-20260120101406099](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120101406099.png)

⑦获取参数

![image-20260120101618915](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120101618915.png)

⑧初始化环境，将前期读取的数据加载成了一个环境对象![image-20260120101715442](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120101715442.png)

⑨定义一个系统级配置备用

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120102217186.png" alt="image-20260120102217186" style="zoom: 67%;" />

⑩初始化启动图标

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120102325475.png" alt="image-20260120102325475" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120102356250.png" alt="image-20260120102356250" style="zoom:50%;" />

11、 根据pom中的坐标，创建不同类型的容器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120103252181.png" alt="image-20260120103252181" style="zoom:67%;" />

12、设置启动模式

![image-20260120103300442](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120103300442.png)

13、对容器进行设置，参数来源于前期设置

![image-20260120103531795](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120103531795.png) 14、刷新容器环境

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120104103764.png" alt="image-20260120104103764" style="zoom: 67%;" />

15、刷新完毕后处理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120104149538.png" alt="image-20260120104149538" style="zoom:67%;" />

 
