### 切入点表达式

1、excution

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610101656034.png" alt="image-20250610101656034" style="zoom:67%;" />

访问修饰符、包名、类名和异常可以省略；

![image-20250610103245971](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610103245971.png)

> 从后往前查看表达式；

> **书写技巧：**
>
> 切入点通常描述接口不描述实现类；
>
> 省略访问控制修饰符；
>
> 对于增删改方法的返回值使用精准匹配，查询方法使用*通配符；
>
> 包名书写尽量不使用..；
>
> 通常不使用异常作为匹配规则；

2、annotation

~~~java
@Pointcut("@annotation(com.itheima.aop.MyLog)")  
//Mylog为自定义注解,使用了该注解的方法被视为切入点
private void pt(){}  //不需要任何实现

@Before("pt()") 
    public void after(){
		 	
    }
~~~

---

### 连接点

JoinPoint抽象了连接点，用它可以获得方法执行时的相关信息；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610105526635.png" alt="image-20250610105526635" style="zoom:67%;" />

---

### SpringBoot

**1、配置**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610110744720.png" alt="image-20250610110744720" style="zoom: 50%;" />

**2、bean管理**

①项目启动时，bean被创建在IOC容器中，可以通过以下方式获取到bean：

~~~java
    @Autowired
    private ApplicationContext applicationContext;//IOC容器对象

    @Test
    public void contextLoads() {
        //根据bean名获取
        applicationContext.getBean("userMapper");//名称为将类名的首字母小写
        
        //根据bean的类型获取
        applicationContext.getBean(UserMapper.class);
        
        //根据bean名称和类型获取
        applicationContext.getBean("userMapper",UserMapper.class);
    }
~~~

②bean作用域：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610113615175.png" alt="image-20250610113615175" style="zoom: 50%;" />

~~~JAVA
//在类(被注解为bean的类)上设置
@Scope("prototype") 
~~~

③第三方bean：

定义一个配置类，在该配置类中声明第三方Bean（默认bean名称为方法名）

~~~java
@Configuration
public claSS CommonConfig{
	@Bean  //将当前类的返回值交给IOC容器管理
	public SAXReader saxReader(EmpService empService)//通过实参，指定需要注入的方法
 	  {						
  		  return new SAXReader();//第三方bean
  	 }
}
~~~

---

### SpringBoot原理

> 配置类也会被自动配置到IOC容器中

**1、自动配置 （在启动类头上使用这些注解）**

①使用@ComponentScan进行组件扫描

~~~java
@ComponentScan({"com.example","com.itheima"})
~~~

②@Import导入类（普通类、配置类、接口实现类）

~~~java
@Import({TokenParser.class})
~~~

> 导入配置类时，配置类中所有的bean对象都会被加载到IOC容器中；
>
> 导入的接口实现类中，可能实现了导入包的操作；

③第三方bean提供注解

**2、自动配置原理**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610150024719.png" alt="image-20250610150024719" style="zoom:50%;" />

![image-20250610150057403](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250610150057403.png)

---

ssm-->springCloud-->项目-->中间件（redis、消息队列）
