### 多级缓存

**传统缓存问题：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202113327607.png" alt="image-20251202113327607" style="zoom:50%;" />

**多级缓存方案：**充分利用请求处理的每个环节，分别添加缓存，减轻Tomcat压力，提升服务性能；

![image-20251202113943605](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202113943605.png)

> 进程缓存（应用服务器进程内的缓存）：JVM进程缓存；
>
> NGINX本地缓存（用户端与后端服务集群之间的接入层位置）：Lua语法；
>

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202121805877.png" alt="image-20251202121805877" style="zoom:67%;" />

反向代理服务器获取到客户端请求后，需要将请求代理到NGINX业务集群中去（需要在反向代理服务器中完成反向代理配置，配置在nginx.conf文件中<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202122121724.png" alt="image-20251202122121724" style="zoom:50%;" />)，然后执行后续操作；

---

### JVM进程缓存

**缓存分类：**<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202122656540.png" alt="image-20251202122656540" style="zoom:50%;" />

**Caffeine：**属于本地**进程缓存**，基础使用：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202123459980.png" alt="image-20251202123459980" style="zoom: 67%;" />

三种缓存驱逐策略：

![image-20251202123721260](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202123721260.png)

> 缓存元素过期后，不会被立即去除，是在一次读或写操作后、或线程空闲时对失效数据进行去除；

**应用于业务中：**

1、在配置类中初始化cache，声明bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203205715691.png" alt="image-20251203205715691" style="zoom:50%;" />

> 两个bean对应两种缓存数据类型，两个泛型对应key和value的类型；

2、注入bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203205850379.png" alt="image-20251203205850379" style="zoom: 67%;" />

3、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203210022294.png" alt="image-20251203210022294" style="zoom: 67%;" />

---

### Lua

轻量小巧的脚本语言；

![image-20251203211457660](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203211457660.png)

**声明变量：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203211957834.png" alt="image-20251203211957834" style="zoom: 67%;" />

> local是作用域，设置局部变量；

> 数组下标从1开始；
>
> 数组实际上也是map，key值就是索引值；

**遍历：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203212702059.png" alt="image-20251203212702059" style="zoom:67%;" />

> ipairs/pairs是专门为table设计的遍历函数，
>
> ipairs能按 “从 1 开始的顺序” 精准遍历数组元素，如果某个key的value为空或key值不是整数，则其后的所有键值对都不会被遍历到；
>
> pairs 是遍历所有键值对的通用函数，会包含非数组的 key，不适合纯数组的有序遍历；

 **函数：**

定义函数

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203213541173.png" alt="image-20251203213541173" style="zoom: 67%;" />

**条件判断：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251203220433518.png" alt="image-20251203220433518" style="zoom: 50%;" />

----

### OpenResty

在linux中安装OpenResty；

OpenResty核心是整合了Nginx核心、LuaJIT（Lua 的即时编译器）和大量 Lua 扩展模块，让开发者能直接在 Nginx 层面用Lua脚本编写高性能的业务逻辑；

**使用其处理从客户端发来的请求：**

1、修改nginx.conf文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251205114705835.png" alt="image-20251205114705835" style="zoom: 67%;" />

> location类似于java中的contorller；
>
> 这两段配置是让 Nginx（通过 OpenResty）支持 Lua 脚本，并把`/api/item`请求交给`item.lua`来处理，同时保证能找到 OpenResty 的 Lua 模块。

2、编写lua文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251205120401722.png" alt="image-20251205120401722" style="zoom:50%;" />

> lua文件类似于java中的server；
>
> ngx是一个工具集入口，所有用于和 Nginx 交互的 Lua API（函数、变量、模块）都被封装在这个ngx下面；

3、OpenResty获取请求参数：

![image-20251205121302320](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251205121302320.png)

**查询tomcat（因为redis中还没有数据）：**

即向tomcat发送请求，

1、使用nginx内部api发送http请求：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251205123317633.png" alt="image-20251205123317633" style="zoom:50%;" />

> 这里的path不是端口或ip，而是一个路径，被nginx内部server监听并处理；

2、为了将请求发送到tomcat，需要编写一个server对path进行反向代理：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251205123643977.png" alt="image-20251205123643977" style="zoom:67%;" />

> 在配置文件中设置；

为了方便使用，将http请求封装为一个函数：

![image-20251205124443894](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251205124443894.png)

> _M是将该函数作为工具导出；
>
> 可以通过导包的方式使用；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206132321244.png" alt="image-20251206132321244" style="zoom: 50%;" />

**CJSON模块，用于将JSON序列化和反序列化：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206132542842.png" alt="image-20251206132542842" style="zoom:50%;" />

**nginx向tomcat发送请求获取信息，返回给客户端：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206133522671.png" alt="image-20251206133522671" style="zoom: 67%;" />‘

---

### Tomcat集群负载均衡（nginx负载均衡同理）

nginx向Tomcat集群轮询发送请求，但进程缓存在不同主机上不可共享，导致多个同一请求无法使用缓存查询，为了实现有效使用缓存（负载均衡），需要使用算法对请求路径进行运算，使得同一请求使用同一主机；

![image-20251206134533919](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206134533919.png)

> hash $request_uri，按请求的URI（比如/item/1001）计算哈希，让相同 URI 的请求，始终分配到同一台 Tomcat；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206134335247.png" alt="image-20251206134335247" style="zoom: 67%;" />

---

### 添加redis缓存

**冷启动和缓存预热：**

![image-20251206140314756](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206140314756.png)

> 使用docker安装redis（用于多级缓存）；

Redis缓存初始化代码：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206144251932.png" alt="image-20251206144251932" style="zoom: 50%;" />

> ObjectMapper是Jackson库中的工具类，用于将Java对象转换为JSON字符串；
>
> afterPropertiesSet方法是对InitialzingBean接口中方法的重写，会在**Bean 的所有属性被 Spring 注入完成后自动执行**（用来做初始化操作）；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207112820735.png" alt="image-20251207112820735" style="zoom: 50%;" />

**OpenResty中操作Redis模块：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206145132798.png" alt="image-20251206145132798" style="zoom:67%;" />

> ok，err都是方法返回值，ok标识连接是否成功，err为错误信息；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206145524715.png" alt="image-20251206145524715" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206150010644.png" alt="image-20251206150010644" style="zoom: 67%;" />

---

### nginx本地缓存

OpenResty为Nginx提供了shard dict功能，可以在nginx多个worker间共享数据，实现缓存功能；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206151944399.png" alt="image-20251206151944399" style="zoom: 50%;" />

使用实例：

![image-20251206153252356](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206153252356.png)

> 本地缓存->redis->tomcat

---

### 缓存同步

**缓存同步策略：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206153806983.png" alt="image-20251206153806983" style="zoom: 50%;" />

> 异步通知通常需要使用消息队列；

**Canal：**

基于mysql主从同步实现，canal将自己伪装成mysql的一个salve结点，监听master的binary.log的变化，然后将变化信息通知给canal客户端；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206155929221.png" alt="image-20251206155929221" style="zoom: 50%;" />

> **binary.log** 是 MySQL 最核心的日志文件之一，其核心作用是**记录所有会引起数据库数据变更的操作**；

1、开启mysql主从同步，在mysql配置文件中，添加配置信息

![image-20251206161713921](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251206161713921.png)

2、创建一个docker网络，将MySql，Canel，MQ放在同一个网络中

3、安装Canal

**在java中使用：**

1、导入依赖，初始配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207104128821.png" alt="image-20251207104128821" style="zoom: 50%;" />

2、编写监听类

![image-20251207104629235](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207104629235.png)

> 发生变化的表记录会被封装为实体Item；

3、在实体类中添加属性与列名的映射关系

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207104945515.png" alt="image-20251207104945515" style="zoom:50%;" />

> `@Transient`作用和`@TableField(exist = false)`作用一致；
