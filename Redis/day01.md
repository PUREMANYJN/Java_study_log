### NoSQL

指的是存入库中数据非结构化：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251016121738156.png" alt="image-20251016121738156" style="zoom: 50%;" />

NoSQL与SQL的对比：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251017095315281.png" alt="image-20251017095315281" style="zoom:50%;" />

特点：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251017100335106.png" alt="image-20251017100335106" style="zoom:50%;" />

---

### 启动redis

**后台启动redis前配置工作：**

备份redis.conf文件，修改文件信息：

![image-20251018111051013](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018111051013.png)

启动redis：在redis.conf文件所在目录下，使用redis-server redis.conf命令启动redis；

**设置开机自启：**

（新建并编辑文件）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018115627000.png" alt="image-20251018115627000" style="zoom: 67%;" />

（重载系统服务）

![image-20251018115744144](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018115744144.png)

（启动redis并查看其状态）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018145815077.png" alt="image-20251018145815077" style="zoom:67%;" />

（设置开机自启）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018145956672.png" alt="image-20251018145956672" style="zoom: 67%;" />

![image-20251018150142686](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018150142686.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251019120422978.png" alt="image-20251019120422978" style="zoom:50%;" />

> 路径分别为redis的安装目录以及配置文件所在位置；
>
> 连接redis服务器命令；
>
> 主机号会变动；

---

### 操作redis

**redis命令行客户端：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251018150852623.png" alt="image-20251018150852623" style="zoom: 67%;" />

**图形化界面客户端：**

前置操作，需要在redis.conf文件中设置关闭防火墙；

客户端的连接ip对应虚拟机的ip；

**常见命令：**

*1、键相关*

官方文档或使用命令行获取（help @工具组）

KEYS，用于检索键；

DEL，删除键，返回删除数量；

EXISTS，判断一个键是否存在，返回存在数量；

EXPIRE，为一个键设置有效期；

TTL，查看一个键的有效期（-1代表永久有效）；

*2、String类型数据相关*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251019113102280.png" alt="image-20251019113102280" style="zoom:50%;" />

*3、hash类型数据*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251020095856381.png" alt="image-20251020095856381" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251020095948267.png" alt="image-20251020095948267" style="zoom: 50%;" />

*4、list类型数据*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251020102614351.png" alt="image-20251020102614351" style="zoom: 50%;" />

![image-20251020104300626](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251020104300626.png)

> 有序、可重复；

*5、set类型数据*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251020111703910.png" alt="image-20251020111703910" style="zoom:50%;" />

> 无序、唯一；

*6、SortedSet类型数据*

其中每一个数据都带有一个score值，可以基于score值对元素进行排序；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251020114951888.png" alt="image-20251020114951888" style="zoom:50%;" />

> 默认按照score的升序排列；
>
> 排名从0开始；

**key结构：**

key可以有多个单词形成层级结构：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251019115416753.png" alt="image-20251019115416753" style="zoom:50%;" />