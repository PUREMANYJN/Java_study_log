### 后台线程

将缓冲池中的内容刷新到磁盘文件中；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624103645587.png" alt="image-20250624103645587" style="zoom: 50%;" />

---

### 事务原理

如何保证事务的AICD

1、redo log保证事务的持久性![image-20250624104747204](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624104747204.png)

> redo log buffer文件在缓冲池中文件页被脏时生成，缓冲池中数据刷新到磁盘中时，redo log buffer文件也会传到磁盘redo log file文件中

2、undo log保证事务原子性

![image-20250624105455239](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624105455239.png)

> insert产生的日志仅在回滚是需要，事务提交后删除；update和delete产生的日志快照读时也需要，因此不会立即删除；

---

### MVCC

![image-20250624110603606](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624110603606.png)

![image-20250624110337676](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624110337676.png)

> 当前读：同一时刻，可以读到其他用户修改后的数据；快照读：同一时刻，不能读到其他用户修改后的数据，只能读到原始数据；

1、隐藏字段（自动在原数据表中生成）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624111205156.png" alt="image-20250624111205156" style="zoom:50%;" />

undo log版本链：当有多个事务对数据表改动时，形成多条修改备份记录连接成链状；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624113413463.png" alt="image-20250624113413463" style="zoom:50%;" />

readview（读视图）：快照读的数据依据，记录并维护系统当前活跃的（未提交的）事务id；

> sql查询时，生成该视图；
>
> RC隔离级别时，每查询一次生成一个读视图；RR隔离级别时，仅在事务第一次查询时生成读视图；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624113726101.png" alt="image-20250624113726101" style="zoom: 50%;" />

版本链访问规则：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624114120335.png" alt="image-20250624114120335" style="zoom: 50%;" />

> 是事务 creator_trx_id （当前正在读取数据的事务当前正在读取数据的事务）要访问事务 trx_id （数据行某一个历史版本的修改者事务 ID）修改的数据；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260903173839175.png" alt="image-20260903173839175" style="zoom:50%;" />

---

### 系统数据库

Mysql数据库安装后，自带的四个数据库：

![image-20250624125532037](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624125532037.png)

1、mysql客户端使用：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624125849754.png" alt="image-20250624125849754" style="zoom: 50%;" />

~~~sql
mysql -h192.168.200.202 -p3306 -uroot -p1234 itDb -e"select * from stu"
~~~

2、mysqladmin：

执行管理操作的客户端程序，可以用来检查数据库的配置和状态，创建删除数据库；

~~~sql
mysqladmin --help
~~~

3、mysqlbinlog：

系统生成日志，使用二进制保存

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624131245873.png" alt="image-20250624131245873" style="zoom: 50%;" />

4、mysqlshow：

快速查出存在哪些表、数据库、表中列和索引

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624131604337.png" alt="image-20250624131604337" style="zoom:50%;" />

~~~~sql
mysqlshow  -uroot -p1234 --count 
~~~~

5、mysqldump：

备份数据库或在不同数据库之间进行数据迁移

![image-20250624132213598](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624132213598.png)

~~~sql
mysqldump -uroot -p123456 -t db01 > db01.sql
mysqldump -uroot -p123456 -T /root db01 score    /*导出文件存放路径为root，源文件为数据库db01中的score表*/
~~~

6、mysqlimport：

数据导入，专门导入mysqldump -T导出的数据文件

~~~java
mysqlimport -uroot -p123456 db01 score.txt
source /root/db01.sql
~~~

---

### 日志

**1、错误日志**

记录当mysql启动和停止时，以及服务器发生错误时的相关信息

**2、二进制日志**

记录所有DDL和DML，可以灾难时数据恢复，MYSQL主从赋值

![image-20250624141649726](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624141649726.png)

*查看日志：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624142032720.png" alt="image-20250624142032720" style="zoom: 67%;" />

> 当日志格式为ROW时，需要使用-v，才能看到SQL语句

*删除日志：*

![image-20250624143122976](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624143122976.png)

**3、查询日志**

记录客户端的所有操作语句；

查看日志开关：

~~~sql
show variables like '%general%';
~~~

打开开关：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624143610114.png" alt="image-20250624143610114" style="zoom:50%;" />

查看日志内容：

~~~sql
tail -f mysql_query.log
~~~

 **4、慢查询日志**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624144653860.png" alt="image-20250624144653860" style="zoom:50%;" />

记录所有执行时间超过long_query_time设置值的sql语句

编辑文件：

~~~sql
vim /etc/my.cnf
~~~

> 默认不会记录管理语句和没有使用索引查找的语句

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624145406853.png" alt="image-20250624145406853" style="zoom:50%;" />

---

### 主从赋值

指将主库中的DDL和DML操作通过二进制日志传入从数据库，并在从数据库中重新执行，从而使得主从库数据保持同步；

优点：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624150621378.png" alt="image-20250624150621378" style="zoom:50%;" />   

原理：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250624151045564.png" alt="image-20250624151045564" style="zoom:50%;" />