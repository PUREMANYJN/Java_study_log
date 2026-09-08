### Stream流

***可以更加简洁的操作集合中的数据；***

**1、获取Stream流的方法：**

![image-20250617143702329](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250617143702329.png)

~~~java
ArrayList<String> list = new ArrayList<>();//单列
list.stream().forEach(s->System.out.println(s));//将stream流中的数据打印出来
-------------------------------------------------------------
int[] a = {1,2,3};//数组
Arrays.stream(a).forEach(s -> System.out.println(s));	
------------------------------------------------------------------
Stream.of(1,2,3,4,5,6).forEach(s -> System.out.println(s));	//零散
//Stream流的静态方法of(),实参可以传递数组，但是数组必须是引用数据类型，如果传入基本数据类型，则会把整个数组当作是一个元素
~~~

> 双列集合可以将键或键值对整体放入Stream流中；
>
> s代表集合中的每一个数据；

 **2、Stream流的中间方法：**

![image-20250617150159784](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250617150159784.png)

~~~java
Stream<String> stream1 = list.stream().filter(s -> s.startsWith("张"));
Stream<String> stream2 = stream1.filter(s -> s.length() == 3);
----------------------------------------------------------------------
Stream<String> stream3 = stream1.filter(s -> s.length() == 3);//报错
~~~

>由于原来的Stream流只能使用一次，所以尽量使用链式编程；

**map方法：**

~~~java
list.stream().map(new Function<String,Integer>()//两个泛型分别为转换前后的类型
                  {
                      public Integer apply(String s)
                      {
                          String[] arr = s.split("-");
                          String ageString = arr[1];
                          int age = Integer.parseInt(ageString);
                          return age;//返回转换后的数据
                      }
                  })//简化前
----------------------------------------------------------------------
list.stream().map(s -> Integer.parseInt(s.split("-")[1]));//简化后
~~~

**3、Stream流终结方法：**

![image-20250720090303234](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250720090303234.png)

使用终结方法后，不会再返回流；

~~~java
student.stream().max((o1,o2) -> Double.compare(o1.getHeight(),o2.getHeight)).get();
~~~

收集Stream流，就是将流操作后的数据返回到集合或数组中去：

![image-20250720091252832](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250720091252832.png)

~~~java
Stream S = student.stream().filter(s -> s.getHeight() > 170);
 S.collect(Collectors.toList());
//将流中数据放入list中
S.collect(Collectors.toSet());  //报错
S.collect(Collectors.toMap(a -> a.getName(),a -> a.getHeight));  //收集为Map写法
~~~

> 流只能收集一次；

~~~java
Student[] arr = student.stream().filter(s -> s.getHeight() > 170).toArray(len -> new Student[len]);
//将数据收集到Student类型的数组中
~~~

