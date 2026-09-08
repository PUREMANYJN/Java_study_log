### HTTP

请求方式：![image-20250602141224544](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250602141224544.png)

请求响应：

![image-20250602141748485](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250602141748485.png)

web服务器（Tomcat）：

对HTTP协议进行封装，程序员不必直接对协议进行操作；

---

### 请求

获取请求参数：

~~~java
@RequestMapping("/simpleParam")
public String simpleParam(String name,Integer age)
{
    System.out.println(name+":"+age);
    return "ok";//返回到客户端/浏览器中
}
----------------------------------------------------------------------------
@RequestMapping("/simpleParam")
public String simpleParam(@RequestParam(name = "name") String username,Integer age)
    //当服务器传参的参数名与实参名不一致需要映射
{
    System.out.println(name+":"+age);
    return "ok";
}
~~~

>当参数为自定义类型时，需要在自定义类中重写toString方法才可以打印出获取到的数据；
>
>参数类型可以是，简单参数、简单实体、复杂实体、数组、集合

~~~java
//参数类型：实体
@RequestMapping("/simpleParam")
public String simpleParam(User user)//服务器端传入相应的对象属性值即可
{
    System.out.println(user);
    return "ok";
}
~~~



~~~java
//参数类型：集合
@RequestMapping("/simpleParam")
public String simpleParam(@RequestParam List<String> hobby)//@RequestParam的作用是将多个数据封装进集合中
{
    System.out.println(hobby);
    return "ok";
}
~~~



~~~java
//参数类型：Json
@RequestMapping("/simpleParam")
public String simpleParam(@RequestBody User user)//@RequestBody将Json数据封装进入对象中
{
    System.out.println(user);
    return "ok";
}
~~~



~~~java
//参数类型：路径参数
@RequestMapping("/path/{id}")//可以通过增加 /{} 来接收更多的路径参数，同时形参数也要相应改变
public String simpleParam(@PathVariable Integer id)
{
    System.out.println(id);
    return "ok";
}
~~~

---

### 响应

***响应：Web服务器在接收到前端的Http请求后，将处理请求后的结果或数据返回到前端***

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250602170350354.png" alt="image-20250602170350354" style="zoom:50%;" />

为了让响应数据格式统一，需要有一个统一响应结果封装类；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250602171613713.png" alt="image-20250602171613713" style="zoom:67%;" />



<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250602171410742.png" alt="image-20250602171410742" style="zoom: 67%;" />