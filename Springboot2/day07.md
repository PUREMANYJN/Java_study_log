### JetCache

![image-20250902100419256](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902100419256.png)

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902100951457.png" alt="image-20250902100951457" style="zoom: 67%;" />

2、配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902101200121.png" alt="image-20250902101200121" style="zoom: 67%;" />

3、使用

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902101326576.png" alt="image-20250902101326576" style="zoom: 67%;" />

> 启动类上添加注解，开启缓存功能；

![image-20250902101800346](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902101800346.png)

> 使用注解自定义一个 缓存空间，expire指定缓存保留时长；
>
> 注解中的属性area可以指定使用哪个配置信息，默认为default；

![image-20250902101913703](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902101913703.png)

> 将数据存入缓存空间；

**配置本地缓存：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902102922699.png" alt="image-20250902102922699" style="zoom:50%;" />

> keyConvertor用于指定将集合中key值转换为Stirng类型的方法；

![image-20250902103346600](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902103346600.png)

> 使用属性cacheType指定使用本地或远程缓存；

**为方法添加缓存：**

同样在启动类上添加，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902104216453.png" alt="image-20250902104216453" style="zoom:67%;" />

在方法上添加注解，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902104329360.png" alt="image-20250902104329360" style="zoom: 67%;" />

> 方法的返回值会被存入缓存；
>
> key标识每次存入缓存的记录id，与方法的形参的值一致；
>
> 在缓存数据库中存储自定义类型对象时，需要将类进行序列化，并且配置信息中要添加配置：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902110650543.png" alt="image-20250902110650543" style="zoom:50%;" />
>
> 当需要存储或传输一个对象时，使用 Java 内置的标准方法将这个对象转换成一串字节。
>
> 当需要读取或接收一串字节并还原成对象时，同样使用 Java 内置的标准方法将这串字节转换回原来的 Java 对象。
>
> ![image-20251010113023351](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251010113023351.png)

**为了使缓存中的数据能够及时更新，**

①需要在更新方法上添加注解：

![image-20250902105424702](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902105424702.png)

②在删除方法上添加：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902105604600.png" alt="image-20250902105604600" style="zoom:67%;" />

③定时刷新数据库中数据到缓存：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902111316808.png" alt="image-20250902111316808" style="zoom:67%;" />

> 数值代表10秒刷新一次；

---

### J2cache

![image-20250902111609511](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902111609511.png)

1、添加配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902111955913.png" alt="image-20250902111955913" style="zoom:67%;" />

2、配置信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902112109142.png" alt="image-20250902112109142" style="zoom:67%;" />

> 在application.yml中指定配置文件名；

在自定义的配置文件中配置：

![image-20250902113321097](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902113321097.png)

> 可以在相应jar包中找到所有配置信息及配置作用；

----

### 定时任务

**SpringBoot整合Quartz（定时任务框架）**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902125437199.png" alt="image-20250902125437199" style="zoom:50%;" />

1、导入依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902125530960.png" alt="image-20250902125530960" style="zoom:67%;" />

2、创建需要执行的任务

![image-20250902130232423](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902130232423.png)

> 必须继承抽象类QuartzJobBean；

3、编写配置类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902130355877.png" alt="image-20250902130355877" style="zoom:50%;" />

①绑定具体工作

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902130412561.png" alt="image-20250902130412561" style="zoom: 50%;" />

> storeDurably()是为了持久化任务对象，防止其在暂时未使用到的时候被删除；
>
> MyQuartz.class为自定义的任务类；

②创建触发器，绑定工作

![image-20250902131121565](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902131121565.png)

> 分别设置任务执行时间、绑定任务；

**简化：**

1、在启动类上，使用注解开启定时开关

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902135450088.png" alt="image-20250902135450088" style="zoom: 67%;" />

2、在需要定时执行的方法上使用注解指定执行时间

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902135542442.png" alt="image-20250902135542442" style="zoom:67%;" />

---

### JavaMail

1、导入依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902140203146.png" alt="image-20250902140203146" style="zoom:67%;" />

2、配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902140507400.png" alt="image-20250902140507400" style="zoom:67%;" />

> 包括使用的传输协议、邮箱供应商等；

3、使用

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902141229819.png" alt="image-20250902141229819" style="zoom:50%;" />

> 注入对象，设置发邮件的必要参数；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902141337587.png" alt="image-20250902141337587" style="zoom: 50%;" />

> 使用对象提供的方法发送邮件；

**发送复杂邮件：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250902142043203.png" alt="image-20250902142043203" style="zoom: 67%;" />

> 可以在邮件中添加图片、附件等；

---

### 消息

消息发送方：生产者

消息接收方：消费者

消息模式分类：同步消息，收到回复后才继续发送；

​                           异步消息，不用等对方回复，继续发送；

消息队列：业务系统在接收到消息后，会将它们分给多个子业务系统，分配过程中就使用**消息队列**暂存消息；



​                          