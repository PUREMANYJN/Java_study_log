### 请求

**1、解决post请求中文乱码问题**

在springmvc配置类中添加；

![image-20250708094329479](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708094329479.png)

**2、请求参数**

*请求参数名与形参名不一致时：*

![image-20250708094858368](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708094858368.png)

> 请求参数名为name；
>
> 当形参为自定义类时，自动传入参数值；如果类中嵌套类，可以使用被嵌套对象名.属性名的方式传参；

*传输集合类型参数：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708100626267.png" alt="image-20250708100626267" style="zoom:67%;" />

*json传参：*

①在核心配置类中，使用注解@EnableWebMvc，开启将json数据转换为形参对象的功能；

②当传输json格式时，且使用集合或pojo接收，需要使用注解：

![image-20250708101750463](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708101750463.png)

*日期型参数：*
使用@DateTimeFormat自定义日期格式

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708103143859.png" alt="image-20250708103143859" style="zoom:67%;" />

> 默认格式为xxxx/xx/xx；

---

### 响应

在请求方法上面添加@ResponseBody注解，标明响应数据类型（响应到浏览器）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708104708901.png" alt="image-20250708104708901" style="zoom:50%;" />

> 该注解可以将return的数据转为json格式，转换依赖HttpMessageConverter接口；

---

### REST风格

访问网络资源的格式；使用该风格可以隐藏资源的访问行为、书写简化；

根据REST风格对资源进行访问成为RESTful；

通过行为动作区分对资源进行何种操作：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708110102825.png" alt="image-20250708110102825" style="zoom: 50%;" />

![image-20250708113429068](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708113429068.png)

**传统风格：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250819130308959.png" alt="image-20250819130308959" style="zoom: 50%;" />

**使用：**

在请求方法上修改 @RequestMapping(value = "/users",method = RequestMethod.POST)；

**设置请求参数（路径变量）**：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708111436479.png" alt="image-20250708111436479" style="zoom:67%;" />

为了降低代码重复度，可以在大类的前面使用注解标出访问路径并写上@ResponseBody：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708112113522.png" alt="image-20250708112113522" style="zoom:67%;" />

> @Controller和@ResponseBody可以合写为@RestController；
>
> 使用@DeleteMapping、@PutMapping、@PostMapping、@PostMapping等注解代替@RequestMapping(method = RequestMethos.POST)等；

---

### MVC放行

新建配置类，设置放行的请求路径：

![image-20250708135624274](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708135624274.png)

---

 ### SSM整合

1、整合流程：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708143025940.png" alt="image-20250708143025940" style="zoom:50%;" />

2、编写业务层(service、dao)和表现层(controller)代码；

3、使用servlet做业务层接口测试：

在test文件夹下，新建相同名称层次的包，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708145035820.png" alt="image-20250708145035820" style="zoom: 50%;" />

使用postman做表现层接口测试；

