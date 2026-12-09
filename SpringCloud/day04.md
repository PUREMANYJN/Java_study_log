### 微服务保护

**雪崩问题：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123131536877.png" alt="image-20260123131536877" style="zoom:50%;" />

> 依赖于服务D的服务A被服务D的宕机拖垮（tomcat资源被占满）；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123131701416.png" alt="image-20260123131701416" style="zoom: 50%;" />

> 雪崩：某个服务故障导致整个链路中的所有微服务不可用；

**常见解决雪崩问题方式：**

1、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123132009550.png" alt="image-20260123132009550" style="zoom:50%;" />

2、![image-20260123132247545](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123132247545.png)

3、![image-20260123132455631](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123132455631.png)

4、![image-20260123132846142](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123132846142.png)

> QPS为每秒处理请求的数量；

**服务保护技术对比：**

![image-20260123134444284](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123134444284.png)

> 线程池隔离，隔离性好，但是需要额外多分配一些线程池，且线程数量的增长导致cpu需要频繁进行上下文切换，性能消耗较大；
>
> 信号量隔离，不创建独立线程池，统计业务消耗的线程，当消耗量达到阈值时，会阻止对该业务的访问，性能较好，隔离性较差；

---

### 微服务保护框架：Sentinel

**安装Sentinel控制台**

![image-20260123135127056](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123135127056.png)

**微服务整合Sentinel：**

1、引入Sentinel依赖

![image-20260123140042119](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123140042119.png)

2、配置文件中添加Sentinel地址信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123140214511.png" alt="image-20260123140214511" style="zoom:50%;" />

3、访问任意端点（端点：控制层中任意的接口），控制台中才会显示相关信息

![image-20260123143306800](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123143306800.png)

---

### Sentinel限流基本使用方法

**簇点链路，**![image-20260123141500009](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123141500009.png)

> 比如 `@GetMapping("/user/list")` 这类方法）自动识别为一个资源，资源名通常是接口路径（如 `/user/list`）；
>
> 可以将服务层中的接口也作为一个资源，但是需要在接口上使用注解：
>
> ![image-20260123144317634](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123144317634.png)
>
> > `@SentinelResource("goods")`：将 `queryGoods()` 方法定义为 Sentinel 资源，资源名为 `goods`；

在控制台中设置流量控制设置：

![image-20260123141828222](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123141828222.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123141954021.png" alt="image-20260123141954021" style="zoom: 33%;" />

**流控模式：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123142443763.png" alt="image-20260123142443763" style="zoom:67%;" />

> **关联模式：**两个有竞争关系的资源，一个优先级高，一个优先级低，对优先级较低的资源限流；
>
> **链路模式：**
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123143732754.png" alt="image-20260123143732754" style="zoom: 50%;" />
>
> ![image-20260123144240077](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123144240077.png)

**流控效果：**

请求达到流控阈值时应该采取的措施：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123150502285.png" alt="image-20260123150502285"  />

> **warm up**也叫预热模式，服务冷启动后，逐渐提高流控阈值，超出流控阈值直接报错；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123151016301.png" alt="image-20260123151016301" style="zoom:50%;" />
>
> **排队等待**，起到流量整形的作用，让流量峰值变小![image-20260123151529936](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123151529936.png)
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123151955865.png" alt="image-20260123151955865" style="zoom:50%;" />

**热点参数限流：**

分别统计参数值相同的请求，判断是否超过QPS阈值，

![image-20260123152322026](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123152322026.png)

![image-20260123152511842](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123152511842.png)

> 可以为不同的参数值设置不同的QPS阈值；
>
> 热点参数限流对默认的控制层资源无效，只对使用了@SentinelResource注解的资源生效；

---

### 隔离和降级

通过隔离和降级避免级联失败、雪崩；

![image-20260123153557451](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123153557451.png)

隔离：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123153742671.png" alt="image-20260123153742671" style="zoom:50%;" />

熔断降级：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123153759440.png" alt="image-20260123153759440" style="zoom:50%;" />

两种手段都是为了保护服务的调用者，防止服务调用者被以故障的服务拖垮；

**Feign整合Sentinel：**

因为微服务的调用都是通过Feign实现的，因此客户端保护必须整合Feign和Sentinel；

![image-20260123154357716](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123154357716.png)

> 逻辑主要是通知前端，服务调用时发生了什么异常；
>
> **无法对远程调用的异常做处理**：拿不到远程调用抛出的具体异常对象，只能写死固定的兜底返回，无法知道调用失败的原因，既不能针对性做不同的兜底处理，也无法打印异常日志排查问题；

方式二实例：

![image-20260123154631505](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123154631505.png)

>UserClient远程调用失败时，就会执行降级逻辑；
>
>泛型 `UserClient` 是需要被降级处理的 Feign 客户端接口；
>
>**`create` 是 `FallbackFactory` 的唯一方法，参数 `throwable` 是**服务调用失败的具体异常**（比如连接超时、服务下线、限流触发等）**；
>
>Feign 客户端接口：
>
>~~~java
>public interface UserClient {
>
>    // 声明远程调用的接口：对应userservice的GET /user/{id}接口
>    @GetMapping("/user/{id}")  // Spring MVC注解，映射远程接口的请求方式和路径
>    User findById(@PathVariable("id") Long id);  // 参数和返回值自动映射
>}
>~~~

![image-20260123154642155](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123154642155.png)

>  **`fallbackFactory = UserClientFallbackFactory.class`**指定了**降级工厂类**；

**线程隔离：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123160831933.png" alt="image-20260123160831933" style="zoom: 50%;" />

> 主动超时：请求耗时过久时，线程主动中止执行；
>
> 异步调用：不同调用采用不同线程池；
>
> 扇出：一个服务依赖多个其他服务；

信号量隔离，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123160956699.png" alt="image-20260123160956699" style="zoom:50%;" />

**熔断降级：**

![image-20260123161111289](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123161111289.png)

熔断后恢复服务，使用内部三种状态机实现：

![image-20260123161436302](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123161436302.png)

> Closed放行并统计异常比例；
>
> Open拦截请求；

三种熔断策略：

即从Closed状态切换为Open状态的策略，

①慢调用

![image-20260123161939295](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123161939295.png)

> ![image-20260123162132567](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123162132567.png)

②异常比例

![image-20260123162724384](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123162724384.png)

> ![image-20260123162732102](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260123162732102.png)

③异常数

于异常比例类似；

