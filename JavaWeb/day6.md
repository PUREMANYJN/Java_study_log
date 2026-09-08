### JDBC

是使用Java语言操作关系数据库的一套API，由数据库厂商提供（驱动包）

---

### 数据库连接池

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250607132458674.png" alt="image-20250607132458674" style="zoom: 67%;" />

---

### lombok

可以通过注解的方式为类自动生成构造器、getter/setter等方法

![image-20250607133518515](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250607133518515.png)

> Mapper注解可以在接口的头上使用，运行时，会自动生成该接口的实现类，并且将该对象交给IOC容器管理；然后需要使用该接口时，可以使用注解Autowired注入类型为 UserMapper的 Bean

~~~java
@Mapper
public interface UserMapper {
    @Select("select * from user")
     public List<User> list();
}

@Autowired
private UserMapper userMapper;
~~~

---

### 预编译SQL

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250607142742638.png" alt="image-20250607142742638" style="zoom:50%;" />

1、可以提高性能（对于同一种sql语句，只需编译一次，然后根据不同的参数执行）

2、更安全，可以防止 sql注入（直接将参数设置在语句中时，可以使用参数使得判断值永远为真）

~~~java
@Delete("delete from user where id = #{id}") //#{}就可以实现sql语句预编译
public int delete(Integer id);               //${}不是预编译，而是直接拼接参数
~~~

