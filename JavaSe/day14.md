### File类

该类用于代表当前操作系统的文件；

可以获取文件信息、创建文件夹或文件、删除文件夹或文件、判断文件类型等；

无法读写文件中的数据；

**需要使用IO流读写文件数据；**

**1、创建File类的对象**

![image-20250720112636768](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250720112636768.png)

~~~java
File f1 = new File("d:/file");  //路径不使用盘符时，默认从工程文件中寻找
f1.length();  //文件大小，字节数 
f1.exist();   //判断文件是否存在
f1.isFile();  //判断是否是文件
f1.isDirectory();  //判断是否是文件夹
f1.getName();   //获取文件名称，包括后缀
f1.lastModified();    //获取文件的最后修改时间
~~~

> 可以指向一个不存在的文件；

**2、创建和删除文件**

~~~java
f1.createNewFile();   //成功返回true
f1.mkdir();  //创建一级文件夹
f1.mkdirs();  //创建多级文件夹
f1.delete();   //删除文件或空文件夹，不能删除非空文件夹
~~~

**3、遍历文件夹**

~~~java
f1.list();   //将一级文件夹中的所有文件名装入string数组
File[] files = f1.listFiles();    //将所有一级文件对象装入File数组中
~~~

> 一级文件，指的是d:/test/01，01文件夹下的所有文件；

![image-20250720141502876](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250720141502876.png)

***方法递归：***

直接方法递归：自己调自己；

间接方法递归：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250720143807603.png" alt="image-20250720143807603" style="zoom: 50%;" />

**4、搜索文件**

使用方法递归实现；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250720145910783.png" alt="image-20250720145910783" style="zoom: 50%;" />