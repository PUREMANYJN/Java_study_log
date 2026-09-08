### REDIS的JAVA客户端

**客户端选择：**

![image-20251021104749978](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251021104749978.png)

> Spring Data Redis提供的接口同时使用了Jedis和lettuce两个客户端；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251021111807842.png" alt="image-20251021111807842" style="zoom:50%;" />

**Jedis连接池：**

本身线程不安全，频繁销毁和创建连接有性能损耗，因此推荐连接池代替直连：

在util包下：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251021120100648.png" alt="image-20251021120100648" style="zoom:50%;" />

> 静态代码块中配置连接池属性，getJedis方法从连接池中获取Jedis实例供业务代码操作Redis；

使用中：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251021120156998.png" alt="image-20251021120156998" style="zoom:50%;" />

**Spring Data Redis客户端：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251021120619548.png" alt="image-20251021120619548" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251021120753140.png" alt="image-20251021120753140" style="zoom: 50%;" />

*使用：*

1、引入依赖<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251022101905127.png" alt="image-20251022101905127" style="zoom:50%;" />

2、配置redis服务器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251022101920202.png" alt="image-20251022101920202" style="zoom:50%;" />

3、导入RedisTemplate

*序列化方法：*

RedisTemplate可以接受任意Object作为值传入Redis，不过写入前会把Object序列化为字节形式，默认采用JDK进行序列化；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251022102744542.png" alt="image-20251022102744542" style="zoom:50%;" />

> 可读性差、内存占用大；

可以改变序列化方式，自定义RedisTemplata序列化方式（在配置类中实现）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251022111035304.png" alt="image-20251022111035304" style="zoom: 50%;" />

> `GenericJackson2JsonRedisSerializer`（基于 Jackson 的 JSON 序列化器）;
>
> `StringRedisSerializer`—— 最终 Redis 中的 Key 会以**字符串形式存储**；
>
> return到IOC容器中，业务方法直接注入即可使用；

**使用JSON序列化的弊端：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251022115040961.png" alt="image-20251022115040961" style="zoom: 50%;" />

因此对于value值，统一使用String序列化器，为了方便使用，提供一个StringRedisTemplate类，使用该类要手动序列化和反序列化；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251022121047212.png" alt="image-20251022121047212" style="zoom:50%;" />

---

### 开发技巧

当在自定义类中注入bean时，无法使用注解注入，要使用构造器注入法，哪个类使用到了自定义类，则在其中注入：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251024121128758.png" alt="image-20251024121128758" style="zoom:50%;" />

> LoginInterceptor函数无法使用注解注入StringRedisTemplate，需要通过MvcCongfig传入的参数注入StringRedisTemplate；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251024121204474.png" alt="image-20251024121204474" style="zoom:50%;" />

---

### 缓存更新策略

![image-20251027162259510](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251027162259510.png)

**主动更新的策略：**

![image-20251027162627251](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251027162627251.png)

> 常用第一种方法；

操作缓存和数据库时需要考虑的问题：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251027163518898.png" alt="image-20251027163518898" style="zoom:50%;" />

**两种导致缓存与数据库数据不一致的情况：**

**先删除缓存**，发生异常（数据库数据与缓存数据不一致）的可能性高于**先操作数据库**；

①先删缓存，再操作数据库：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251223200552901.png" alt="image-20251223200552901" style="zoom:50%;" />

> 2.查询数据库，获取到的是旧数据，因此写入缓存的也是旧数据，与线程1写入数据库的新数据产生不一致；

②先操作数据库，再删除缓存：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251223200630347.png" alt="image-20251223200630347" style="zoom:50%;" />

---

### 缓存穿透

当缓存和数据库中都不存在目标数据时，这些请求都会打到数据库上；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251223203250071.png" alt="image-20251223203250071" style="zoom:50%;" />

解决方案：

1、缓存空对象，当请求的数据在数据库中也不存在时，不直接返回，而是往缓存中存入一个 “空对象”（如空值、默认占位符）。后续相同请求会直接命中缓存的空对象，避免穿透到数据库。<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251223203146651.png" alt="image-20251223203146651" style="zoom:50%;" />

2、布隆过滤，提前将数据库中所有存在的 key 存入布隆过滤器（一种概率型数据结构）。请求来时先查布隆过滤：若判定 key 不存在，直接返回；若判定存在，再走 “缓存→数据库” 的正常流程。<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251223203201166.png" alt="image-20251223203201166" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251223203227281.png" alt="image-20251223203227281" style="zoom: 50%;" />

---

### 缓存雪崩

同一时段，大量的key都失效了，导致大量请求到达数据库；

解决方案：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251028110525562.png" alt="image-20251028110525562" style="zoom:50%;" />

---

### 缓存击穿

热点key问题，一个被高并发访问且缓存重建业务较复杂的key突然失效，由于重建时间较长，导致重建时大量访问到达数据库；

**解决方案：**

1、互斥锁：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251028111533851.png" alt="image-20251028111533851" style="zoom:50%;" />

2、逻辑过期：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251028111955096.png" alt="image-20251028111955096" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251028112048532.png" alt="image-20251028112048532" style="zoom: 50%;" />

> 前者具有更高的一致性，后者具有更高的可用性； 

**逻辑过期代码实现：**

创建新实体（包含数据及过期时间）-->创建方法将新实体的对象存入redis-->创建核心方法（未命中缓存直接返回、命中判断是否过期、未过期返回数据、过期则开启新线程获取锁、无法获取锁则暂停重试、获取成功调用对象存入方法、回到原线程返回旧数据）；

----

### 缓存工具封装

基于StringRedisTemplate封装工具类，工具主要用于解决缓存穿透穿透、击穿问题：

![image-20251030103435784](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251030103435784.png)

> 方法3，根据 key 查缓存，将查询到的JSON 反序列化为指定类型；若数据库查不到数据（从key中解析出字段查询数据库），会往缓存存 “空对象”；
>
> 方法4，根据 key 查缓存并反序列化；查询时检查缓存对象的 “逻辑过期时间”，触发缓存更新；

该工具类可以为多个业务提供统一化的缓存问题解决方案；

 