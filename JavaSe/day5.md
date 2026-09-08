### Static关键字

1、使用static关键字的方法为**静态方法**，可以直接使用类名.方法名的方式调用；（方法和类一起加载）

~~~java
public class Student
{
public static void say(){
System.out.println("学生说话");
}
}
//调用say
Student.say();
~~~

2、如果是**非静态方法**（无Static关键字）,则需要实例化对象，使用对象名.方法名的方式调用；

（类实例化时，方法加载）

~~~java
public class Student
{
public void say(){
System.out.println("学生说话");
}
}
//调用say
Student S=new Student();
S.say();
~~~

---

### 关键字New实例化对象

1、使用该方法实例化对象时，类必须有无参构造器；

2、当定义了有参构造器时，默认无参构造器会被覆盖，因此要有无参构造器的空实现；

~~~java
public Student 
{
    String name;
    public Student()
    {};
    public Student(String n)
    {
        this.name=n;
    }
}
//main中
Student S=new Student();
~~~

---

### IDEA快捷键

alt+insert 插入构造函数或get、set方法；

ctrl+h查看类的继承关系；

---

### super关键字

当父类与子类中有同名的方法或变量时，可以在子类或主程序中使用super调用父类中的同名成员；

~~~java
public class Person
{
    public String name;
    public void setName(String n){
        this.name=n;
    }
}

public class Student extends Person
{ 
    public String name;
    public void setName(String n)
    {
        this.name=n;
        super.name=n;//为父类中的属性赋值
        super.setName(n);//调用父类中的成员函数
    }
}
~~~

---

### 重写方法

发生在非静态方法的情况下，子类和父类拥有同名非静态方法，当在主程序中，父类引用指向子类时，子类方法**重写**父类方法；

（因此，调用的方法，由new，决定）

~~~java
public class B
{
    public void test()
    {
        System.out.println("B");
    }
}
public class A extends B
{
    public void test()
    {
        System.out.println("A");
    }
}
//主程序
A a=new A();
a.test();//输出A，子类重写父类方法
~~~

> 静态方法时，调用父类还是子类方法，取决于调用对象的类型；

---

### 多态

1、子类可以调用自己或父类的方法；

2、父类可以调用与子类共有的或自己独有的方法

3、调用哪些方法，取决于其指向的对象（**多态**）

~~~java
public class Person {
  public void say()
  {
      System.out.println("person");
  }
}
public class Student extends Person{

    public void say()
    {
        System.out.println("student");
    }

    public void eat()
    {
        System.out.println("eat");
    }
}
//主程序中
        Person P=new Student();
        P.say();//调用Student中的方法
		P.eat();//报错
~~~

**父类对象无法调用自己没有但子类有的方法：**

~~~java
List<String> list=new LinkedList<String>();
list.addFirst("a");//该方法是LinkedList中的，List中没有，因此会报错
~~~

