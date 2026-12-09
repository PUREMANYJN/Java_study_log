### 授权规则

**可以对调用方的来源做控制，有白名单和黑名单两种方式：**

![image-20260125150804714](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125150804714.png)

**使用实例：**

![image-20260125151008447](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125151008447.png)

> 默认情况下，该方法的返回结果都是default，无法区分请求来源；

1、想要区分请求来源，必须重写该接口的方法：

![image-20260125151724379](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125151724379.png)

> 网关的请求头为origin，浏览器的请求头没有origin，则可以区分两种请求；
>
> 该操作就是为了让Sentinel区分出来自浏览器和网关消息的不同；

2、在网关中，使用网关过滤器为所有通过网关的请求添加一个头信息，用于区分来自网关与来自浏览器的请求：

![image-20260125152220703](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125152220703.png)

3、将来源于网关的请求授权为白名单：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125152616413.png" alt="image-20260125152616413" style="zoom:50%;" />

> gateway为请求来源的origin的值；

---

### 自定义异常结果

![image-20260125154130941](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125154130941.png)

> 在该接口方法中，可以自定义判断异常类型；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125154354736.png" alt="image-20260125154354736" style="zoom: 50%;" />

![image-20260125154440854](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125154440854.png) 

> 后三行代码用于构造 JSON 响应，输出结构化 JSON 响应，包含 `message`（提示信息）和 `status`（状态码），方便前端解析和展示；
>
> 每个微服务都需要根据需求单独设置这个自定义异常结果；

---

### 规则持久化

Sentinel服务重启后，之前配置的规则会丢失；

![image-20260125155314755](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125155314755.png)

> **pull模式：**![image-20260125155353819](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125155353819.png)
>
> >**Sentinel Dashboard**是**Sentinel** 的可视化控制台；
> >
> >Sentinel客户端，由Sentinel保护的接口；
> >
> >问题：多个客户端共用一套规则，微服务需要轮询访问数据库即时获取变化后的规则，可能存在规则变化的不及时；
>
> **push模式：**
>
> ![image-20260125160621245](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125160621245.png)
>
> > 实时更新，最推荐；

**实现push模式：**

1、微服务中引入依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125161255715.png" alt="image-20260125161255715" style="zoom:67%;" />

2、微服务中配置nacos地址

![image-20260125161500088](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125161500088.png)

3、修改Sentinel源码

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125161647164.png" alt="image-20260125161647164" style="zoom: 67%;" />

4、在Sentinel控制台中配置规则即可；

---

### 分布式事务

**问题：**

所有事务都应该满足ACID原则，

![image-20260125163017487](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125163017487.png)

在分布式事务中，每个事务都是独立的，导致整体业务不满足ACID原则：

![image-20260125163141768](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125163141768.png)

**解决理论基础：**

1、CAP定理：分布式系统无法同时满足一致性、可用性、分区容错性三个指标；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125163737332.png" alt="image-20260125163737332" style="zoom:50%;" />

> ![image-20260125163947383](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125163947383.png)
>
> ![image-20260125163955493](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125163955493.png)
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125164032385.png" alt="image-20260125164032385" style="zoom:50%;" />![image-20260125164136885](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125164136885.png)
>
> 分布式系统通过网络连接，一定会出现分区问题，分区产生后，系统一致性和可用性就无法同时满足；
>
> 出现分区后，保证一致性：必须等 A 和 B 通信恢复、确认数据同步后，才能处理请求；
>
> 出现分区后，保证可用性：不管节点是否互通，非故障节点都要处理请求并返回响应；

2、BASE理论：是对CAP的一种解决思路，三种思想

![image-20260125165124416](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125165124416.png)

解决方案，![image-20260125165757559](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125165757559.png)

> 核心需求，个子系统之间需要感知彼此的事务状态；![image-20260125170044337](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125170044337.png)

---

### Seata框架

一种分布式事务解决方案；

Seata事务管理中有三个重要角色：

![image-20260125171045684](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125171045684.png)

四种不同分布式事务解决方案：

![image-20260125171128648](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125171128648.png)

>✅ **无业务侵入**：业务代码几乎不用改，事务由框架透明处理，你只需要关注核心业务逻辑，像写本地事务一样简单。
>
>❌ **有业务侵入**：必须在业务代码里嵌入事务框架的特定逻辑（比如预留资源、补偿回滚、多阶段提交等），业务代码被 “污染”，和事务逻辑绑死了。

**部署TC服务：**

1、下载seata-server包

2、修改配置文件registry.conf

将TC注册到注册中心中：

![image-20260125171935591](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125171935591.png)

将TC的配置信息也交给注册中心管理：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125172145401.png" alt="image-20260125172145401" style="zoom:67%;" />

3、在注册中心中添加TC配置

![image-20260125172628480](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125172628480.png)

4、创建数据库表，用于记录全局事务与分支事务的信息

![image-20260125172722615](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125172722615.png)

5、启动TC服务

![image-20260125172811726](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125172811726.png)

![image-20260125172943516](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125172943516.png)

**微服务集成Seata：**

完成后，Seata将代理事务，形成TM、RM；

1、引入依赖

![image-20260125173336926](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125173336926.png)

2、配置文件中，让微服务找到注册中心中的seata-tc-server

![image-20260125174028469](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125174028469.png)

> 这里的集群指的是**多个 Seata TC 服务器实例**组成的高可用集群；

---

### Seata四种模式实践

**XA模式原理：**

XA规范，

![image-20260125174822609](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125174822609.png)

![image-20260125174842739](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125174842739.png)

seata的XA模式在XA规范基础上做了一些调整：

![image-20260125175313224](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125175313224.png)

> RM执行sql但不提交，先向TC报告执行状态，TC检测到分支事务都执行成功，通知RM提交事务，如果检测到失败，通知RM回滚事务；

![image-20260125175839467](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125175839467.png)

**实现XA模式：**

1、修改配置文件，开启XA模式（为每个涉及到的微服务中都要做配置）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125180100787.png" alt="image-20260125180100787" style="zoom:50%;" />

2、给发起全局事务的入口方法添加@GlobalTransactional注解

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260125180309015.png" alt="image-20260125180309015" style="zoom:50%;" />

3、重启服务

