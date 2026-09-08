### 事务隔离级别

![image-20250619100235175](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619100235175.png)

> 安全性越高性能越低
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260903164818738.png" alt="image-20260903164818738" style="zoom:50%;" />

![image-20250619100708544](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619100708544.png)

> session为会话级别（针对当前客户端窗口有效），global为全局有效

![image-20250619103053973](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619103053973.png)

---

### 存储引擎

是存储数据、建立索引、更新/查询数据等技术的实现方式，基于表

~~~sql
create table sc
() engine = Memory;/*指定引擎*/
~~~

**InnoDB：**

支持事务、外键、行级锁；

文件xxx.ibd文件为表空间文件，存储表结构、数据和索引（每张表都有）；

逻辑存储结构：

![image-20250619105305816](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619105305816.png)

**三大引擎区别：**

![image-20250619105733063](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619105733063.png)

**引擎选择：**

![image-20250619105920521](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619105920521.png)

> 主要使用InnoDB

---

### 索引

**优缺点：**

![image-20250619112815851](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619112815851.png)

**索引结构：**

![image-20250619113233081](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619113233081.png)

**索引分类：**

![image-20250619114612366](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619114612366.png)

聚集索引生成规则，主键、唯一键、引擎自动生成隐藏聚集索引；

![image-20250619124019385](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619124019385.png)

当通过name查询行时，先通过二级索引查询到主键值，再通过聚集索引查询到行（回表查询）

**数据库性能分析：**

~~~sql
show global status like 'com_______';/*查询数据库增删改查次数*/
---------------------------------------------------------------
show_query_log=1;/*开启慢日志查询开关*/
long_query_time=2;/*查询超过两秒就被记入慢日志文件*/
----------------------------------------------------------------
SET profiling=1;/*(开启profiling)该功能可以看到时间都消耗到哪里去了*/
show profiles;/*查询每条sql的耗时*/
show profiles for query query_id;/*查询指定的sql语句的各阶段耗时情况*/
show profiles cpu for query query_id;/*查询指定的sql语句的cpu使用情况*/
-----------------------------------------------------------------------
~~~

在select语句前加上EXPLAIN或DESC可以查询到语句执行过程详情

![image-20250619132638000](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619132638000.png)

![image-20250619133008100](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619133008100.png)

> 重点关注type、Key、Key_len

**索引使用：**

*1、最左前缀法则*

当一个索引联合多列时，查询要从索引的最左列开始且不能跳过索引中间列，如果有列被跳过，则整个索引失效；

*2、范围查询*

范围查询右边的列索引失效；

*3、索引列运算*

在索引列上使用运算后，索引失效；

*4、模糊查询*

如果在尾部进行模糊查询，索引不失效，在头部模糊查询，索引失效；

~~~sql
select * from student where name='%张'; /*索引失效*/
select * from student where name='张%'; /*索引不失效*/
~~~

*5、or连接的索引*

连接两侧，一侧有索引，一侧无索引，则索引失效；

*6、数据分布*

当MYSQL分析使用索引执行效率更低，则不使用索引；

*7、SQL提示*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619141131954.png" alt="image-20250619141131954" style="zoom: 50%;" />

> use 建议分析器使用、ignore 不使用、force 强制使用

*8、覆盖索引*

查询中使用了索引，则尽量让需要返回的列可以在索引中找到；

执行过程的EXTRA字段返回消息：

![image-20250619142515313](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619142515313.png)

*9、前缀索引*

为字符串类型的字段建立索引时，索引占用空间较大，可以截取字符串的一部分建立索引；

~~~sql
create index idx_email on table_sc(email(5));/*取email字段的前5个数字建立索引*/
~~~

**索引设计原则：**

![image-20250619145743069](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250619145743069.png)