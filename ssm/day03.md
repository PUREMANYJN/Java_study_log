### SpringMVC

**入门配置：**

*1、导入SpringMVC和servlet坐标*

*2、定义controller*

使用@Controller定义bean

使用@RequestMapping("/")，设置访问路径

使用@ResponseBody，设置当前操作的返回值类型

*3、创建SpringMVC的配置文件，用来加载controller对应的bean*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707152744203.png" alt="image-20250707152744203" style="zoom:67%;" />

*4、定义一个servlet容器启动的配置类，在里面加载spring配置*

![image-20250707152513416](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707152513416.png)

**工作流程：**

*1、服务器初始化*

![image-20250707153841204](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707153841204.png)

*2、单次请求过程*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707154040648.png" alt="image-20250707154040648" style="zoom: 50%;" />

**Controller加载控制与业务bean加载控制：**

确保Spring与SpringMVC分别加载各自相关bean

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707155443648.png" alt="image-20250707155443648" style="zoom:50%;" />

*方式一：*<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707155825848.png" alt="image-20250707155825848" style="zoom: 50%;" />

*方式二：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707160337491.png" alt="image-20250707160337491" style="zoom:50%;" />

*方式三：*

修改servlet容器启动的配置类![image-20250707155624078](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250707155624078.png)