### 过滤器链

一个web应用中，可以配置多个过滤器，形成过滤器链；

过滤器执行顺序由过滤器类名决定；

---

### 过滤器Filter

~~~java
    @Override//拦截到请求后调用
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
//servletRequest可以从该变量中获取请求参数
//servletResponse可以响应请求结果
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse resp = (HttpServletResponse) servletResponse;
    }
~~~

登录校验过滤器：从请求参数中获取url，判断其中是否包含登录，如果是则放行；获取请求头中的令牌；判断令牌是否存在，**如果不存在，则获取result错误结果，将其转换为Json，通过resp返回浏览器**；解析令牌失败，同样返回浏览器；

---

### 拦截器Interceptor

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250609115400315.png" alt="image-20250609115400315" style="zoom:67%;" />

在表现层建拦截器包；

1、定义拦截器

~~~java
@Component//交给IOC容器管理
public class LoginCheckInterceptor implements HandlerInterceptor {
    @Override  //目标资源方法运行前运行，返回true；放行，返回false:不放行
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        System.out.println("preHandle");
        return true;
    }

    @Override  //目标资源方法运行后运行
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        System.out.println("postHandle");
    }

    @Override  //视图渲染完毕后运行，最后运行
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        System.out.println("afterCompletion");
    }
}
~~~

> 参数：handler为被调用的处理器对象，本质是一个方法对象，对反射技术中的Method对象进行再包装；

2、配置拦截器

~~~java
@Configuration //标注这是一个配置类
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginCheckInterceptor loginCheckInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
            //注册自定义的loginCheckInterceptor拦截器
        registry.addInterceptor(loginCheckInterceptor).addPathPatterns("/**");//拦截路径
    }
}
~~~

> 当多个拦截器形成拦截器链时，根据配置信息确定执行顺序：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709111821885.png" alt="image-20250709111821885" style="zoom:50%;" />
>
> preHandle返回false的情况：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709112206255.png" alt="image-20250709112206255" style="zoom: 33%;" />

![image-20250609115906156](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250609115906156.png)

![image-20250709105605497](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709105605497.png)

> 拦截器和过滤器区别：过滤器属于Servlet技术，拦截器属于SpringMVC技术；
>
> ​                                      过滤器对所有访问进行增强，拦截器仅对SpringMVC进行增强；

---

### spring事务管理

![image-20250609132503582](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250609132503582.png)

**开启事务管理步骤：**

1、将注解添加到需要使用的接口上

2、在配置类中设置事务管理器

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707142339962.png" alt="image-20250707142339962" style="zoom:67%;" />

> 关键为了配置数据源，从而让数据库中的事务加入到spring事务中；

3、在主配置类中开启事务驱动

~~~java
@EnableTransactionManagement
~~~

**事务角色：**

事务管理员，发起事务方；事务协调员，加入事务方；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707143503539.png" alt="image-20250707143503539" style="zoom: 50%;" />

**属性：**

1、rollbackFor

默认情况下，事务仅在发生RuntimeException才回滚，而该属性可以控制出现何种异常时就回滚事务

~~~java
@Transactional(rollbackFor = Exception.class)//出现Exception异常时回滚事务
~~~

2、propagation

指事务协调员对于事务管理员所携带的事务的应对方法（传播行为）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250609134301259.png" alt="image-20250609134301259" style="zoom:67%;" />

~~~java
@Transactional(propagation = Propagation.REQUIRES_NEW)
~~~

---

### AOP

通过底层的动态代理机制，对特定的方法进行编程

~~~java
@Aspect  //代表当前类为AOP类
public class TimeAspect {
    @Around("execution(* com.itheima.service.*.*(..))") //标识AOP针对的方法
    public Object TimeAspect(ProceedingJoinPoint joinPoint) throws Throwable {
        
			Signature signature = joinPoint.getSignature();//获取执行签名信息
        	String className = signature.getDeclaringTypeName();//通过签名获取接口名
        	String methodName = signature.getName();//通过签名获取方法名
        
    }
}
~~~

***核心概念：***

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250609142223572.png" alt="image-20250609142223572" style="zoom: 67%;" />

**1、通知类型**

![image-20250609143410079](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250609143410079.png)

~~~java
@Aspect  //还需要在配置类中加上@EnableAspectAutoProxy,为了告诉spring项目中有使用到AOP
public class TimeAspect {
    @Before("execution(* com.itheima.service.*.*(..))") //原始方法运行之前运行
    public void after(){
		 	
    }
}																			
~~~

> 环绕通知需要调用  ProceedingJoinPoint的对象.proceed()  来让原始方法执行，其他通知不需要；
>
> 环绕通知方法必须抛出异常Throwablle对象；

**2、抽取切入点表达式**

~~~java
@Pointcut("execution(* com.itheima.service.*.*(..))")//抽取
private void pt(){}

//使用时
@Before("pt()") 
    public void after(){
		 	
    }
~~~

> 当一个原始方法是多个AOP类通知的切入点，那么通知执行顺序由类名决定；
>
> 也可以在类上添加@Order()注解，根据括号中的序号大小顺序执行；

**3、运行流程**

①Spring容器启动

②读取所有切面配置中的切入点（即有使用到的切面）

③初始化bean，判断bean对应的类中的方法是否有匹配到的切入点：

​    如果没有直接创建对象，调用方法执行；

​    否则创建原始对象（目标对象）的**代理**对象，运行原始方法与增强内容；

**4、通知获取数据**

获取参数：

在通知的形参位置设置JoinPoint类型参数，通过类中方法可以获取原始方法中传入的参数值；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707110946697.png" alt="image-20250707110946697" style="zoom:50%;" />

> 也可以修改传入的数值；
>
> Around类型，通过ProceedingJoinPoint类获取；
>
> 当目标函数有多个形参值时，可以使用args[i]来获取不同的形参；

