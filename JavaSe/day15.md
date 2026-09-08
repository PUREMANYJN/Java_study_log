### 字符集

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727094545938.png" alt="image-20250727094545938" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727094414597.png" alt="image-20250727094414597" style="zoom: 50%;" />

> 开发时应该使用UTF-8编码；
>
> 编解码使用不同的字符集时，可能会产生乱码，英文和数字一般不会出现乱码；

**编码：**

![image-20250727095618971](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727095618971.png)

~~~java
String data = "abc";
Byte[] b = data.getBytes();
~~~

**解码：**

![image-20250727095638982](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727095638982.png)

~~~java
String s = new String(b);      
String s = new String(b,0,3);     //截取一部分   
~~~

### IO流

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727100552165.png" alt="image-20250727100552165" style="zoom: 33%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727100645712.png" alt="image-20250727100645712" style="zoom: 33%;" />

> 蓝框为接口，红框为实现类；

**1、文件字节输入流**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727100831340.png" alt="image-20250727100831340" style="zoom: 50%;" />

~~~java
InputStream is = new FileInputStream("d:/1.txt");
byte[] b = new byte[3];
int len;
len = is.read(b);           //读取的数据被装入字节数组中,len记录读取的长度
~~~

> 读取汉字时可能会被截断导致汉字显示乱码：
>
> 方法一、可以定义一个与文件大小一样的字节数组接收数据，从而避免汉字乱码；
>
> 方法二、使用方法byte[] b = is.readAllBytes()，将文件全部字节读入一个字符数组中；

~~~java
is.close();     //流使用完毕后需要手动关闭
~~~

**2、文件字节输出流**

![image-20250727103746430](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727103746430.png)

~~~java
OutputStream os = new FileOutputStream("d:/1.txt");
byte[] b = "abcdef".getBytes();
os.write(b,0,1);
~~~

**案例：文件复制**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250727104409273.png" alt="image-20250727104409273" style="zoom: 67%;" />

