### String类

~~~java
String s=new String();//调用类构造器初始化字符串对象
~~~

>有多种构造器，包括拼接char、byte类型的数据

**常用方法：**

![image-20250523114400303](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250523114400303.png)

> 截取字符串方法（包前不包后，截取时需要末位加1）
>
> String s="java";
> s.substring(0,2);//截取ja

**注意点：**

1、String对象中存储的内容是不可变的；每次更改值时，重新存入新的内存空间；

2、不同对象但是使用双引号（存入字符串常量池中）、且内容相同，则两个对象==（内存中仅存一份相同数据）；

3、new出来的对象不==；

---

### 集合ArrayList

**常有方法及构造器：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250523130440298.png" alt="image-20250523130440298" style="zoom:80%;" />

> 删除时，如果集合中存在多个指定元素，则删除第一个

**创建集合：**

~~~java
ArrayList<E> a=new ArrayList<E>();//E限定集合中存放的数据类型
~~~

---

### 泛型类

~~~java
//自定义泛型类
public class fan<E>
{
    private Object[] a=new Object[19];
    private int size;
    
    public boolean add(E e)
    {
        a[size++]=e;
        return true;
    }
    public E get(int index)
    {
        return (E)a[index];
    }
}
fan<String> f=new fan<String>();//实例化泛型类

//自定义范型类时，可以添加类型约束
public class fan1<E extends Cats>//类必须继承了Cats类
{
}

//可以定义多个泛型
public class fan2<E,T>
{
}
~~~

---

### 泛型接口

~~~java
//定义泛型接口
public interface Data<T>
{
 void add(T t);
 ArrayList<T> get(String name);
 }

//实现接口的类
public Class Student implements Data<Student>
{
    void add(Student t)
    {  
    };
     ArrayList<Student> get(String name)
     {
     };
}
~~~

---

### 泛型方法

~~~java
//定义泛型方法
public <E> E add(E e)//E为泛型类
{
}
~~~

> 1、泛型工作在编译阶段，程序编译为class文件时，泛型就不存在了；
>
> 2、泛型不支持具体数据类型；

---

### Collection集合体系

![image-20250523144029376](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250523144029376.png)

> 有序指的是，按照新增顺序排序

**Collection常用方法（所有单列集合都可以使用）：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250523145315730.png" alt="image-20250523145315730" style="zoom: 67%;" />