### 反射

用于加载类，并以编程的方式解剖类中的各种成分（成员变量、方法、构造器等）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529104847225.png" alt="image-20250529104847225" style="zoom:50%;" />

**获取Class对象的三种方法：**

~~~java
Class c1 = 类名.class;
c1.getName();//全类名
c1.getSimpleName();//简名
~~~

~~~java
Class c2 = Class.forName("文件路径");
~~~

~~~java
Student s= new Student();
Class c3 = s.getClass();//c1==c2==c3
~~~

**从类中获取构造器：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529110145300.png" alt="image-20250529110145300" style="zoom:50%;" />

~~~java
Constructor[] c = c1.getConstructors();
for(Constructor cs : s)
{
    sout cs.getName();//构造器名
    sout cs.getParameterCount();//构造器中参数个数
}
~~~

~~~java
Constructor c = c2.getConstructor();//通过控制参数个数与类型，获取指定构造器
~~~

*构造器类的方法：*

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529112522135.png" alt="image-20250529112522135" style="zoom:50%;" />

~~~java
Class c = Student.class;
Constructor cc = c.getDeclaredConstructor(String.class,int.class); 
cc.setAccessible(true);//禁止检查访问权限
Student s = (Student) cc.newInstance(“小明”，18);//如果构造器为私有类型，则需要先进行暴力反射
~~~

**获取类中成员变量：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529114937463.png" alt="image-20250529114937463" style="zoom:50%;" />

~~~java
Class c = Student.class;
Field[] f = c.getFields();//获取全部成员变量
Field f1 = c.getDeclardeField("name");//根据成员变量名获取

Student s = new Student();
f1.set(s,"小明");//为获取到的成员变量赋值

String str = f1.get(s);//获取成员变量的值
~~~

**获取类的成员方法：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529121945823.png" alt="image-20250529121945823" style="zoom:50%;" />

~~~JAVA
Class c = Student.class;
Method m = c.getMethod("eat",String.class);//获取名为eat形参类型为String的方法

Student s = new Student();
Object o = m.invoke(s);//调用方法
~~~

**反射的最重要用途：适合做Java框架**

---

### 动态代理

1、新建代理：

![image-20250529145217649](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529145217649.png)

2、使用代理：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250529145311903.png" alt="image-20250529145311903" style="zoom: 67%;" />