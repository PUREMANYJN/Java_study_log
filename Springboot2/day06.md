### NoSQL---MongoDB

无模式的文档型数据库，最像关系型数据库的非关系型数据库；

用于存储变化较快的数据；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826094049629.png" alt="image-20250826094049629" style="zoom:50%;" />

**SpringBoot整合MongoDB：**

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826095431348.png" alt="image-20250826095431348" style="zoom:50%;" />

2、配置信息

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826095613178.png" alt="image-20250826095613178" style="zoom:50%;" />

3、注入MongoTemplate

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826095732363.png" alt="image-20250826095732363" style="zoom:50%;" />

4、使用MongoTemplate提供的方法对数据库进行操作

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826100421195.png" alt="image-20250826100421195" style="zoom:50%;" />

---

### Elasticsearch

分布式全文搜索引擎；

全文搜索，根据提供信息进行分词，与分词关联的数据按id进行存储，并且每个id都关联完整数据的一部分；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826101354808.png" alt="image-20250826101354808" style="zoom:50%;" />

倒排索引，根据分词寻找id；

上述关系需要提前建立，每一条关系称为一个文档；（eg：Spring ---> 1 --->1x为一个文档；Spring ---> 1 --->1xx为一个文档）；

**使用方法：**

1、使用postman发送请求操作一个Elasticsearch的索引（类似于MYSQL中的数据库）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826102435973.png" alt="image-20250826102435973" style="zoom:50%;" />

> books就是索引名称；

发送请求同时需要携带JSON数据，用于告诉Ik分词器索引中存储的数据格式（会体现在索引的mappings属性上）：

![image-20250826104209324](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250826104209324.png)

> 所有属性对于原始数据的各个属性，eg：id，1；name，小明；type，男；......
>
> all为自定义字段，其数据来源于name和description属性的拷贝结果；
>
> type指定属性的类型；
>
> analyzer指定属性可以被分词，ik_max_word指定使用的分词器；

2、向数据库中添加文档

在请求路径后添加/_doc，发送post请求（携带JSON格式数据）添加文档；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901100957554.png" alt="image-20250901100957554" style="zoom:50%;" />

> 指定文档id需要在请求路径后指定，/1；

3、发送get请求，查询文档：

/_search，查询所有文档；

/_search?q=name:spring，条件查询，查询属性name中存在spring的文档；

4、发送DELETE请求，删除文档；

5、修改文档：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901102805231.png" alt="image-20250901102805231" style="zoom:50%;" />

**SpringBoot整合ES（硬编码）：**

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901103825693.png" alt="image-20250901103825693" style="zoom: 67%;" />

2、创建client对象以及ES客户端

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901104134366.png" alt="image-20250901104134366" style="zoom: 67%;" />

> 创建时需要指定ES客户端地址；

3、使用client对象创建索引，设置参数

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901105835043.png" alt="image-20250901105835043" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901110010041.png" alt="image-20250901110010041" style="zoom:50%;" />

4、向索引中添加文档

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901111644615.png" alt="image-20250901111644615" style="zoom: 67%;" />

> request用于构建请求链接及请求体内容；

5、查询文档

①按id查询

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901113240459.png" alt="image-20250901113240459" style="zoom: 67%;" />

> 第三行，将返回信息整理成字符串； 

②按条件查询

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901113915743.png" alt="image-20250901113915743" style="zoom:67%;" />

> 所有操作都是：先将请求连接及请求体创建处理，使用客户端对象将请求发出，处理返回数据并输出；	

---

### Spring缓存

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901125905354.png" alt="image-20250901125905354" style="zoom:50%;" />

2、启动类上使用注解开启缓存功能

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901130006055.png" alt="image-20250901130006055" style="zoom:67%;" />

3、在需要使用缓存功能的方法上添加注解

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901130456839.png" alt="image-20250901130456839" style="zoom: 67%;" />

> value指定存储空间名称，key用于指定检索id号；
>
> 将当前操作结果存入缓存，前提是当前缓存中没有存放对应数据；

使用@CachePut注解，仅向缓存中存放，不从缓存中取；

4、获取缓存中的数据

定义一个方法，需要使用bean注入的形式（该方法需要写在由Spring管理的类中，其他使用类需要注入再使用该方法），注解才能够生效：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901142148759.png" alt="image-20250901142148759" style="zoom:50%;" />

---

### 数据淘汰策略

LRU，淘汰长时间不使用的数据；

LFU，淘汰使用频率较低的数据；

---

### 更改缓存供应商

1、修改依赖

 2、修改配置文件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901143500968.png" alt="image-20250901143500968" style="zoom:50%;" />

> 设定缓存技术、缓存数据库服务器；

3、启动数据库客户端

> **redis数据配置项**：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901144432299.png" alt="image-20250901144432299" style="zoom:50%;" />，从上至下分别为是否使用前缀、自定义前缀、是否保持null值、数据存活时间；

---

### 缓存供应商：memcached

1、添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901151708270.png" alt="image-20250901151708270" style="zoom:50%;" />

2、建立配置类，将memcached交给Spring管理

在配置类中建立客户端对象：

![image-20250901152150742](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901152150742.png)

3、使用缓存，需要注入客户端对象

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250901152543022.png" alt="image-20250901152543022" style="zoom:67%;" />

> set函数的第二个行参可以指定缓存数据失效时间；
>
> get函数可以将缓存中的数据取出；
