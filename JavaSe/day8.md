### Collection遍历方式

**1、迭代器**

![image-20250524102755385](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524102755385.png)

~~~java
Collection<String> c=new ArrayList<>();
Iterator<String> i=c.iterator();
i.next();//取出集合中的数据，取出同时指针下移
~~~

**2、增强for循环**

~~~java
Collection<String> c=new ArrayList<>();
for(String a : c)
{System.out.println(a);}
~~~

**3、Lambda表达式：**

~~~java
c.forEach(s->{System.out.println(s);});
~~~

---

### ArrayList和LinkedList的底层

**1、ArrayList是使用数组进行存储的；**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524111729917.png" alt="image-20250524111729917" style="zoom: 50%;" />

**2、LinkedList使用双链表实现；**

新增了很多首尾操作的方法：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524112209875.png" alt="image-20250524112209875" style="zoom:50%;" />

---

### Set系列集合

Set的常用方法都是Collection提供的，没有新增常用功能；

***哈希值：一个int类型的数值，每一个对象都有一个哈希值（不同对象的哈希值有可能相同）***

**1、HashSet基于哈希表实现：**

哈希表是一种增删改查性能都较好的数据结构，哈希表=数组+链表+红黑树；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524125947918.png" alt="image-20250524125947918" style="zoom:67%;" />

> 当一个散列位置的数据超过8个且哈希表长度大于64时，链表会自动转换为红黑树

**2、LinkedHashSet与HashSet不同的是，其每个元素多了一个双链表机制记录它的前后位置：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524131948238.png" alt="image-20250524131948238" style="zoom:50%;" />

**3、TreeSet底层：**

可以使用红黑树，对元素进行排序；

**当存放自定义类时，会报错，因为无法对其进行排序，解决方法**：

~~~java
//方法一：在自定义类中，实现Comparable接口，重写其中的compareTo方法
public class Student implements Comparable<Student>
 {
    private int age;
    public int compareTo(Student o)
    {
        return this.age-o.age;//按年龄排序
    }
}

//方法二：调用TreeSet中的有参构造器，设置Comparator对象
Set<Student> s = new TreeSet<>((o1,o2)-> Double.compare(o1.getHeight(),o2.getHeight()));//简化形式

Set<Student> s = new TreeSet<>(new Comparator<Student>(){//未简化形式
    public int compare(Student o1,Student o2)
    {
        return Double.compare(o1.getHeight(),o2.getHeight());
    }
})
~~~

---

### 集合并发修改异常

当删除集合中的元素时，被删除位置的空缺会被下一个元素补齐，而遍历指针会向下移动，导致补齐的元素被忽略；

1、使用for循环的情况下，可以在删除元素后，让指针回退一位；

2、使用迭代器情况下，可以使用迭代器对象的方法remove()进行删除，不要使用集合对象的remove()方法；

3、使用增强for循环，无法解决该问题；

---

### Collections

常用静态方法（用于对集合的操作）：![image-20250524142429458](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524142429458.png)

~~~java
List<String> list=new ArrayList<>();
Collections.addAll(list,"1","2","3","4");//批量添加
Collections.sort(list,new Comparator<Student>(){//指定排序规则
    public int compare(Student o1,Student o2)
    {
        return Double.compare(o1.getHeight(),o2.getHeight());
    }
})
~~~

---

### Map集合

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250524145035968.png" alt="image-20250524145035968" style="zoom:50%;" />

> 键唯一，如果出现重复键，后出现的覆盖前出现的；
>
> 有序指的是，按照添加数据的顺序输出；
>
> 排序是按照键大小排序；

