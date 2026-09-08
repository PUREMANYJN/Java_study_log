### 游标

用来存储查询结果集的数据类型，可以使用它对结果集进行循环处理；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621102751684.png" alt="image-20250621102751684" style="zoom: 50%;" />

~~~sql
create procedure p1(in u_age int)
{
	begin 
		declare c_stu cursor for select name,age from student where age<=u_age;
		declare c_name varchar(100);
		declare c_age int;
		
        create table t_stu{
        
        }
        
        open c_stu;
        
        while true do
        	fetch c_stu into c_name,c_age;
       		insert into t_stu values(null,c_name,c_age);
        end while;
        
        close c_stu;
        
	end;
}
~~~

---

### 条件处理程序

用来定义在流程控制结构执行过程中遇到问题时相应的处理步骤；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621104953849.png" alt="image-20250621104953849" style="zoom:50%;" />

> 在声明游标后声明该语句

~~~sql
declare exit handler for SQLSTATE '02000' close U_stu;
/*满足状态码02000，则退出过程，并关闭u_stu*/
~~~

---

### 存储函数

有返回值的存储过程，参数只能是In类型；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621110332590.png" alt="image-20250621110332590" style="zoom:50%;" />

~~~sql
create FUNC p1(in n int)
returns int determinsitc  /*返回值类型为整数*/
begin

   declare total int default 0;
   
   sum:loop 
   		if n<0 then
   			leave sum;
   		end if;
   		if n%2 = 1 then
   			  set n:= n-1;
   			  iterate sum;
   		end if; 
   		
   	set total := total + n;
   	set n = n-1;
   end loop sum;
   
   select total;
end;

select p1(50);  /*获取返回值*/
~~~

---

### 触发器

在插入删除更新之前或之后，触发并执行触发器中定义的SQL语句集合；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621111529529.png" alt="image-20250621111529529" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621111721973.png" alt="image-20250621111721973" style="zoom:50%;" />

~~~sql
create trigger tb_user_trigger
 after insert on tb_user for each row
begin 
	insert into user_log values(new.name......); /*可以在该语句中，使用new或old关键字记录修改前后的数据*/
end;
~~~

---

### 锁

三类锁：    <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621113900851.png" alt="image-20250621113900851" style="zoom:50%;" />

**1、全局锁**

~~~sql
flush tables with read lock;/*加上全局锁*/
unlock tables;/*释放锁*/
~~~

**2、表级锁**

①*表锁：*共享读锁（所有线程可以读，不可写）；独占写锁（其他线程不可读写）

~~~sql
lock tables 表名 read/write;
unlock tables;/*释放锁*/
~~~

②*元数据锁：*维护表结构，为了避免DML与DDL冲突，保证读写的正确性；（访问数据时，自动加锁）

![image-20250621125223861](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621125223861.png)

查看元数据锁![image-20250621132108912](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621132108912.png)

 ③*意向锁：*为了解决已存在行锁与即将加上的表锁冲突，加表锁的时候不需要逐行检查是否有行锁，使用意向锁来减少表锁的检查；

方法：加上行锁同时后产生意向锁，加表锁时，查看其与意向锁是否兼容，如果兼容，则直接加锁，否则阻塞；

分为共享锁、排他锁：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621132859728.png" alt="image-20250621132859728" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621130209709.png" alt="image-20250621130209709" style="zoom:50%;" />

查看意向锁与行锁

![image-20250621133058866](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621133058866.png)

~~~sql
select * from score where id = 1 lock in share mode; 
/*为行加上共享锁，为表score加上意向共享锁*/
~~~

**3、行级锁**

![image-20250621133950278](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621133950278.png)

*①行锁：*共享锁、排他锁

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621134240786.png" alt="image-20250621134240786" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621134503616.png" alt="image-20250621134503616" style="zoom:50%;" />

> 在锁的基础上加锁，如果可以加就是兼容，不可以加就不兼容

![image-20250621134740428](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621134740428.png)

> InnoDB根据索引加锁，当检索条件有不包含索引的，会升级为表锁

*②间隙锁：* **？？？？？？？**

![image-20250621142621104](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621142621104.png)

> next-key lock为临键锁

![image-20250621143810735](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621143810735.png)

---

### InnoDB引擎

![image-20250621144700144](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621144700144.png)

**1、内存架构：**

![image-20250621145109645](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621145109645.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621145220246.png" alt="image-20250621145220246" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621145452968.png" alt="image-20250621145452968" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621145620937.png" alt="image-20250621145620937" style="zoom:67%;" />

> 1，事务提交时写入并刷新到磁盘；0，每秒......；2，事务提交后写入，每秒刷新到磁盘一次；

**2、磁盘结构**

![image-20250621150454905](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621150454905.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621150751806.png" alt="image-20250621150751806" style="zoom: 50%;" />

~~~SQL
create tablespace tb_spa add
datafile 'tb_spa.ibd'
engine = Innodb;
~~~

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621151049335.png" alt="image-20250621151049335" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621151116559.png" alt="image-20250621151116559" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621151228172.png" alt="image-20250621151228172" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250621151316071.png" alt="image-20250621151316071" style="zoom:67%;" />