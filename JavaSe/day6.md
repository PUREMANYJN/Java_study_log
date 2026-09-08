### instanceof关键字

判断一个对象的类型

~~~java
//父子继承关系：object->person->student
Object obj=new Student();
System.out.println(obj instanceof Student);//true
System.out.println(obj instanceof Person);//true
System.out.println(obj instanceof Object);//true
System.out.println(obj instanceof Teacher);//false
System.out.println(obj instanceof String);//false
~~~

---

### 类型转化

高到低要强转；低到高自动转；

~~~java
Person p=new Student();
Student s1=((Student) p);//强制转换
Student s=new Student();
Person p1=s;//自动转换
~~~

---

### 代码块

1、匿名代码块

~~~java
{
    //
    System.out.println("代码块");
}
~~~

2、静态代码块

~~~java
static{
    //
    System.out.println("静态代码块");
}
~~~

创建实例时，先执行静态代码块（只在首次创建实例时），后执行代码块，最后执行构造器

---

### 抽象类

在抽象类中可以写抽象方法，不用写具体实现，继承抽象类的子类必须写出抽象类的具体实现

~~~java
public abstract class abc
{
    public abstract void doSomeThing();
}

public class aaa extends abc
{
    public void doSomeThing()
    {
        //必须有具体实现
    };
}
~~~

>1、抽象类不能被实例化，只能靠子类去实现
>
>2、抽象类中可以有普通方法，只有抽象类中有抽象方法 

---

### 接口

~~~java
public interface UserService
{
    void run();
}

public interface OrderService
{
    void go();
}

//实现接口的类
public class UserServiceImpl implements UserService,OrderService
{
    public void run()//必须重写接口中的所有方法
    {
    };
      public void go()
    {
    };
}
~~~

>1、接口是一种约束；
>
>2、可以被多继承；
>
>3、在其中定义的属性均为常量（public static final），定义的方法均为public abstract；

---

### 异常处理机制

~~~java
int a=19;
int b=0;
try{//监控区域
   System.out.println(a/b); 
}catch(Exception e){//括号中填入想要捕获的异常类型
    	//当监控区中内容报错后，运行e的方法，打印异常信息
}finally{//处理善后工作
    
}
~~~

> 可以有多个catch；
>
> ctrl+alt+t，自动生成包围代码；

使用throw、throws关键字将异常向上层调用者抛出：

~~~java
public class test01{
    int a=19,b=0;
    new test01().tt(a,b);//使用匿名对象调用方法
    public void tt(int a,int b) throws ........//如果在方法中无法解决该异常，则在方法上抛出
    {
        if(b==0)
        {
            throw new ......();//主动抛出异常
        }
    }
}
~~~

>throw和throws的区别，主要是，throw在方法中使用，throws在方法上使用

---

 ### 自定义异常

1、新建异常类，继承RuntimeException类或Exception类，重写父类方法

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250719094903996.png" alt="image-20250719094903996" style="zoom: 67%;" />

2、在出现异常时，使用自定义异常类new一个异常并抛出到调用者处

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250719103034733.png" alt="image-20250719103034733" style="zoom: 67%;" />

 3、调用者的catch语句打印具体异常信息
