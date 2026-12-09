### 微服务

**微服务技术栈：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120123019704.png" alt="image-20260120123019704" style="zoom: 50%;" />

> 服务集群中一个节点就是一个业务处理类；
>
> 消息队列用于处理异步消息（节点A无需直接调用其他节点，只需向其他节点发送消息即可），从而提升服务集群运行效率；

微服务集群自动化部署（持续集成）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120123257670.png" alt="image-20260120123257670" style="zoom:50%;" />

> Jenkins对微服务项目进行自动化编译，基于docker等进行打包形成镜像；

---

### 认识微服务

微服务是一种经过良好架构设计的**分布式架构**方案；

架构特征：

![image-20260120125547010](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120125547010.png)

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120125712135.png" alt="image-20260120125712135" style="zoom:50%;" />

常见微服务技术实现方案：

![image-20260120150730842](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120150730842.png)

---

### 服务拆分

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120151940228.png" alt="image-20260120151940228" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120152009604.png" alt="image-20260120152009604" style="zoom:50%;" />

**在一个服务中调用另一个服务：**

方法，从一个服务向另一个服务发送http请求：

![image-20260120152511445](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120152511445.png)

1、创建RestTemplate并注入容器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120152753659.png" alt="image-20260120152753659" style="zoom:50%;" />

2、使用RestTemplate向另一个服务发起http请求

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120153005468.png" alt="image-20260120153005468" style="zoom: 67%;" />

> User.class指定远程调用的返回类型；

**提供者与消费者：**![image-20260120153327892](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120153327892.png)

---

### Eureka注册中心

**服务调用出现问题：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120153731355.png" alt="image-20260120153731355" style="zoom:50%;" />

**Eureka作用：**

![image-20260120154111403](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120154111403.png)

> 有多个服务提供者时，使用负载均衡算法，从服务提供者列表中挑选一个；
>
> 服务提供者会每30秒向RurekaServer发送心跳请求，报告健康状态；

**搭建EurekaServer：**

1、新建一个子工程

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120155006210.png" alt="image-20260120155006210" style="zoom:50%;" />

2、添加依赖

![image-20260120154810961](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120154810961.png)

> 无需指定版本信息，父工程中已经指定；

3、启动类中，打开Eureka服务注册中心开关

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120155340447.png" alt="image-20260120155340447" style="zoom: 67%;" />

4、配置文件中添加相应信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260120155801954.png" alt="image-20260120155801954" style="zoom:67%;" />

> Eureka自身也是一个微服务，因此启动Eureka时，Eureka将自己注册到Eureka服务注册中心中；

**eureka客户端服务注册：**

1、添加依赖

![image-20260121100325563](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121100325563.png)

2、修改配置文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121100617968.png" alt="image-20260121100617968" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121100635943.png" alt="image-20260121100635943" style="zoom:67%;" />

**从一个客户端拉取另一个客户端：**

1、在服务消费者中访问服务提供者的http地址

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121101751189.png" alt="image-20260121101751189" style="zoom: 67%;" />

> userservice为服务提供者的名称；

2、在RestTemplate的bean上，添加负载均衡注解

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121101849111.png" alt="image-20260121101849111" style="zoom:67%;" />

---

### Ribbon负载均衡

![image-20260121102649837](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121102649837.png)

![image-20260121103842415](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121103842415.png)

> IRule指定负载均衡策略；

**负载均衡策略：**

![image-20260121105324310](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121105324310.png)

> 每个子接口都是一种规则；

![image-20260121105448731](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121105448731.png)

**修改负载均衡规则：**

1、代码方式，在客户端（服务消费者）的启动类中添加

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121110047513.png" alt="image-20260121110047513" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121105805296.png" alt="image-20260121105805296" style="zoom:50%;" />

> 设置后，无论调用哪一个微服务，都会使用该负载均衡策略；

2、 配置文件方式

![image-20260121110832782](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121110832782.png)

> 能够为不同的微服务精准指定不同的负载均衡规则；

**饥饿加载：**

Ribbon默认采用懒加载，第一次访问时才会创建LoadBalanceClient，请求时间会很长；

开启饥饿加载，在项目启动时创建LoadBalanceClient

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121111807790.png" alt="image-20260121111807790" style="zoom:50%;" />

>LoadBalanceClient是Ribbon 的核心接口，负责服务实例选择（负载均衡）、发起 HTTP 请求、处理服务地址解析等核心工作，是 Ribbon 实现服务调用的 “核心载体”。

