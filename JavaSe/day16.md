### 释放管道

将业务代码与关闭管道代码写在一起，当业务代码抛出异常时，会导致关闭管道的代码无法执行；

**两种方法解决：**

方法1，try-catch-finally；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726095137768.png" alt="image-20250726095137768" style="zoom: 50%;" />

方法2，try-with-resource；![image-20250726095534531](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726095534531.png)

> 将需要释放的资源对象（实现了AutoCloseable）写在try后面的小括号中，则可以自动释放；

----

### 字符流

**1、文件字符输入流**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726100746738.png" alt="image-20250726100746738" style="zoom:50%;" />

~~~java
Reader f1 = new FileReader("d:/1.txt");
char[] buffer = new char[3];
f1.read(buffer);
~~~

**2、文件字符输出流**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726102307914.png" alt="image-20250726102307914" style="zoom:50%;" />

输出数据后，必须使用刷新操作（或关闭流）将数据刷新到文件中，文件才会发生更改；

~~~java
Writer w = new FileWriter("d:/1.txt");
w.write("1");
w.close;   //关闭流
w.flush;   //刷新流
~~~

---

### 缓冲流

![image-20250726105708994](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726105708994.png)

流中自带8kb缓冲池，可以降低对硬盘的读写次数；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726110311843.png" alt="image-20250726110311843" style="zoom: 50%;" />

**1、字节缓冲流**

![image-20250726110418945](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726110418945.png)

~~~java
InputStream in = new FileInputStream("d:/1.txt");
InputStream inb = new BufferedInputStream(in);

OutputStream os = new FileOutputStream("d:/1.txt");
OutputStream osb = new BufferedOutputStream(os);

inb.read(buffer);
osb.write(buffer,0,3);
~~~

**2、字符缓冲流**

字符缓冲输入流：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726112728767.png" alt="image-20250726112728767" style="zoom:50%;" />

~~~java
Reader fr = new FileReader("d:/1.txt");
BufferedReader bfr = new BufferedReader(fr);    //为了使用新功能，不使用多态写法

bfr.read(buf);
~~~

字节缓冲输出流：

![image-20250726113803456](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726113803456.png)

~~~java
Writer fw = new FileWriter("D:/1.txt");
BufferedWriter bfw = new BufferedWriter(fw);
~~~

> 性能比较：低级字节流，一个字节一个字节复制，耗时最长；
>
> 低级字节流，字节数组复制，耗时第二长；（字节数组大小会影响性能）
>
> 缓冲流，一个字节一个字节复制，耗时第三长；
>
> 缓冲流，字节数组复制，耗时最短；

---

### 转换流

为了解决代码编码与文件编码不一致导致的读取乱码问题；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726135710506.png" alt="image-20250726135710506" style="zoom: 33%;" />

**1、字符输入转换流**

先获取原始字节流，然后再将其按真实的字符集编码转换为字符输入流；

![image-20250726124941538](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726124941538.png)

~~~java
InputStream in = new FileIntputStream("d:/1.txt");    //获取原始字节流
Reader isr = new InputStreamReader(in,"GBK");   //转化为字符流
~~~

**2、字符输出转换流**

获取输出字节流，将其转换为指定字符集编码的字符输出流；

![image-20250726134742121](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726134742121.png)

~~~java
OutputStream ot = new FileOutputStream("d:/1.txt");
Writer ots = new OutputStreamWriter(ot,"GBK");
BufferedWriter bw = new BufferedWriter(ots);      //可以将字符输出流包装为缓冲字符输出流
~~~

---

### 打印流

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726135755831.png" alt="image-20250726135755831" style="zoom:33%;" />

可以实现打印什么出去，就是什么出去，不会被自动转换；

![image-20250726140259079](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726140259079.png)

~~~~java
OutputStream opt = new PrintStream("D:/1.txt");
opt.println(79);    //会自动换行
~~~~

> PrintStream与PrintWriter唯一的区别就是，后者可以写字符数据；

**可以实现输出语句的重定向：**

使用setOut方法将系统默认打印流换为自定义打印流；

![image-20250726141942687](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726141942687.png)

---

### 数据流

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726142236705.png" alt="image-20250726142236705" style="zoom:33%;" />

**1、数据输出流**

可以将数据的类型和值一起输出；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726142454561.png" alt="image-20250726142454561" style="zoom: 50%;" />

~~~java
DataOutputStream dst = new DataOutputStream(new FileOutputStream("d:/1.txt"));
dst.writeInt(1);
dst.writeDouble(3.14);
~~~

**2、数据输入流**

用于读取数据输出流写出去的数据；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726143238683.png" alt="image-20250726143238683" style="zoom: 50%;" />

~~~java
DataInputStream dis = new DataInputStream(new FileInputStream("d:/1.txt"));
int i = dis.readInt();
Double e = dis.readDouble();
~~~

> 读取的顺序与输出流的输出顺序一致；

---

### 序列化流

对象序列化：将java对象写入到文件中；

对象反序列化：将文件中的java对象读出来；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726144040042.png" alt="image-20250726144040042" style="zoom:33%;" />

**1、对象字节输出流（序列化）**

![image-20250726144230677](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726144230677.png)

~~~java
User u = new User(1,2,3);    //创建自定义类对象
ObjectOutputSteam oos = new ObjectOutputSteam(new FileOutputStream("d:/1.txt"));
oos.writeObject(u);   
~~~

> 对某个对象进行序列化时，需要让该对象的自定义类实现接口Serializable；

**2、对象字节输入流（反序列化）**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726145045918.png" alt="image-20250726145045918" style="zoom: 50%;" />

~~~java
ObjectInputStream ois = new ObjectInputStream(new FileInputStream("d:/1.txt"));
User u1 = (User)ois.readObject();
~~~

> 在自定义类的属性中添加transient修饰符，可以使其不被序列化；<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250726145530156.png" alt="image-20250726145530156" style="zoom: 50%;" />

---

### IO框架

**commons-io：**

导入框架到项目中：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727093441279.png" alt="image-20250727093441279" style="zoom: 50%;" />

![image-20250727092502681](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727092502681.png)

~~~java
FileUtils.copyFile(new File("d:/1.txt"),new File("d:/2.txt"));
~~~

