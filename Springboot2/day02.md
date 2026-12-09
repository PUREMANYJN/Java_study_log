### SpringBoot整合（ssm day07）

通用方式是，导入对应的starter，然后根据提供的配置格式，配置非默认值对应的配置项；

---

### 整合ssmp

写好一层后，需要对该层的所有方法进行测试；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820125441268.png" alt="image-20250820125441268" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820125519955.png" alt="image-20250820125519955" style="zoom:50%;" />

测试代码写在与开发模块同样的包路径下；

**MP还可以简化业务层的开发：**

~~~java
public interface IBookService extends IService<Book>
{}
~~~

~~~java
@Service
public class BookServiceImpl extends ServiceImpl<BookDao,Book> implements IBookService
{}
~~~

可以使用MP提供的业务层方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820130823833.png" alt="image-20250820130823833" style="zoom: 50%;" />

可以添加自定义业务层方法，自定义方法名应该与已提供方法名不一致，避免重写方法；

**表现层消息一致性处理：**ssm day5

**前后端调用：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250820143048816.png" alt="image-20250820143048816" style="zoom: 50%;" />

