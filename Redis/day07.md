### Redis哨兵(Sentinel)

 **哨兵作用：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201104233276.png" alt="image-20251201104233276" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201104245999.png" alt="image-20251201104245999" style="zoom:50%;" />

**服务状态监控：**

![image-20251201104658944](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201104658944.png)

**选举新的master：**

![image-20251201105121078](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201105121078.png)

> `slave-priority`是从节点的一个配置项，用于**标识该从节点在 “主节点故障后” 被哨兵选为新主节点的优先级**；

**实现故障转移：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201105343016.png" alt="image-20251201105343016" style="zoom:50%;" />

---

### 搭建redis哨兵集群

1、启动sentinel实例，创建几个实例就创建几个文件夹

2、在每个目录中都创建一个sentinel.conf文件；配置文件中指定实例端口、主节点端口等信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201112239270.png" alt="image-20251201112239270" style="zoom:67%;" />

> 第三行代码指定哨兵监控的Redis主节点；
>
> 第四行，判断结点主观下线的超时时间；
>
> 第五行，指定故障转移的超时时间；
>
> 哨兵可以通过主节点获取到其所有从节点信息，从而实现对从节点的监控；

3、启动

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201112656365.png" alt="image-20251201112656365" style="zoom: 67%;" />

**故障恢复：**最先发现宕机的哨兵执行故障恢复；

---

### RedisTemplate哨兵模式

**即实现哨兵的通知功能：**

![image-20251201114341066](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201114341066.png)

1、导入redis的starter依赖

2、配置文件中指定sentinel相关信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201114918678.png" alt="image-20251201114918678" style="zoom:50%;" />

3、配置读写分离

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201115354370.png" alt="image-20251201115354370" style="zoom:50%;" />

然后客户端能够自动的实现主从切换、读写分离；

---

### redis分片集群

为了解决两个**问题**：高并发写、海量数据存储；

**分片集群**：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201122015826.png" alt="image-20251201122015826" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201122052259.png" alt="image-20251201122052259" style="zoom:50%;" />

**建立集群结构：**

1、为9个redis结点建立9个目录

2、分别在9个目录中建立redis.conf文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201123047122.png" alt="image-20251201123047122" style="zoom: 67%;" />

3、集群建立

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201123922723.png" alt="image-20251201123922723" style="zoom: 67%;" />

可以通过命令查看集群状态：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251201124350069.png" alt="image-20251201124350069" style="zoom: 67%;" />

> 7001可以替换为任意在集群中的端口；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202103949768.png" alt="image-20251202103949768" style="zoom:67%;" />
>
> 集群模式下启动服务需要加上-c；

---

### 散列插槽

![image-20251202103741648](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202103741648.png)

> 可以保证主节点宕机后（新的主节点接管哈希槽的归属权），key仍然保存；
>
> 通过控制key的有效部分，控制其保存结点；

---

### 集群伸缩

即动态增加和移除结点；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202105103858.png" alt="image-20251202105103858" style="zoom: 67%;" />

> 设置已存在的结点信息，是为了通知它们新节点的加入；

重新分配插槽：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202110233001.png" alt="image-20251202110233001" style="zoom:67%;" />

---

### 故障转移

**自动故障转移：**为了避免服务突然宕机导致的数据损失；

**手动故障转移：**使用cluster failover命令让集群中的master结点宕机，切换到执行cluster failover命令的salver结点；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202111718947.png" alt="image-20251202111718947" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202111733505.png" alt="image-20251202111733505" style="zoom:50%;" />

> 4、开始故障转移：从节点切换为主结点、主节点停止接收新客户端请求并切换为从节点、其他主节点准备接收后续的 “哈希槽归属变更” 信息；

---

### RedisTemplate访问分片集群

与哨兵模式基本一致；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202112503912.png" alt="image-20251202112503912" style="zoom:50%;" />

配置分片集群地址：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251202112558978.png" alt="image-20251202112558978" style="zoom:50%;" />
