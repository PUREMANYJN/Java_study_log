### Spring框架系统架构

上层依赖下层

![image-20250705134405513](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705134405513.png)

---

### Ioc/DI

DI：当IOC容器中存在相互关联的bean时，会被自动关联

**IOC使用：**

1、导入spring依赖

2、创建需要交给spring管理的类和接口

3、在xml文件中配置

![image-20250705140757602](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705140757602.png)

> id名称随意，class为目标类的包名

4、初始化容器，通过容器获取bean

~~~Java
public class app
{
    public static void main(String[] args)
    {//通过加载配置文件获取容器对象
        ApplicationContext ctx = new ClassPathXmlApplicationContext("applicationContext.xml");
     //获取资源
        BookService bookService = (BookService) ctx.getBean("bookService");
        bookService.save();
    }
}
~~~

> 双引号中的内容与配置文件中的id属性一致

**DI使用：**

1、删除new形式创建对象的代码

2、在需要使用其他对象的类中，写上目标类的set方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705142122117.png" alt="image-20250705142122117" style="zoom:50%;" />

3、在xml文件中配置property属性

![image-20250705142223135](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705142223135.png)

> 可以在bean标签中使用scope属性设置bean作用范围

---

### bean实例化

实例化：就是将方法或类转化为对象交给Spring容器管理的过程；

四种方法：

1、通过构造方法创建bean，如果没有无参构造方法，则会抛出异常BeanCreationException

类中定义构造方法，该类就会被实例化为bean；

2、使用静态工厂实例化bean

![image-20250705144315436](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705144315436.png)

> getOrderDao返回一个new的orderDao对象

3、使用实例化工厂实例化bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705144824296.png" alt="image-20250705144824296" style="zoom: 67%;" />

4、使用FactoryBean实例化bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705145440957.png" alt="image-20250705145440957" style="zoom: 50%;" />

> 在新建的文件中写入以上代码；
>
> 需要实例化哪个类，就在泛型中填入哪个类；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705145635758.png" alt="image-20250705145635758" style="zoom:67%;" />

---

### bean生命周期

**控制生命周期：**

*方法一：*

在目标类中写出bean初始化和销毁前的对应操作方法，在配置文件中bean标签中，使用属性指明这两个方法

![image-20250705153519393](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705153519393.png)

> init和destory方法，都需要在被实例化的类中实现；
>

手动关闭容器：![image-20250705153641857](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705153641857.png)

*方法二：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705154456213.png" alt="image-20250705154456213" style="zoom:67%;" />

> bean的初始化和销毁顺序，与配置文件xml中的配置顺序有关，先初始化的后销毁；
>
> 所有的bean初始化后才执行业务方法，所有的业务方法执行完毕后才bean销毁：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250714092851392.png" alt="image-20250714092851392" style="zoom:50%;" />

**周期：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250705154621312.png" alt="image-20250705154621312" style="zoom: 33%;" />

