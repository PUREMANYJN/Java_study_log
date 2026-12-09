### Nacos注册中心

功能比Eureka更加丰富；

1、修改父工程依赖

![image-20260121114614193](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121114614193.png)

2、修改客户端（子工程）依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121114853875.png" alt="image-20260121114853875" style="zoom:50%;" />

3、子工程配置文件中，配置nacos服务地址

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121115043525.png" alt="image-20260121115043525" style="zoom: 50%;" />

---

### Nacos服务分级存储模型

分级：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121120847770.png" alt="image-20260121120847770" style="zoom:50%;" />

Nacos可以将多个不同的服务集合在一起，实现集群效果：

![image-20260121120405475](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121120405475.png)

在子工程中配置，然后运行想要划分为HZ集群的服务实例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121120650029.png" alt="image-20260121120650029" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121121052546.png" alt="image-20260121121052546" style="zoom:50%;" />

**设置优先访问同集群下服务：**

通过修改负载均衡规则实现，

![image-20260121122308085](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121122308085.png)

> 当同一集群中没有服务可以访问，会自动访问其他集群中的服务，但是后台会显示警告信息；

**根据权重负载均衡：**

![image-20260121123133593](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121123133593.png)

Nacos提供权重配置来控制访问频率，权重越大则访问频率越高；

![image-20260121123227354](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121123227354.png)

> 权重设置为0则服务完全不会被访问；

---

### 环境隔离

最外层隔离，namespace：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121123950758.png" alt="image-20260121123950758" style="zoom: 33%;" />

> 将业务相关度较高的服务放到一个Group；
>
> **最外层：Namespace** → 隔离**不同环境 / 租户**（如开发、测试、生产），是**最粗粒度**的隔离手段。
>
> **中间层：Group** → 同一环境内，隔离**不同业务模块 / 团队**（如订单组、用户组），是**细粒度**的隔离手段。
>
> **最内层：Service/Data** → 最终的具体服务 / 配置数据，被包裹在隔离层级中。

**使用：**

1、控制台中创建namespace

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121124545558.png" alt="image-20260121124545558" style="zoom:50%;" />

2、在子工程配置文件中填写配置信息：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121124736015.png" alt="image-20260121124736015" style="zoom:50%;" />

> 不同namespace下的服务不可见；

---

### Nacos与Eureka对比

![image-20260121125700138](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121125700138.png)

>Eureka和Nacos都会使用一个服务列表缓存，用于存储获取到的服务信息；
>
>nacos中，实例分为临时实例和非临时实例，二者的健康监测机制不同，临时实例故障会被直接删除；
>
>nacos中，当注册中心发现有实例出现健康问题，会主动推送相关消息给消费者；

设置非临时实例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121130021814.png" alt="image-20260121130021814" style="zoom:67%;" />

---

### Nacos配置管理

**新建配置：**

1、![image-20260121151408022](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121151408022.png)

2、 ![image-20260121151423772](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121151423772.png)

> 主要存放有热更新需求的配置；

**在项目中读取配置：**

![image-20260121152703536](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121152703536.png)

1、导入依赖

![image-20260121151839940](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121151839940.png)

2、在客户端的resource目录下添加bootstrap.yml文件，优先级高于application.yml，主要存储nacos地址

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121152006419.png" alt="image-20260121152006419" style="zoom:50%;" />

> 该配置文件中的信息用于决定程序启动时去nacos中读取哪个配置文件；

**配置自动刷新：**

nacos中的配置文件变更后，微服务无需重启就可以感知（热更新）；

方式一：在@Value注入的变量（来自配置文件）所在类上添加注解，（必须已经依据导入相关依赖、添加bootstrap.yml文件）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121152944115.png" alt="image-20260121152944115" style="zoom:50%;" />

方式二：编写配置绑定类，使用@ConfigurationProperties注解，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121153635705.png" alt="image-20260121153635705" style="zoom: 67%;" />

> pattern为配置项的前缀；
>
> 在业务类中使用时，PatternProperties.getDateformat，即获取到配置文件中的pattern:dateformat数据；

**多环境配置共享：**

 <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121154522700.png" alt="image-20260121154522700" style="zoom:67%;" />

> 多种配置优先级：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121155114008.png" alt="image-20260121155114008" style="zoom:50%;" />

多个端口属于userservice时，启动都会加载userservice.yaml文件，但是只有dev环境下的端口才会加载userservice-dev.yaml文件；

**Nacos集群搭建：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121155337959.png" alt="image-20260121155337959" style="zoom: 33%;" />

> nacos client是使用了Nacos的**服务注册 / 发现、配置管理**等功能的微服务应用；
>
> Nginx为负载均衡层，客户端只需要感知 Nginx 地址，无需关心后端 Nacos 节点的增减或故障；
>
> Nacos集群层用于处理客户端的服务注册、发现、配置查询 / 修改请求，服务列表、配置信息等会在集群内同步，保证数据一致性，意节点宕机，其他节点仍可对外提供服务，避免单点故障；
>
> 数据存储层，保证 Nacos 数据（配置、服务元数据等）持久化不丢失；

1、搭建数据库

2、下载nacos安装包

3、配置nacos

①![image-20260121155657949](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121155657949.png)

> 在其中配置集群中每一个节点的信息：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121155826810.png" alt="image-20260121155826810" style="zoom:50%;" />

②![image-20260121160011951](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121160011951.png)

>信息包含：数据库类型、数据库数量、数据库url、用户名、密码；

4、启动nacos集群

①分别修改application.properties文件中的nacos服务端口信息

![image-20260121160332664](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121160332664.png)

②分别进入bin目录，打开cmd，输入命令

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121160450898.png" alt="image-20260121160450898" style="zoom:50%;" />

5、nginx反向代理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121160612342.png" alt="image-20260121160612342" style="zoom:50%;" />

输入命令启动nginx：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121160741395.png" alt="image-20260121160741395" style="zoom:50%;" />

在开发环境中修改配置为nginx的监听端口即可使用nacos集群：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260121160911803.png" alt="image-20260121160911803" style="zoom:50%;" />