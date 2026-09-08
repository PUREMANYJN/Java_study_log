### SQL优化

**1、大批量数据插入**![image-20250620102753658](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620102753658.png)

> 记录间按回车分割，记录各字段按逗号分割；

**2、主键优化**

InnoDB插入数据使用主键顺序插入方式；

页分裂：当有一个主键需要插入已经按序排好的页中时，新建一页，将需要插入的页中一半的记录及待插入记录移动到新页中，然后将该新页使用指针与其他页顺序连接；

页合并：当被删除数据所在页的数据小于页长度的一半时，会查看相邻页的数据是否可以合并；

*主键设计原则：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620104518278.png" alt="image-20250620104518278" style="zoom: 50%;" />

**3、order by优化**

查看sql执行过程中extra字段显示数据：

![image-20250620105808539](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620105808539.png)

~~~sql
create index idx_ord on student(age desc,goat asc);
select id,age,goat from student order by age desc,goat asc;
~~~

> 为排序字段建立相应索引，可以提升排序效率(Using index)；

**4、group by优化**

同样通过建立索引提升效率

**5、limit优化**

![image-20250620112406828](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620112406828.png)

**6、count优化**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620113316965.png" alt="image-20250620113316965" style="zoom: 50%;" />

**7、update优化**

当where条件中的字段没有索引时，会给整张表加锁；如果有索引仅会给单列加锁；

所以，尽量使用有索引的列作为条件；

---

### 视图

~~~sql
create or replace view stu_v_1 as select......   /*新建或修改视图*/
~~~

对视图操作会对原有表数据进行修改；

**检查选项：**

~~~sql
create or replace view stu_v_1 as select id from stu_v_2 where id>15 with cascaded check option;
insert into stu_v_1 values();/*会同步检查视图stu_v_2中的条件*/
----------------------------------------
create or replace view stu_v_1 as select id from stu_v_2 where id>15 with local check option;
insert into stu_v_1 values();/*会同步检查视图stu_v_2中的条件,如果stu_v_2没有检查选项，则会忽视它的限定条件*/
~~~



![image-20250620133249986](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620133249986.png)

---

### 存储过程

事先经过编译并存储在数据库中的一段sql语句集合；

特点：封装、复用、可以接收参数和返回数据、减少网络交互提升效率；

~~~sql
create procedure 过程名()
begin
	/*sql语句*/
end;

call 过程名();	/*调用过程*/
~~~

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620134728090.png" alt="image-20250620134728090" style="zoom:67%;" />

**变量：**

*1、系统变量：*

全局变量(GLOBAL)、会话变量(SESSION)（一个会话就是一个控制台窗口）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620135520913.png" alt="image-20250620135520913" style="zoom:50%;" />

*2、用户自定义变量：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620140457772.png" alt="image-20250620140457772" style="zoom:50%;" />

~~~sql
set @var_name = '男',@var_gender = '女'
---------------------------------------------
select count(*) into @Var_name from student /*将查询结果赋值给变量Var_name*/
~~~

*3、局部变量：*

在其声明的begin......end块内使用，使用前需要DECLARE声明

~~~sql
create procedure p2()
begin
	declare stu_count int default 0; /*声明变量类型和名称，同时设置初始默认值*/
	set stu_count := 10;/*赋值*/
end;
~~~

**流程控制：**

*1、if*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620142005422.png" alt="image-20250620142005422" style="zoom: 50%;" />

*2、参数*

   三种类型      <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620142614472.png" alt="image-20250620142614472" style="zoom: 50%;" />

   用法    <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620142824272.png" alt="image-20250620142824272" style="zoom:50%;" />

~~~sql
create procedure p1(in score int,out result varchar(10))
{
	
}

call p1(89,@result);
---------------------------------------------------------
create procedure p1(inout score double)
{

}

set @score = 87;
call p1(@score);
select @score;	/*输出score*/
~~~

*3、while*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620144655886.png" alt="image-20250620144655886" style="zoom:50%;" />

*4、repeat*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620145136672.png" alt="image-20250620145136672" style="zoom:50%;" />

*5、loop*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620145452913.png" alt="image-20250620145452913" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250620145521403.png" alt="image-20250620145521403" style="zoom:50%;" />

~~~sql
create procedure p1(in n int)
begin

   declare total int default 0;
   
   sum:loop 
   		if n<0 then
   			leave sum;/*跳过整个循环*/
   		end if;
   		if n%2 = 1 then
   			  set n:= n-1;
   			  iterate sum;/*跳过本次循环*/
   		end if; 
   		
   	set total := total + n;
   	set n = n-1;
   end loop sum;
   
   select total;
end;
~~~

