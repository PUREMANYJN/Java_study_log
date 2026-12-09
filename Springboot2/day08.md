### 整合ActiveMQ

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903105751083.png" alt="image-20250903105751083" style="zoom: 67%;" />

2、配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903105912211.png" alt="image-20250903105912211" style="zoom:67%;" />

> 指定MQ服务的连接端口；

3、使用

①注入bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903110315496.png" alt="image-20250903110315496" style="zoom:67%;" />

②存入消息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903110342627.png" alt="image-20250903110342627" style="zoom:67%;" />

③取出消息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903110419659.png" alt="image-20250903110419659" style="zoom:67%;" />

> 实参指定取出数据时的转换类型；

> 增加配置，指定消息存放位置（队列名称）：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903110850353.png" alt="image-20250903110850353" style="zoom:67%;" />，也可以在存入或取出消息的方法的第一个位置，添加形参指定存放位置（队列名称）![image-20250903111537983](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903111537983.png)

④使用监听器，自动且立即消费队列中的消息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903111701539.png" alt="image-20250903111701539" style="zoom:67%;" />

> 单独新建一个类文件，文件需要与业务层同一级；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903130103451.png" alt="image-20250903130103451" style="zoom:67%;" />

⑤监听器执行完毕后，可以将返回值存入另一个消息队列中

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903112511266.png" alt="image-20250903112511266" style="zoom:67%;" />

---

### 整合RabbitMQ（直连交换机模式）

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903112953762.png" alt="image-20250903112953762" style="zoom:67%;" />

2、配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903113101665.png" alt="image-20250903113101665" style="zoom:67%;" />

> 配置rabbitMQ的服务端口；

3、使用

①实现业务层接口，并注入对象

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903113652548.png" alt="image-20250903113652548" style="zoom: 67%;" />

②添加配置类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903113833323.png" alt="image-20250903113833323" style="zoom:67%;" />

> 在配置类中建立返回队列的方法，设置队列名称、是否进行持久化、队列是否是连接专用、队列不使用时是否删除；
>
> 配置文件所在层级：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903130433808.png" alt="image-20250903130433808" style="zoom:67%;" />，与监听器在同一级；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903114147777.png" alt="image-20250903114147777" style="zoom:67%;" />

> 建立交换机，指定机名；

![image-20250903124424567](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903124424567.png)

> 建立绑定器，将交换机与队列进行绑定，为绑定器起名；

③使用交换机发送消息

![image-20250903124852897](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903124852897.png)

> 实参中的id为具体的消息内容；
>
> 第一个实参和第二个实参分别为交换机名称和绑定器名称；

④使用监听器消费消息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903125311362.png" alt="image-20250903125311362" style="zoom:67%;" />

> 自定义方法名；

---

### 整合RabbitMQ（topic主题交换机模式）

**在直连模式基础上：**

将配置类中的所有direct替换为topic

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903130700824.png" alt="image-20250903130700824" style="zoom: 50%;" />

配置类中的绑定器名称可以使用模糊命名：

![image-20250903135120499](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903135120499.png)

使用时就可以：![image-20250903135303014](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903135303014.png)

因此，topic主题交换机模式就具备了分发功能，可以更具匹配规则将消息分发给不同的消息队列；

---

### 整合RocketMQ

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903141016346.png" alt="image-20250903141016346" style="zoom:67%;" />

2、配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903141145165.png" alt="image-20250903141145165" style="zoom:67%;" />

3、注入对象

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903141245762.png" alt="image-20250903141245762" style="zoom:67%;" />

4、使用

使用异步发送的方式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903142905940.png" alt="image-20250903142905940" style="zoom: 67%;" />

添加配置信息，生产者分组才能够初始化成功：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903141517917.png" alt="image-20250903141517917" style="zoom: 67%;" />

5、建立监听器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903142027911.png" alt="image-20250903142027911" style="zoom:67%;" />

> 需要实现一个接口；
>
> 方法为重写接口方法；
>
> 监听器注解的两个属性分别为消息来源、所属生产者组；

---

### 整合Kafka

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903143642305.png" alt="image-20250903143642305" style="zoom:67%;" />

2、配置信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903144947795.png" alt="image-20250903144947795" style="zoom: 50%;" />

> 在Spring下；
>
> group-id必须设置，自定义其值；

3、注入对象

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903143939798.png" alt="image-20250903143939798" style="zoom:67%;" />

4、消息发送

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903144055953.png" alt="image-20250903144055953" style="zoom:67%;" />

> topic指的是将消息发送到哪个主题中；

5、设置监听器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903144850534.png" alt="image-20250903144850534" style="zoom: 50%;" />

---

### 监控

监控意义：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903145626537.png" alt="image-20250903145626537" style="zoom: 50%;" />

监控方式：要有一个显示监控信息的监控器，用于获取并显示对于信息，运行的所有程序主动向监控器上报是否被监控、监控的数据有哪些；

**SpringBootAdmin：**

创建**监控程序**，勾选SpringBootAdmin（服务端）：

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903151050341.png" alt="image-20250903151050341" style="zoom:50%;" />

2、配置文件中配置端口；

3、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903151117894.png" alt="image-20250903151117894" style="zoom:67%;" />

启动类上添加注解，标识当前项目为AdminServer；

创建**被监控程序**，勾选SpringBootAdmin（客户端）：

1、修改依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903151754372.png" alt="image-20250903151754372" style="zoom: 67%;" />

2、

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903151848357.png" alt="image-20250903151848357" style="zoom:50%;" />

> 标明当前程序被哪个端口的AdminServer所监控；

3、通过配置文件，设置可以被监控的信息

eg：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903154033931.png" style="zoom: 50%;" />，设置健康指标可以被监控；

> 设置时，不仅需要开放信息，而且需要开启web端授权，才能在系统中看到监控信息；
>
> 简而言之，**监控指标的设置**控制程序的该指标能否被监控，**端点的包含与否**控制监控数据能否被展示在网页上；

**监控原理：**

Actuator通过端点（程序运行的各项指标名称）的配置与访问，获取端点信息；

可以通过**/actuator**访问当前应用所有端点信息，也可以通过 **/actuator/端点名称** 访问端点详细信息；

> 配置文件中的include中设置的就是开放端点名称；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250903160447500.png" alt="image-20250903160447500" style="zoom: 50%;" />