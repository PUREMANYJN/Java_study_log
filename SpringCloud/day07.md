###                                                                               服务异步通讯

----

**MQ常见问题：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223113546691.png" alt="image-20260223113546691" style="zoom:150%;" />

---

### 消息可靠性问题

**消息丢失的可能性：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223114005148.png" alt="image-20260223114005148" style="zoom: 33%;" />

![image-20260223114040318](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223114040318.png)

**1、生产者确认机制：**

消息发送到MQ后，会返回一个结果给发送者，表示消息是否处理成功：

![image-20260223114430521](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223114430521.png)

> 给每个消息都设值有一个全局唯一的Id，以区分不同消息，避免ack冲突；

**SpringAMQP实现生产确认：**

AMQP，消息队列领域的 TCP/IP 协议”—— 定义了消息如何在生产者、队列、消费者之间传输的规范，RabbitMQ 是 AMQP 协议最主流的实现；

1、配置文件中配置队列信息

![image-20260223162132263](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223162132263.png)

![image-20260223162158392](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223162158392.png)

>设置生产者确认类型，指生产者在发出消息后对待反馈的策略；

ConfirmCallback回调函数在发送消息之前添加：

![image-20260223161826256](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223161826256.png)

2、新建配置类

在项目启动时，为RabbitTemplate配置一个ReturnCallback函数：

![image-20260223155952911](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223155952911.png)

>  消息在交换机和队列的传递间消失时，则调用回调函数ReturnCallback；

3、新建消费者类

![image-20260223154459014](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223154459014.png)

**2、消息持久化：**

消息队列服务重启后，消息队列和自定义交换机都会消失；

可以在控制台中，创建队列时设置持久存储属性：

![image-20260223164823528](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223164823528.png)

代码中设置方式，也是在创建时设置：

![image-20260223165105670](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223165105670.png)

> 在配置类中创建；
>
> 这样设置队列可以持久，其中消息无法持久；

利用 `rabbitTemplate` 向名为 `simple.queue` 的队列，发送一条内容为 `hello, spring` 的**持久化消息**：

![image-20260223170509690](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223170509690.png)

**3、消费者确认：**

消费者处理消息后可以向MQ发送ack回执，MQ收到ack回执后才会删除消息，SpringAMQP允许配置三种确认模式：

![image-20260223171911590](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223171911590.png)

在配置文件中设置确认模式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223172832148.png" alt="image-20260223172832148" style="zoom: 33%;" />

**4、消费者失败重试机制：**

![image-20260223173549245](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223173549245.png)

可以利用Spring的retry机制，在消费者出现异常时利用本地重试，而不是无限制的requeue到队列中；

![image-20260223173812512](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223173812512.png)

本地重试次数耗尽后，默认情况下，消息会被丢弃；

**5、消费者重试失败后，消息处理策略：**

![image-20260224095545782](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224095545782.png)

RepublishMessageRecoverer实现原理及代码：

![image-20260224095840149](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224095840149.png)

重新建立一个配置类，在其中建立新的交换机和消息队列并绑定

![image-20260224100553253](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224100553253.png)

>`MessageRecoverer`：Spring AMQP 提供的消息恢复接口，用于消费重试彻底失败后，对消息做最终处理。
>
>`RepublishMessageRecoverer`：Spring AMQP 提供的开箱即用的实现，作用是把消费失败的消息，连同异常堆栈、原始消息元信息，一起重新发送到指定的交换机和队列。
>
>**`errorMessageBinding()`**：将 `error.queue` 绑定到 `error.direct` 交换机；
>
>republishMessageRecoverer(...)定义了消息失败后的**补救策略**，利用 `rabbitTemplate`，向 **`error.direct`** 交换机发送消息，使用 **`"error"`** 作为路由键；

---

### 延迟消息问题

**死信交换机：**

队列中的消息满足下列情况之一时，成为死信，![image-20260224105554819](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224105554819.png)

![image-20260224105612023](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224105612023.png)

![image-20260224110526979](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224110526979.png)

> 消息队列-->死信交换机-->死信队列，可以实现**消息延迟接收**的效果；

**TTL：**

![image-20260224110819062](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224110819062.png)

代码实现：

1、声明一组死信交换机和队列

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224113308938.png" alt="image-20260224113308938" style="zoom:25%;" />

![image-20260224111319719](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224111319719.png)

2、新建配置类，为队列设置超时时间，绑定交换机和队列

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224113220376.png" alt="image-20260224113220376" style="zoom: 25%;" />

![image-20260224113128886](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224113128886.png)

也可以在发送消息时给消息本身设置超时间：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224113704885.png" alt="image-20260224113704885" style="zoom:200%;" />

> 队列和消息都设置超时时间时，优先使用短的时间；

**延迟队列：**

![image-20260224114146797](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224114146797.png)

> 实际上是声明了一个具有延迟功能的交换机；

1、安装DelayExchange插件（在官方交换机的基础上添加延迟功能）

2、在控制台中创建交换机

![image-20260224152728923](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224152728923.png)

3、消费者代码中声明一个延迟类型交换机

①基于注解方式声明（在监听器类中使用）

![image-20260224153226170](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224153226170.png)

②基于bean方式声明

![image-20260224153312339](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224153312339.png)

4、发送消息时，为消息添加一个头

![image-20260224153508295](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224153508295.png)

问题：延迟消息会被误认为是失败消息被重发，

![image-20260224155147110](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224155147110.png)

可以在ReturnCallback函数中添加逻辑判断失败消息是否为延迟消息：

![image-20260224155436574](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224155436574.png)

---

### 消息堆积问题

**消息堆积问题：**

![image-20260224155910688](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224155910688.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224155924560.png" alt="image-20260224155924560" style="zoom:50%;" />

**惰性队列：**

![image-20260224160356364](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224160356364.png)

**设置惰性队列：**

方式一：在rabbitMQ提供的控制台中输入命令行

![image-20260224160536320](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224160536320.png)

> 使用正则表达式匹配队列名称；

方式二：代码中声明队列时添加设置

![image-20260224160945052](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224160945052.png)

---

### MQ集群

RabbitMQ集群有两种模式：

![image-20260224162314668](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224162314668.png)

![image-20260224162400956](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224162400956.png)

**普通集群：**

![image-20260224162805916](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224162805916.png)

> 队列元学习共享：即使消费者连接的节点中没有存储所需队列，但是其中存有队列元信息，可以根据元信息找到所需队列存储的节点；

普通集群搭建步骤：

1、搭建多个主机

2、使所有主机节点都使用相同cookie

3、准备集群配置

![image-20260224164406262](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224164406262.png)

![image-20260224164453138](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224164453138.png)

4、为不同主机准备不同目录，然后拷贝上一步准备的rabbitmq.conf和cookie文件到这些目录中

5、启动集群

创建MQ网络，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224165007709.png" alt="image-20260224165007709" style="zoom:50%;" />

运行命令（几个主机允许几次，修改端口号即可），

![image-20260224165202228](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224165202228.png)

**镜像集群：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224170456631.png" alt="image-20260224170456631" style="zoom:150%;" />

三种镜像集群模式，

![image-20260224171541410](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224171541410.png)

在任意一个节点的控制台中，使用命令行配置不同模式：

![image-20260224172439238](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224172439238.png)

![image-20260224172046471](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224172046471.png)

![image-20260224172101036](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224172101036.png)

![image-20260224172124486](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224172124486.png)

**仲裁队列：**

用于替代镜像队列，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224172931864.png" alt="image-20260224172931864" style="zoom:150%;" />

> 默认count值为5；

可以直接在控制台添加一个队列，选择队列类型为quorum，

![image-20260224173359349](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224173359349.png)

使用代码创建仲裁队列，

①配置文件中设置集群地址

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224173909625.png" alt="image-20260224173909625" style="zoom:200%;" />

②新建配置类中添加队列bean

![image-20260224174132527](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260224174132527.png)

