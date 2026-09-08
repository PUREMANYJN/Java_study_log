### 外键

项目中现在很少使用物理外键，而是用逻辑外键

![image-20250606134239278](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250606134239278.png)

---

### 子查询

1、行子查询

子查询的结果为行记录

~~~sql
select * from tb_emp where (entrydate,job)=(select entrydate,job from tb_emp where name='韦一笑');
~~~

2、表子查询

~~~sql
select e.*,d.name 
from (select * from tb_emp where entrydate > '2006-01-01') e, tb_dept d 
where  e.dept_id = d.id
~~~

---

 ### 事务控制

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250606143055148.png" alt="image-20250606143055148" style="zoom:50%;" />

~~~sql
start transaction ;/*先执行这句*/
/*这里写需要执行的数据库操作语句*/

commit;/*如果操作语句都执行成功，则提交事务*/
rollback;/*执行失败，回滚，可以恢复操作语句执行前的数据库状态*/
~~~

---

### 索引

帮助数据库高效获取数据的数据结构

![image-20250606150103301](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250606150103301.png)

~~~sql
/*创建索引*/
create index idx_emp_name on tb_emp(name);
/*查询索引*/
show index from tb_emp;
/*删除索引*/
drop index idx_emp_name on tb_emp;
~~~

---

### MyBatis

优秀的持久层框架，用于简化JDBC开发



