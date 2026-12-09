### 表现层与前端数据传输协议定义

**均在表现层中建类：**

1、设置统一数据返回结果类

在类中设置相应的构造方法和getter、setter方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250708150653492.png" alt="image-20250708150653492" style="zoom:50%;" />

2、设置统一数据返回结果编码

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709090118657.png" alt="image-20250709090118657" style="zoom: 50%;" />

3、根据请求方法设定合理的Result作为返回值

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709090245029.png" alt="image-20250709090245029" style="zoom:50%;" />

---

### 异常处理器

所有异常均抛到表现层处理，异常需要分类处理，使用AOP思想处理；

  在Controller下新建异常处理器类：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709092335760.png" alt="image-20250709092335760" style="zoom:50%;" />

异常抛出：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250821095141641.png" alt="image-20250821095141641" style="zoom: 50%;" />

>@ExceptionHandler标明可以处理哪类异常，返回异常信息到前端；

---

### 项目异常处理

处理方案：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709093201091.png" alt="image-20250709093201091" style="zoom:50%;" />

1、建立异常包

2、在包中根据异常类型，建立不同的异常类<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709094458635.png" alt="image-20250709094458635" style="zoom: 50%;" />

3、在编码类中添加专用编码

4、在业务方法中，触发自定义异常

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709094628350.png" alt="image-20250709094628350" style="zoom: 67%;" />

5、在异常处理器中拦截并处理异常

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709094837428.png" alt="image-20250709094837428" style="zoom:50%;" />

> 根据自定义的异常类型在其中添加相应拦截方法；

---

### 分模块开发

1、新建模块

2、书写模块代码

3、通过maven指令安装模块到本地仓库（install指令）<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709143014883.png" alt="image-20250709143014883" style="zoom:50%;" />

4、导入模块

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709142816932.png" alt="image-20250709142816932" style="zoom:50%;" />

> 可以在被使用模块的pom文件中找到其坐标；

---

### 依赖管理

1、依赖传递性

可以直接依赖和间接依赖，都生效；

2、依赖冲突

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709141125719.png" alt="image-20250709141125719" style="zoom: 50%;" />

3、可选依赖

当一个项目的某个依赖添加了<optional>true</optional>时，该依赖不会被传递给其他项目；

4、排除依赖

获取其他项目依赖时，通过

<exclusions>

​	<exclusion></exclusion>

</exclusions>，将不需要的依赖排除；

---

### 继承与聚合

**聚合工程：**

当模块间相互依赖时，被依赖的模块发生更改后，其他模块也受影响，为了避免这种问题，需要一个工程统一管理各个模块（该工程是一个空工程，有且仅有一个pom文件）；

1、新建Maven模块，设置打包类型为pom

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709144419099.png" alt="image-20250709144419099" style="zoom: 50%;" />

2、设置当前聚合工程所包含的子模块名称

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709144455371.png" alt="image-20250709144455371" style="zoom:50%;" />

> 均在pom.xml文件中设置；
>
> 构建Maven时，根据模块间的依赖关系确定构建顺序：被使用的模块先构建；

**继承：**

*配置信息的继承；*

*在需要继承配置的子模块中添加：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709145557454.png" alt="image-20250709145557454" style="zoom:50%;" />

*父模块中可以使用标签<dependencyManagement>，说明不被继承的坐标(子模块可以覆盖，也可以直接使用父模块中的版本号)：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709150113285.png" alt="image-20250709150113285" style="zoom: 50%;" />

子模块可以单独添加坐标使用该依赖，不需要添加版本号，因为父模块中已经声明：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250709150517371.png" alt="image-20250709150517371" style="zoom:50%;" />

> 聚合用于快速构建项目，继承用于快速配置；