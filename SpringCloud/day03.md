### http客户端Feign

RestTemplate发起调用存在的问题：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122101503771.png" alt="image-20260122101503771" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122101453919.png" alt="image-20260122101453919" style="zoom:50%;" />

**Feign使用：**

1、引入Feign依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122101929761.png" alt="image-20260122101929761" style="zoom:50%;" />

2、开启开关（在启动类上添加注解）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122102009855.png" alt="image-20260122102009855" style="zoom:50%;" />

3、编写 Feign 客户端接口

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122102147593.png" alt="image-20260122102147593" style="zoom: 50%;" />

> 注解中的值为要调用的服务名；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260311113725534.png" alt="image-20260311113725534" style="zoom:50%;" />需要与被调用方中的保持一致；
>
> eg：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260311113952474.png" alt="image-20260311113952474" style="zoom:50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260311113922897.png" alt="image-20260311113922897" style="zoom:50%;" />

4、使用

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122111350896.png" alt="image-20260122111350896" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122102250064.png" alt="image-20260122102250064" style="zoom: 67%;" />

Feign中集成了ribbon实现自动负载均衡；

**自定义Feign配置：**

![image-20260122103056716](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122103056716.png)

方式一：配置文件方式，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122103222132.png" alt="image-20260122103222132" style="zoom: 50%;" />

方式二：java代码方式，

需要先声明一个bean，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122103552589.png" alt="image-20260122103552589" style="zoom:50%;" />

![image-20260122103621010](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122103621010.png)

> FeignClientConfiguration.class为配置文件；

**Feign性能优化：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122104335488.png" alt="image-20260122104335488" style="zoom:50%;" />

> 日志级别尽量设置低一些；
>
> 优化方向：**使用连接池替代默认的 `URLConnection`**，从底层网络连接层面提升并发和复用能力；
>
> **降低日志级别**，减少无意义的日志打印开销，尤其是生产环境；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122104318936.png" alt="image-20260122104318936" style="zoom:50%;" />

> 使用连接池的优势：**同一服务的多个请求可复用同一个 HTTP 连接**，大幅降低网络开销；

添加HttpClient支持：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122104651244.png" alt="image-20260122104651244" style="zoom:50%;" />

**Feign最佳实践：**

方式一：服务提供者和服务消费者的方法形式需要一致，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122105626208.png" alt="image-20260122105626208" style="zoom:50%;" />

因此可以为消费者的FeignClient和提供者的controller定义同一的父接口作为标准：

![image-20260122105736628](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122105736628.png)

 方式二：将FeignClient抽取为独立模块，把接口有关的POJO、默认Feign配置都放到模块中，提供给消费者使用，

![image-20260122111059497](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122111059497.png)

①新建模块中引入依赖

![image-20260122111705299](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122111705299.png)

②将Feign业务、Feign配置信息、相关实体类拷贝到模块中

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122111946760.png" alt="image-20260122111946760" style="zoom:50%;" />

③在需要使用的业务模块中导入FeignClient抽取出的独立模块的依赖，删除其中冗余代码，但是启动类注解需要保留：

![image-20260122112739120](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122112739120.png)

使用时直接注入feign-api中的接口即可：

~~~java
// 直接注入feign-api中的OrderFeignClient
@Autowired
private OrderFeignClient orderFeignClient;

@GetMapping("/{userId}/orders")
public List<Order> getUserOrders(@PathVariable Long userId) {
// 像调用本地方法一样调用，无需编写任何Feign相关代码
return orderFeignClient.getOrdersByUserId(userId);
}
~~~

问题：FeignClient不在SpringBootApplication的扫描包范围时，FeignClient无法使用；

解决：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122113210452.png" alt="image-20260122113210452" style="zoom:50%;" />

---

### 统一网关Gateway

![image-20260122114452266](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122114452266.png)

常使用SpringCloudGateway实现网关，其属于响应式编程的实现，具有更好的性能；

**搭建网关服务：**

1、创建新模块，引入SpringCloudGateway和nacos依赖

![image-20260122114910002](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122114910002.png)

2、配置路由及nacos地址

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122115552224.png" alt="image-20260122115552224" style="zoom: 50%;" />

> id标识一条路由规则的名称；
>
> uri为目标服务地址，指定了当请求匹配成功后，网关需要**转发到的目标地址**；
>
> lb://userservice，lb，表示网关不会直接转发到一个固定的 IP端口，而是通过**服务注册中心**（如 Nacos/Eureka）获取 `userservice` 这个服务的所有实例列表；

3、使用

访问localhost:10010/user/1，即可访问到配置对应的微服务中（将请求路由到了对应微服务中）；

**路由断言工厂Route Predicate Factory：**

路由断言工厂会读取并处理配置文件中的路由断言规则，后续请求进入后，依据断言规则进行判断是否放行请求；

![image-20260122121225047](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122121225047.png)

---

### 统一网关中的过滤器

**①路由过滤器GatewayFilter：**

同样在配置文件中配置；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122122108259.png" alt="image-20260122122108259" style="zoom: 50%;" />

使用实例：

![image-20260122122434815](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122122434815.png)

> 其中Truth为key值，后面为value值；

![image-20260122122744885](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122122744885.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260311151227440.png" alt="image-20260311151227440" style="zoom:50%;" />

**②默认过滤器DefaultFilter：**

可以使用默认过滤器，使得过滤器效果对所有路由都生效：

![image-20260122123334395](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122123334395.png)

**③全局过滤器GlobalFilter：**

路由过滤器通过配置定义，处理逻辑固定，而全局过滤器的逻辑需要自己写代码实现；

定义方式为实现GlobalFilter接口：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122124058770.png" alt="image-20260122124058770" style="zoom: 50%;" />

使用实例：

![image-20260122124951965](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122124951965.png)

> return chain.filter(exchange)为调用下一个过滤器；

设置过滤器执行顺序，方式一，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122125126595.png" alt="image-20260122125126595" style="zoom:50%;" />

> 使用@Order()注解确定过滤器执行顺序，设置值越小优先级越高；

方式二，重写接口Ordered中的getOrder()方法，

![image-20260122125342346](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122125342346.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122125322874.png" alt="image-20260122125322874" style="zoom:50%;" />

**过滤器执行顺序：**

将三种过滤器（这三种过滤器最终都是路由过滤器GatewayFilter）合并到一个过滤器链中，排序后依次执行每个过滤器；

![image-20260122130502672](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122130502672.png)

>但是不同过滤器的顺序可能相同：
>
>![image-20260122130628914](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122130628914.png)

---

### 统一网关跨域问题处理

![image-20260122130935569](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122130935569.png)

> 网关跨域场景：
>
> - 前端页面地址：`http://localhost:8080`（前端项目运行端口）
> - 网关地址：`http://localhost:9000`（Spring Cloud Gateway 端口）
> - 微服务地址：`http://localhost:8081`（用户服务）、`http://localhost:8082`（订单服务）
>
> 前端不再直接请求`8081/8082`的微服务，而是请求`9000`的网关（比如`http://localhost:9000/user/get`），由网关路由到对应微服务。此时：
>
> - 跨域判定：前端`8080` ↔ 网关`9000`，**端口不同** → 跨域；

**网关采用CORS方案处理跨域问题：**

![image-20260122131030993](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122131030993.png)

> 有效期，有效期内浏览器直接放行请求；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260122131245465.png" alt="image-20260122131245465" style="zoom:50%;" />拦截哪些请求路径；
>
> `add-to-simple-url-handler-mapping: true`：保证 OPTIONS 预检请求能被 CORS 逻辑正常处理，不被业务路由拦截；

