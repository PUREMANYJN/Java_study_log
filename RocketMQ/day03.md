### 集群搭建

**集群分类**

![image-20260309111525104](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260309111525104.png)

> 同步，主节点获得消息后立即同步到从节点中；
>
> 异步，主节点获得消息后，先返回成功到生产者，然后在慢慢同步到从节点；
>
> 可以有多个broker和name server；

**broker一主三从结构**

![image-20260309113425561](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260309113425561.png)

> 同一集群中的broker有相同的brokerName；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260309113817688.png" alt="image-20260309113817688" style="zoom: 67%;" />

**双主双从集群**

![image-20260309114606770](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260309114606770.png)

> 一对主从节点需要放在不同的物理主机中，防止物理主机故障后导致主从节点中的数据全部丢失；
>
> 主从都是broker的节点；

---

### 高级特性

**消息的存储**

![image-20260309152804125](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260309152804125.png)

> 在四个环节中，任意一个环节broker宕机都会导致系统性故障；

为了确保broker宕机的影响降低，broker需要将收到的消息存入数据库，

![image-20260309153119978](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260309153119978.png)

> 第五步返回ACK后，才执行第六步；
>
> 如果第五步没有在指定时间内返回ACK，需要重新执行④⑤⑥；

数据库性能会影响到MQ的运行效率，因此可以绕过数据库直接将消息存储到文件系统中：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310102542832.png" alt="image-20260310102542832" style="zoom:50%;" />

**高效的读写方式**

随机写，存储时寻找空闲空间存储，速度慢

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310103132703.png" alt="image-20260310103132703" style="zoom:50%;" />

顺序写，存储时直接存储到一片连续空间，速度快

![image-20260310103339198](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310103339198.png)

> rocketMQ存储前，向文件系统申请一片连续空间，然后执行顺序写；

消息从broker的硬盘中传输到消费者过程：

![image-20260310104528535](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310104528535.png)

> 每传输一次数据都要拷贝一份，为了减少传输时间，可以降低拷贝次数，实际传输过程中，采用“零拷贝”技术，省略用户态，
>
> ![image-20260310104747172](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310104747172.png)

**消息存储结构**

MQ数据存储区域包含，消息数据存储区域、消费逻辑队列、索引：

![image-20260310110022846](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310110022846.png)

> 消费逻辑队列记录每一个队列被消费者读到第几条；
>
> 索引中记录元数据信息，例如某个队列创建时间、消费者创建时间；

**刷盘机制**

同步刷盘：

![image-20260310110612025](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310110612025.png)

> 安全性高，效率低，速度慢；

异步刷盘：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310110943622.png" alt="image-20260310110943622" style="zoom: 33%;" />

> 内存中积累的消息达到一定量后才刷盘；
>
> 安全性低，效率高，速度快；

配置方式，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310111227326.png" alt="image-20260310111227326" style="zoom:50%;" />

**高可用性**

![image-20260310111744800](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310111744800.png)

> nameserver无状态、全服务注册指的是每个节点都独立存储完整的 Broker 集群、Topic 路由信息，不依赖其他节点的数据、多个nameserver实例可以同时掌握broker的信息；
>
> group组指的是多个Master Broker组成的集群组；

**主从数据复制**

![image-20260310113716265](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310113716265.png)

**负载均衡**

1、生产者负载均衡， 

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310114326081.png" alt="image-20260310114326081" style="zoom:50%;" />

> 内部实现不同broker集群中的消息队列对应相同topic，当一个broker消息队列装满后，自动切换到另一个broker，因为它们绑定的topic都是一样的；

2、消费者负载均衡，

平均分配、循环平均分配（防止一个broker宕机后 ，某个消费者压力过大）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310115004934.png" alt="image-20260310115004934" style="zoom:50%;" />

**消息重试**

消息消费后没有正常返回消费成功消息，启动消息重试机制；

分为两种消息重试机制：

1、顺序消息重试

 RocketMQ会自动重发消息（间隔1秒）；

2、无序消息

无序消息包括普通消息、定时消息、延时消息、事务消息；

MQ根据设定的合理的消息重试间隔时长重发消息：

![image-20260310115822161](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310115822161.png)

> 重试16次后，停止重发，该消息会被视为死信消息，放入死信队列；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310120210861.png" alt="image-20260310120210861" style="zoom:50%;" />
>
> > 这里的组指的是消费者组；

**消息重复消费**

重复原因：

broker在向生产者返回ACK时，网络闪断或生产者宕机；

消费者向broker返回ACK时，网络闪断；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310151259675.png" alt="image-20260310151259675" style="zoom:50%;" />

解决方法：消息幂等，对同一条消息，无论消费多少次，结果保持一致；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260310151836509.png" alt="image-20260310151836509" style="zoom:50%;" />
