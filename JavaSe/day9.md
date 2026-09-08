### Map集合方法

~~~java
Map<String,Integer> map=new HashMap<>();
//获取全部键
Set<String> keys=map.keySet();//将键存入Set中，因为键值不重复、无序、无索引		
System.out.println(keys);
//获取全部值
Collection<Integer> values=map.values(); 
System.out.println(values);
~~~

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250525103147712.png" alt="image-20250525103147712" style="zoom: 50%;" />

---

### Map遍历方法

**1、键找值：**

~~~java
Map<String,Integer> map=new HashMap<>();

Set<String> set=map.keySet();//获取到所有的键
for(String sets:set)
{
    Integer str=map.get(sets);//获取键对应值
    System.out.println(set+"---->"+str);
}
~~~

**2、键值对：**

~~~java
Map<String,Integer> map=new HashMap<>();

Set<Map.Entry<String,Double>> set=map.entrySet();//使用Map的接口，将键值对转换为整体，存入Set中
for(Map.Entry<String,Double> sets:set)
{
    String str=sets.getKey();//Map.Entry提供的方法
    Integer values=sets.getValue();
    System.out.println(str+"---->"+values);
}
~~~

**3、Lambda：**

~~~java
Map<String,Integer> map=new HashMap<>();

map.forEach((k,v)->{
    System.out.println(k+"---->"+v);
})
~~~

---

### Map的底层原理

***实际上，Set集合的底层是基于Map实现的，只是Set集合的元素只保留键的数据，因此HashMap、LinkedHashMap、TreeMap与HashSet、LinkedHashSet、TreeSet的底层相同；***

Map集合中保证键唯一的方法是，使用方法hashCode和equals对键值进行运算并比较；当键值为自定义类时，需要重写这两个方法；

---

### 集合嵌套

~~~java
Map<String,List<String>> map=new HashMap<>();
List<String> list=new ArrayList<>();
Collections.addAll(list,"1","2","3","4","5");
map.put("江苏省",list);
 
List<String> list=map.get("江苏省");
for(String lists:list)//将嵌套的集合中的数据输出
{
    System.out.println(lists);
}
~~~

---

### 线程

**1、创建线程：**

***方法一：***

~~~java
public class Zi extends Thread
{
    public void run()
    {
        //第一步：创建子类，继承Thread
        //第二步：在子类中重写run()方法，该方法中写线程的执行任务
    }
}
-----------------------------------------------------------------------
Thread t=new Zi();
t.start();//第三步：在主程序中调用start()方法来启动子线程
~~~

>启动线程时，要调用start()方法，不能调用run()方法；
>
>不能把主线程任务写在启动子线程任务之前；

  ***方法二：实现Runnable接口（增强扩展性）***

~~~java
//写法一
public class Zi implements Runnable{
    public void run()
    {
        //重写run()方法
    }
}
----------------------------------------------------------
Runnable Run = new Zi();//创建任务对象
new Thread(Run).start();//将任务对象交给线程对象
~~~

~~~java
//写法二
Runnable Run = new Runnable(){//Runnable接口的匿名内部类（任务对象）
    public void run()
    {
        //重写run()方法
    }
}
new Thread(Run).start();//用Thread类的有参构造器创建匿名对象，并启动
~~~

> 匿名内部类：new 接口/父类() {...}，可以同时完成类的定义和对象的创建；

 ~~~java
 //写法二简化一
 new Thread(new Runnable(){
      public void run()
     {
         //重写run()方法
     }
 }
 ).start();
 ~~~

 ~~~JAVA
 //写法二简化二
 new Thread(()->{
         //重写run()方法
     }
 ).start();
 ~~~

***方法三：利用Callable接口、FutureTask类来实现（可以返回线程执行完毕后的结果）***

~~~java
public class MyCallable implements Callable<String>//该泛型类用来声明线程执行完后，返回结果的类型
{//1、实现Callable接口

    public String call() throws Exception{//2、重写方法
        //编写线程的具体任务
        return null; 
    }
}
--------------------------------------------------------------------------
Callable<String> call=new MyCallable();//3、创建Callable对象
FutureTask<String> fut=new FutureTask<>(call);//4、使用FutureTask的有参构造器创建任务对象
//作用：可以实现Runnable对象(因为其实现了Runnable接口);可以使用其get方法获取线程执行完毕后的结果；
new Thread(fut).start();//5、将任务对象交给Thread对象
fut.get();//6、获取线程执行后的结果
~~~

---

### Thread方法

![image-20250525144230562](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250525144230562.png)

![image-20250525144246312](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250525144246312.png)

~~~java
Thread t=Thread.currentThread();
sout t.getName();//获取当前正在运行的线程名
~~~

通过有参构造为线程取名：

~~~java
//需要在子类中设置构造器
public class MyThread extends Thread
{
    public MyThread (String name)
    {
        super(name);//调用Thread构造器，实现命名
    }
    public void run()
    {
        //线程实现
    }
} 
-------------------------------------------------------------------
Thread t=new MyThread("一号线程");
~~~

