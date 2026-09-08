### 三层架构

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250603102520450.png" alt="image-20250603102520450" style="zoom:67%;" />

> 在包中建立一个接口，再建立一个子包其中写接口的实现类；

~~~java
//调用分层时
private EmpDao empDao = new EmpDaoA();//EmpDao为接口，EmpDaoA为接口实现类
~~~

---

### 分层解耦

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250603104131040.png" alt="image-20250603104131040" style="zoom:50%;" />

***高耦合：当一个分层通过new的方式调用另一个分层功能时，会导致层与层间耦合度高（被调用类名修改时，调用层也需要修改）***

Spring为了降低耦合度，提供的方案为：

![image-20250603104850035](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250603104850035.png)

~~~java
@Autowired//运行时，IOC容器会提供该类型的bean对象，并赋值给该变量
private EmpDao empDao;

//将接口实现类加注解，从而将类交给IOC容器管理成为bean
@Component
~~~

> 可以通过对不同的实现类添加或删除Component，来调用不同的类；（解耦）
>
> 如果存在多个相同类型的bean   ①可以在想要生效的类上添加@Primary；②在创建类对象时，添加@Qualifier("bean名称")；

![image-20250603111413882](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250603111413882.png)

> 当代码被放在启动类所在包的外面，则需要在启动类中为其添加@ComponentScan({"包名","启动类所在包"})

---

### SQL



1、DDL<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250603140837291.png" alt="image-20250603140837291" style="zoom:50%;" />

> DDL可以被可视化工具替代；

2、DML<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250603142214756.png" alt="image-20250603142214756" style="zoom:50%;" />

3、DQL

~~~sql
select * from tb_emp limit 0,5
/*每页5条数据，从第1条记录开始展示*/
~~~

> null值不参与所有聚合函数的运算；
>
> 使用分组功能时，返回的字段只能是分组字段和聚合函数；

