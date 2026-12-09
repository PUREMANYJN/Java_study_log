### 测试表现层接口

**匹配响应体（json格式）：**

![image-20250825101545106](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825101545106.png)

**匹配响应头：**

![image-20250825101944654](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825101944654.png)

> 可以将上述的匹配规则都使用起来（匹配器定义在同一个方法中），从而实现更精准的匹配；

---

### 防止测试接口在数据库中留下垃圾数据

在测试类上添加@Transactional，可以让测试参数的数据库事务自动回滚；

也可以手动控制是否回滚：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825103939263.png" alt="image-20250825103939263" style="zoom:50%;" />

---

### 添加随机参数

可以在配置文件中，添加随机参数供测试或程序运行使用：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825104924382.png" alt="image-20250825104924382" style="zoom:50%;" />

> 变量后可以使用小括号填值来规定随机值的范围；

---

### 数据源配置

SpringBoot提供3种内嵌的数据源对象，可使用其中一种使用：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825110542820.png" alt="image-20250825110542820" style="zoom:50%;" />

可以指定数据源：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825110624332.png" alt="image-20250825110624332" style="zoom:50%;" />

也可以使用（不指定数据源类型时）默认（hikari）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825110731589.png" alt="image-20250825110731589" style="zoom:50%;" />

> 指定数据源时，url应该放在外层；

---

### 另一种数据层解决方案

**JdbcTemplate**

**不需要Dao及其他任何类，注入JdbcTemplate即可操作数据库；**

**操作数据库的模板对象；**

1、删除MP启动器的依赖、添加Jdbc的启动器依赖；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825125456997.png" alt="image-20250825125456997" style="zoom:50%;" />

2、删除MP相关配置信息；

3、配置JdbcTemplate：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825125702025.png" alt="image-20250825125702025" style="zoom: 50%;" />

> fetch-size决定单次查询中，获取不同数据的执行效率；

4、使用：

将JdbcTemplate作为形参注入方法中：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825114158979.png" alt="image-20250825114158979" style="zoom:50%;" />

*查询所有（数据封装成多个Map对象输出）：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825114040026.png" alt="image-20250825114040026" style="zoom:50%;" />

![image-20250825124908221](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825124908221.png)

*查询所有（将结果封装成一个类对象，使用list数组存储）：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825125020735.png" alt="image-20250825125020735" style="zoom: 50%;" />

> rm为行映射；
>
>  rs为封装结果集，数据库中取出的数据封装在该集合中；

![image-20250825125100598](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825125100598.png)

*插入数据：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825125219745.png" alt="image-20250825125219745" style="zoom:50%;" />

---

### SpringBoot提供多种数据库技术（替换MYSQL）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825130608182.png" alt="image-20250825130608182" style="zoom:50%;" />

特点：内存中运行，资源占用小，能够提高开发效率；

1、导入相应jar包：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825130754539.png" alt="image-20250825130754539" style="zoom:50%;" />

2、删除mysql相关依赖；

3、配置h2数据库信息：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825135133818.png" alt="image-20250825135133818" style="zoom:50%;" />

> enabled为控制控制台是否开启的开关；
>
> path指定访问h2数据库的路径；

4、浏览器输入localhost/h2，更改数据源配置信息（与h2在同一级下），登入数据库系统；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825140018101.png" alt="image-20250825140018101" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825141412559.png" alt="image-20250825141412559" style="zoom: 33%;" />

> 更换数据库与持久化层无关，因此无需改变持久化部分；

---

### NoSQL解决方案

**Redis**是一款key-value存储结构的内存级NoSQL数据库<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825141912976.png" alt="image-20250825141912976" style="zoom: 50%;" />；

**独立于上述数据库技术，二者可以同时存在；**

*1、添加依赖*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825144329132.png" alt="image-20250825144329132" style="zoom:50%;" />

*2、配置信息*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825144906183.png" alt="image-20250825144906183" style="zoom:50%;" />

*3、使用*

注入redis对象：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825145309272.png" alt="image-20250825145309272" style="zoom:50%;" />

根据存储的数据类型及存储方法确定执行方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825145324666.png" alt="image-20250825145324666" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825145417252.png" alt="image-20250825145417252" style="zoom:50%;" />

**问题：**在开发环境中对redis数据库做出的修改，在redis控制台中无法查询到，同理，控制台的修改，开发环境也无法感知；因为redisTemplate是泛型类，操作需要指定好数据类型才能够被redis控制台有效发现；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250825151149521.png" alt="image-20250825151149521" style="zoom:50%;" />