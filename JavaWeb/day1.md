### JS

**输出语句：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530131607412.png" alt="image-20250530131607412" style="zoom:50%;" />

**变量：**

1、用var关键字来声明变量，可以存放不同类型的值；变量可以重复定义，为全局变量；

2、关键字let，为局部变量；不能重复定义；

3、关键字const，初始值不可以改变；

**数据类型：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530132907953.png" alt="image-20250530132907953" style="zoom: 67%;" />

**运算符：**

使用==会自动转换类型；使用===不会自动转换类型；

0、空字符串、null、undefined和NaN转换为boolean类型后，均为false；

**函数：**

函数实参不需要指定数据类型；返回值也不需要指定数据类型；

~~~javascript
//定义方式一
function add(a,b)
{
    return a+b;
}
//定义方式二
var add = function(a,b)
{
    return a+b;
}

//调用
add(10,19);
~~~

**对象：**

*1、Array*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530140353406.png" alt="image-20250530140353406" style="zoom:50%;" />

> 长度可变，类型可变；
>
> 默认初始化为undefined；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530141655083.png" alt="image-20250530141655083" style="zoom:50%;" />

~~~javascript
var a = [1,2,3,4,5];
a.forEach(function(e){
    console.log(e);}
         );
//简化上方forEach
a.forEach((e) =>  {
    console.log(e);}
         );
~~~

*2、String*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530143445579.png" alt="image-20250530143445579" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530143507037.png" alt="image-20250530143507037" style="zoom: 50%;" />

 ~~~javascript
 var str = "Hello World";
 str.indexOf("lo");//返回3
 str.substring(0,5);//返回Hello，含头不含尾
 ~~~

*3、自定义对象*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530144633394.png" alt="image-20250530144633394" style="zoom:50%;" />

~~~javascript
var user = {
    name:"Tom",
    age:10,
    gender:"male",
    //eat: function()
    //{
    //    alert("吃");
    //}
    eat(){
         alert("吃");
    }
}
user.name;
user.eat();
~~~

**JSON：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530145459645.png" alt="image-20250530145459645" style="zoom: 67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530150345145.png" alt="image-20250530150345145" style="zoom: 67%;" />

~~~javascript
var jsonstr = '{"name":"xiaoming","age":18,"addr":["北京","上海","深圳"]}';
var obj = JSON.parse(jsonstr);
obj.name;//返回xiaoming
JSON.stringify(obj);//输出可得{"name":"xiaoming","age":18,"addr":["北京","上海","深圳"]}
~~~

**BOM：**

将浏览器的各个组成部分封装为对象：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530151238325.png" alt="image-20250530151238325" style="zoom:50%;" />

*1、window*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250530152224536.png" alt="image-20250530152224536" style="zoom:50%;" />

~~~javascript
location.href="www.baidu.com";//为浏览器地址栏设置网址并跳转
~~~

~~~javascript
var flag = confirm("您确定删除该记录吗？");//根据用户选择，返回true或flase

var i = 0;
setInterval(function(){
    i++;
    console.log("定时器执行了"+i+"次");
},1000);//执行1000次该函数

setTimeout(function(){
    alert("");
},3000);//延迟3秒执行函数
~~~

