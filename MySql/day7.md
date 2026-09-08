### 分片规则

**应用指定：**

运行阶段由应用自主决定路由到那个分片，直接根据字符子串计算分片号

![image-20250626111240315](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626111240315.png)

> 开始索引指的是截取的开始点

**固定分片hash算法（限数字）：**

为二进制运算；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626112812644.png" alt="image-20250626112812644" style="zoom: 67%;" />

![image-20250626113003421](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626113003421.png)

> 表示共有三分片节点，前两个分片节点长度都是256，后一个分片节点长度为512；
>
> 将指定字段中的数据转为二进制，与11111111进行位与运算；

**字符串hash解析（限字符串）：**

![image-20250626115122392](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626115122392.png)

> hashSlice用来指定截取字符串，从字符串的0位置截取到2位置；
>
> 将截取的字符串进行hash运算，然后与1023位与运算，得出分区位置；

**按天分片：**

![image-20250626140636340](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626140636340.png)

从开始时间到结束时间，按照十天一分片，达到结束日期的记录重复开始分片插入；

> 需要保证配置dateNode的数量与计算出的分片数量一致；

**自然月分片：**

每一个自然月一个分片；

---

### Mycat原理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626142524451.png" alt="image-20250626142524451" style="zoom:50%;" />

---

### Mycat管理

默认提供两个端口：8066和9066

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626143535214.png" alt="image-20250626143535214" style="zoom: 50%;" />

9066端口指令：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626143616148.png" alt="image-20250626143616148" style="zoom:67%;" />

**Mycat-eye：**

为mycat-server提供监控服务；

---

### 读写分离

主数据库执行写操作，从数据库执行读操作，有效缓解单台数据库压力；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626150158091.png" alt="image-20250626150158091" style="zoom: 50%;" />

**1、一主一从读写分离**

详细配置：![image-20250626150944610](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626150944610.png)

属性balance参数：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626150903648.png" alt="image-20250626150903648" style="zoom: 50%;" />

**2、双主双从**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626152407216.png" alt="image-20250626152407216" style="zoom:50%;" />

通常m1负责写任务，其他三台服务器负责读任务，m1瘫痪时，m2执行写任务；

*主库配置：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626152841239.png" alt="image-20250626152841239" style="zoom:50%;" />

*为两台主库创建账号并授权：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626153033493.png" alt="image-20250626153033493" style="zoom: 50%;" />

*从数据库配置：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626153252196.png" alt="image-20250626153252196" style="zoom:50%;" />

*关联主从库：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626153349099.png" alt="image-20250626153349099" style="zoom: 50%;" />

> 在从库服务器中执行；

*两台主库相互复制值：*

在两个主库中都执行上图关联代码；

**双主双从读写分离：**

*配置：*![image-20250626190039688](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626190039688.png)



![image-20250626190421547](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626190421547.png)

![image-20250626190431592](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250626190431592.png)

> switchType标识当主数据库1崩溃后，是否自动切换到主数据库2；
