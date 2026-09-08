### Reids通信协议---RESP协议

**通信分为两步：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251221165852278.png" alt="image-20251221165852278" style="zoom:50%;" />

因此客户端**发送命令的格式、服务端响应结果的格式**必须有一个规范，这种规范就是通信协议；

协议中，通过**首字节字符**来区分**不同数据类型**：

![image-20251221171021034](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251221171021034.png)

> 多行字符串不能使用“\r\n”作为结束，所以在开头添加字符串长度说明：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251221171151502.png" alt="image-20251221171151502" style="zoom: 33%;" />
>
> 长度-1表示字符串不存在，长度0表示字符串为空；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251221171501083.png" alt="image-20251221171501083" style="zoom: 50%;" />

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251221171520028.png" alt="image-20251221171520028" style="zoom: 50%;" />

----

### Redis内存策略--过期策略

**设置过期时间，实现的底层原理：**

1、如何知道一个key是否过期？

使用两个dict，一个用于记录key-value，另一个用于记录key-TTL；

Redis存储到数据库中的**DB结构**：

![image-20251222102450535](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222102450535.png)

2、是不是TTL到期就立即删除？

**惰性删除**，不是在TTL到期后就立即删除，而是**访问一个key**的时候，检查key存活时间，如果已经过期执行删除；

> 长期不被访问的过期key无法被删除；

**周期删除**，使用一个定时任务，周期性抽样部分过期key，执行删除，**执行周期分为两种**：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222104900079.png" alt="image-20251222104900079" style="zoom: 67%;" />

①SLOW模式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222110248154.png" alt="image-20251222110248154" style="zoom: 67%;" />

执行规则：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222113714865.png" alt="image-20251222113714865" style="zoom: 67%;" />

> bucket就是hash表数组的每个角标；
>
> 过期key比例，过期key数量在总key数量中的比值；

②FAST模式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222110617156.png" alt="image-20251222110617156" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222114547825.png" alt="image-20251222114547825" style="zoom:67%;" />

总体执行顺序：redis服务启动->先调用initServer（完成各种注册，例如创建serverSocket、事件处理器）->执行aeMain函数

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222111147732.png" alt="image-20251222111147732" style="zoom: 67%;" />

> aeApiPoll函数，等待事件就绪，等同于epoll_wait；
>
> FAST模式执行速度快，执行频率高 ，清理数量小；SLOW模式执行速度慢，执行频率低，清理数量多；
>
> 两种模式搭配，既不会对主线程造成阻塞，有可以达到较好的清理效果；

---

### Redis内存策略--淘汰策略

**内存淘汰：**就是当redis内存使用达到设置的阈值时，redis主动挑选部分key删除以释放更多内存的流程；

Redis在执行任何命令之前做内存检查：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222120210253.png" alt="image-20251222120210253" style="zoom: 50%;" />

> server.maxmemory配置的内存上限；

**不同的淘汰策略：**

![image-20251222120859979](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222120859979.png)

![image-20251222120924777](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222120924777.png)

> 最少最近使用：最近使用的时间最短的key（好久没使用过的）；
>
> 配置文件中配置命令：maxmemory -policy ... ...；

**Redis如何统计key的最近访问时间：**

RedisObject结构，![image-20251222121830507](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222121830507.png)

> 第三个变量记录的内容，取决于配置的淘汰策略；
>
> 逻辑访问次数（相当于频率）计算方法：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222122407698.png" alt="image-20251222122407698" style="zoom: 50%;" />

内存淘汰函数performEvictions内部逻辑：

![image-20251222155757408](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251222155757408.png)

>`db->dict`：主字典，`db->expires`：过期字典；

按升序存入eviction_pool（池子）中是为了将更应该优先删除的key删除掉（eg：TTL剩余小的key），因此LRU和LFU策略下的排序值是需要通过运算获取的；

在向eviction_pool中存放数据时，需要比较eviction_pool中的其他key，将TTL剩余较多的key从eviction_pool中去除；
