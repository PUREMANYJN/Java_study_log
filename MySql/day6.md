### 分库分表

将数据分散存储，使得单一数据库/表数据量变小来缓解单一数据库的性能问题，从而达到提升数据库性能的目的；

*拆分原则：*

垂直分库：以表为依据，根据业务将不同表拆分到不同库中；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625104548326.png" alt="image-20250625104548326" style="zoom:50%;" />

垂直分表：以字段为依据，根据字段属性将不同字段拆分到不同表中；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625104619469.png" alt="image-20250625104619469" style="zoom: 50%;" />

水平分库：以字段为依据，按照一定策略，将一个库数据拆分到多个库中；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625104653597.png" alt="image-20250625104653597" style="zoom:50%;" />

水平分表：以字段为依据，按照一定策略，将一个表数据拆分到多个库中；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625104719529.png" alt="image-20250625104719529" style="zoom:50%;" />

---

### Mycat

基于JAVA语言编写的MYSQL数据库中间件；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625111340158.png" alt="image-20250625111340158" style="zoom:50%;" />

> 步骤：在不同服务器建立同名数据库，Mycat设置分片配置信息，配置Mycat的用户及用户权限信息；
>
> 操作Mycat与操作Mysql的语句相同；
>
> 插入数据的分布，由分片规则确定；

**一、配置文件：**

**schema.xml：**(该代码为水平分库)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625130205198.png" alt="image-20250625130205198" style="zoom: 50%;" />

该文件配置了逻辑库、逻辑表、节点主机、数据节点；

*1、schema标签*![image-20250625124929331](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625124929331.png)

其中的table标签

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625125407045.png" alt="image-20250625125407045" style="zoom: 50%;" />

*2、dataNode标签*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625125640263.png" alt="image-20250625125640263" style="zoom:67%;" />

*3、dataHost标签*

![image-20250625125812092](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625125812092.png)

**rule.xml：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625131335387.png" alt="image-20250625131335387" style="zoom:50%;" />

该文件定义所有拆分表的规则；

*1、tableRule标签*

指定分片字段和算法；

*2、Function标签*

说明分片算法的java类和参数配置；

**server.xml：**

包含Mycat的系统配置信息

*1、user标签*

![image-20250625131953925](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625131953925.png)

**二、分片**

**垂直分片：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625134227309.png" alt="image-20250625134227309" style="zoom: 50%;" />

> table将逻辑表分配不同的数据节点，dataNode指定数据节点的主机及各个主机中的数据库

当联合查询时，使用到了不同分区中的数据表，则会报错；可以通过设置全局表解决该问题；

~~~sql
<table name="tb_goods_base" dataNode="dn1,dn2,dn3" primaryKey="id" type="global"/> 
/*将表设为全局,通过type和dataNode*/
~~~

**水平拆分：**

可以根据对id值取模，确定记录分布在哪个分区；

**分片规则：**

id范围；

id取模；

一致性hash（相同的哈希因子计算值总是被划分到相同分区表中，不会因分区数增加而改变原来数据的分区位置）；

枚举（可以通过修改partition-hash-int.txt文件自定义枚举对应数据，可以在标签function中添加<property name="defaultNode">3</property>指定默认值）![image-20250625145507706](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250625145507706.png)、

> 前为枚举值，后为分区号（从0开始）；
>
> 在tableRule中指定作为枚举值的字段；

