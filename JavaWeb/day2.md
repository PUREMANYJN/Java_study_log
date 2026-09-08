### DOM

将标记语言的各个组成部分封装成对应对象：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601104020055.png" alt="image-20250601104020055" style="zoom:67%;" />

获取Element元素对象的函数：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601104804406.png" alt="image-20250601104804406" style="zoom: 50%;" />

获取出的对象也有很多方法可以使用，参考手册中有；

---

### 事件监听

事件绑定方式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601111014703.png" alt="image-20250601111014703" style="zoom:50%;" />

常见事件：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601111258466.png" alt="image-20250601111258466" style="zoom:50%;" />

~~~javascript
<input type="text" name="username" onblur="oon()" onfocus="on()">
    
<script>
    function oon()
{
    console.log("鼠标移出");
}
    function on()
{
    console.log("鼠标点击");
}
</script>
~~~

---

### Maven

作用：

> 用于管理和构建java项目的工具；
>
> 管理项目依赖的资源（jar包），避免版本冲突；
>
> 提供统一、标准的项目结构；（不论使用哪一款开发工具）

1、依赖可以传递，可以通过exclusions标签排除不需要的依赖；

2、可以通过scope标签限定依赖范围；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601135930662.png" alt="image-20250601135930662" style="zoom:50%;" />

3、生命周期：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601141433580.png" alt="image-20250601141433580" style="zoom: 50%;" />

阶段是有顺序的，后面的阶段依赖于前面的阶段，一个阶段运行时，其他阶段也会运行；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250601141636166.png" alt="image-20250601141636166" style="zoom:50%;" />

---

