### 单点redis

问题：数据丢失、并发能力问题、存储能力问题、故障恢复问题；

解决方法：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129101957702.png" alt="image-20251129101957702" style="zoom: 50%;" />

---

### redis持久化

**1、RDB**<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129102620011.png" alt="image-20251129102620011" style="zoom:50%;" />

> redis停机时会执行一次RDB；

在redis.conf文件中配置RDB：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129103225130.png" alt="image-20251129103225130" style="zoom:50%;" />

bgsave方法：开始时会fork主进程得到子进程（此过程会阻塞），子进程共享主进程内存数据；

为了防止子进程读的同时，主进程写，产生脏数据，fork采用：

![image-20251129104653278](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129104653278.png)

> 页表（虚拟内存与物理内存的映射关系表）存在于虚拟内存中，所有进程都只能通过页表实现对物理内存的操作；

RDB缺点：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129105203580.png" alt="image-20251129105203580" style="zoom:50%;" />

**2、AOF**

![image-20251129105502024](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129105502024.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129105520693.png" alt="image-20251129105520693" style="zoom: 67%;" />

![image-20251129105920970](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129105920970.png)

> 刷盘指的是从缓冲区将数据刷新到AOF文件中；

由于AOF记录的是命令，文件大小会大于RDB文件，可以通过bgrewriteaof命令，让AOF文件执行重写：

![image-20251129110719178](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129110719178.png)

> 在命令行中执行bgrewriteaof命令；

也可以在redis.conf文件中设置触发自动重写AOF文件的阈值：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129111356074.png" alt="image-20251129111356074" style="zoom: 67%;" />

**3、AOF和RDB对比**

![image-20251129111952481](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129111952481.png)

---

### redis主从

**主从架构：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129112701576.png" alt="image-20251129112701576" style="zoom: 50%;" />

**搭建主从结点~~~**

**数据同步原理：**

主从第一次同步称为**全量同步**，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129120624556.png" alt="image-20251129120624556" style="zoom: 67%;" />

主节点判断从结点是否是第一次同步的方法：主从节点的offset和replid都一致时，说明不是第一次同步；

![image-20251129120057353](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129120057353.png)

主从不是第一次同步，使用**增量同步**，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129122048014.png" alt="image-20251129122048014" style="zoom:50%;" />

**第二阶段**两种情况：

1、repl_baklog存储空间足够大，正常执行增量同步；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129122259692.png" alt="image-20251129122259692" style="zoom:50%;" />

2、从结点断开时间过长，导致repl_baklog存储空间不够大，执行全量同步；（因为未同步的数据已经被新的数据替代，只能到主结点的内存中获取）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129122318629.png" alt="image-20251129122318629" style="zoom:50%;" />

**数据同步优化：**（尽量避免全量同步、提升全量同步性能）

![image-20251129123206696](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251129123206696.png)

> 无磁盘复制：当写RDB文件时，不写到磁盘io流中，而是写到网络当中，直接发给从节点；