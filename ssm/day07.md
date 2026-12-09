### SpringBoot整合

**JUnit：**

在测试启动类上面加上注解@SpringBootTest；

当测试启动类所在的包名路径与实际启动类的包名路径不一致时，需要在注解中指明启动类；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713090403039.png" alt="image-20250713090403039" style="zoom:50%;" />

**Mybatis:**

新建项目时，勾选MyBatis相关框架及驱动器；

只需要在配置文件中添加数据源信息即可，其他写法全部一致；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713091836110.png" alt="image-20250713091836110" style="zoom:50%;" />

**Druid：**

导入starter，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820104306259.png" alt="image-20250820104306259" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820104104336.png" alt="image-20250820104104336" style="zoom:50%;" />

**ssm：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713094636412.png" alt="image-20250713094636412" style="zoom: 50%;" />

---

### MyBatisPlus

基于MyBatis框架基础上开发的增强型工具，旨在简化开发、提高效率；

1、创建项目时，勾选MySql驱动器，不需要勾选Mybatis相关选项；

2、手动添加依赖

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713100443175.png" alt="image-20250713100443175" style="zoom:50%;" />

3、设置JDBC参数；

4、创建实体类

jar包lombok，可以使用注解代替在类中写getter、setter等方法；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713102137821.png" alt="image-20250713102137821" style="zoom:50%;" />

5、定义数据接口，继承BaseMapper<User>

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713100641438.png" alt="image-20250713100641438" style="zoom: 50%;" />

> 核心用法，会自动生成常用业务方法；

**分页查询 ：**

1、新建配置类，设置分页拦截器<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713104206168.png" alt="image-20250713104206168" style="zoom: 50%;" />

2、执行分页查询

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713104344722.png" alt="image-20250713104344722" style="zoom:50%;" />

> Page(2,3)指的是，查询第2页，每页3条数据；
>
> userDao.selectPage(page,null)返回的依然是IPage对象；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820113529794.png" alt="image-20250820113529794" style="zoom: 33%;" />

**条件查询：**

先使用QueryWrapper设置查询条件，然后将条件作为形参传入查询方法；

*使用方法：*

  方法一

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713110227543.png" alt="image-20250713110227543" style="zoom: 67%;" />

  方法二

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713110722907.png" alt="image-20250713110722907" style="zoom:50%;" />

*多条件可以使用链式思想实现：*

~~~java
lqw.lt().gt(); //大于()且小于()
lqw.lt().or().gt(); //大于()或小于()
~~~

*null值处理（传入条件为null时，转换成sql语句会使得"null"变成条件）：*

①可以添加if语句事先判断

②使用条件参数控制

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713111852548.png" alt="image-20250713111852548" style="zoom:50%;" />

> 如果不满足条件，则不使用该条件；

*查询投影：*

1、结果字段中包含类中部分属性：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713113056539.png" alt="image-20250713113056539" style="zoom:50%;" />

2、查询结果包含类中未定义属性：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713113154480.png" alt="image-20250713113154480" style="zoom: 50%;" />

> 如果有复杂且未提供的，使用Mybatis实现；

*查询条件：*

~~~java
lqw.eq(User::getName,"Jerry");  //等于
lqw.between(User::getAge,10,30);  //between and
lqw.like(User::getName,"J");  //含有J的记录被查
lqw.likeLeft(User::getName,"J");  //%J
~~~

**自定义类与表中字段的映射：**

![image-20250713140123841](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713140123841.png)

> 当表中字段与类中成员变量名不一致时，使用value属性标明；
>
> 当类中存在多于表中字段的成员变量时，使用exist属性标明；
>
> 使用@TableName标明类与哪张表关联；
>
> 使用select属性标明，哪个成员变量值不被查询语句查出；

**增删改：**

*id生成策略：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713141457472.png" alt="image-20250713141457472" style="zoom: 50%;" />

> 在自定义类的类中，通过@TableId(type = IdType.AUTO)设置；
>
> 也可以在配置文件中设置全局策略：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713141914666.png" alt="image-20250713141914666" style="zoom:50%;" />

*多记录操作：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713142322011.png" alt="image-20250713142322011" style="zoom:50%;" />

*逻辑删除：*

在表中添加逻辑删除字段，类中添加相应的成员变量，并添加注解标识为逻辑字段；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713143227121.png" alt="image-20250713143227121" style="zoom: 67%;" />

> value值表示未被逻辑删除，delval值表示已被逻辑删除；

查询时，会添加对逻辑字段的条件判断，从而实现被逻辑删除的记录不被查出；

删除语句被转换为更新逻辑字段的更新语句；

> 可以在配置文件中配置：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713143633722.png" alt="image-20250713143633722" style="zoom:50%;" />

*乐观锁：*

1、在表中和类添加字段version，类中需要添加注解@Version标明为乐观锁；

2、添加拦截器

![image-20250713145420259](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713145420259.png)

3、业务方法修改数据时，需要通过先取后修改的方式才能触发乐观锁

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713145611922.png" alt="image-20250713145611922" style="zoom:50%;" />

> 原理：记录被修改一次，version字段值会增加一次，如果取出的记录version值与修改时的version值不一致，则操作会被拦截；![image-20250713145809016](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250713145809016.png)