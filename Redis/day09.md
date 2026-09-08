### Redis键值设计

**键设计原则：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207113657976.png" alt="image-20251207113657976" style="zoom:50%;" />

![image-20251207113709567](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207113709567.png)

**值设计原则：**

BigKey：指key对应的值数据量大或成员数多或成员数据量大；（单个key的值大于10kb、集合类型key元素个数大于1000）

BigKey的危害：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207114625358.png" alt="image-20251207114625358" style="zoom:67%;" />

寻找BigKey：

![image-20251207120121712](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207120121712.png)

> scan命令每次返回当前扫描到的key的游标；

删除BigKey：

法一：使用UNLINK命令，开启额外线程，异步删除BigKey；

法二：先将BigKey集合中的子元素挨个删除，最后再删除BigKey；

**选择合适的数据结构：**

![image-20251207122356229](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207122356229.png)

当hash中的entry数过多时（>500），底层就会将ziplist替换为哈希表，导致内存占用变多，可以将一个hash拆分为多个小hash，从而降低内存占用；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251207124249424.png" alt="image-20251207124249424" style="zoom: 67%;" />

> 有十万条数据的hash：big:hash；
>
> small，将大hash拆分为1000个小hash，每个hash装有100条数据；
>
> str，将大hash拆分为十万条string类型记录；

---

### 批处理优化

最优的N条命令批量执行方法：

![image-20251211103537839](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211103537839.png)

使用**MSET**批量插入string类型数据；

使用**Pipeline功能**对复杂数据类型进行批处理：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211103829231.png" alt="image-20251211103829231" style="zoom:50%;" />

>Pipeline功能可以操作多种类型容器；
>
>原生M命令执行速度快于Pipeline，因为M命令执行时具有原子性，不会被其他命令执行干扰；
>
>批处理时，一次不能携带太多命令；

**集群下的批处理：**

![image-20251211110225866](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211110225866.png)

解决方法：![image-20251211110313498](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211110313498.png)

> hash_tag用于确定key的所在slot，可以手动指定；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211110652819.png" alt="image-20251211110652819" style="zoom: 67%;" />
>
> 并行slot最建议使用；

使用stringRedisTemplate实现（主要通过mult~命令实现）并行slot：![image-20251211112815371](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211112815371.png)

---

### 服务端优化

**持久化配置：**

1、用于做缓存的redis实例尽量不开启持久化功能，单独使用一个redis实例作为持久化

2、建议关闭RDB持久功能，使用AOF持久化

3、利用脚本定期在slave结点做RDB，实现数据备份

4、设置合理rewirte阈值，避免重复bgrewrite

5、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211120237447.png" alt="image-20251211120237447" style="zoom: 50%;" />

> yes或no，取决于对安全性和性能间的权衡；
>
> rewrite（bgrewrite在后台进行重写）指的是AOF文件的压缩机制，**忽略冗余的写操作**，只保留 “数据最终状态对应的写操作”（比如一个 key 被修改了 10 次，重写后只保留最后 1 次修改的命令）；

**部署建议：**

![image-20251211121612437](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211121612437.png)

**慢查询：**

在redis中执行时耗时超过某个阈值的命令，称为慢查询；

阈值通过配置指定：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211122704877.png" alt="image-20251211122704877" style="zoom: 67%;" />

查看慢查询日志列表：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211122943610.png" alt="image-20251211122943610" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251211123216176.png" alt="image-20251211123216176" style="zoom:50%;" />

**命令及安全配置：**

安全问题：可以免密登录redis服务器或绕过密码验证；

原因：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212104225232.png" alt="image-20251212104225232" style="zoom:50%;" />

避免漏洞：![image-20251212104812105](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212104812105.png)

**内存配置：**

![image-20251212105712295](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212105712295.png)

> 最容易出现内存不足的是数据内存和缓冲区内存；

查看redis目前的内存分配状态：

![image-20251212110413360](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212110413360.png)

内存缓冲区类型：

![image-20251212113202865](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212113202865.png)

> AOF刷盘，指的是当 Redis 执行写操作后，不会直接把命令写入磁盘的 AOF 文件，而是先存到这个缓冲区里，等触发刷盘策略（比如定时、满足数据量阈值）时，再将缓冲区内容写入 AOF 文件。

**集群：**

存在问题：

1、集群完整性，任意一个插槽不可用，整个集群都会停止对外服务，可以在配置文件中修改配置保证整个集群依然可用

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212121315577.png" alt="image-20251212121315577" style="zoom: 50%;" />

2、集群带宽问题，![image-20251212121826551](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212121826551.png)

> ② 每个 Redis 实例都要参与集群的互 Ping 通信，同一物理机内的多个实例会共享该机器的网络带宽，集群互 Ping 的流量会叠加，加剧带宽竞争，易导致 Ping 包延迟、丢失，影响集群对节点状态的准确感知。
>
> ③ 是 Redis 集群中判定节点失效的超时阈值，配置合适的超时值，能平衡 “节点失效误判风险” 与 “故障响应速度”，保障集群稳定高效运行。

![image-20251212122817756](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251212122817756.png)

