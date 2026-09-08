### java文档生成方式

~~~jaava
package com.yi.base

//*
*@author yi
*@version 1.0
*@since 1.8
*/
public class doc{

String name;
/**
*@param name
*@return 
*@throws Exception
*/
public String test(String name) throws Exception{
 return name;
}
}
~~~

找到文件目录，使用DOS命令javadoc命令，生成java文档（在文件所在目录中）

内容与多行注释的内容相关

---

### scanner对象

用于接受键盘输入的数据

1、使用next方式接收输入：

> 遇到空格中断

~~~java
public class demo1
{
    public static void main(String[] args){
        Scanner scanner=new Scanner(System.in);
        System.out.println("使用next方式接受：");
        if(scanner.hasNext()){
            String str=scanner.next();
            System.out.println(str);
            scanner.close();
        }
    }
}
~~~

2、使用nextLine方式接收输入：

> 遇到回车中断

~~~java
public class demo1
{
    public static void main(String[] args){
        Scanner scanner=new Scanner(System.in);
        System.out.println("使用nextLine方式接受：");
        if(scanner.hasNextLine()){
            String str=scanner.nextLine();
            System.out.println(str);
            scanner.close();
        }
    }
}
~~~

---

### 代码反编译

在项目结构中找到“编译器输出地址”，将其中的class文件复制到运行的java文件夹下，在idea中打开class文件

---

### 定义和遍历数组

~~~
int[] arg={1,2,3,4,5};
for(int x:arg)
{
System.out.print(x);
}
~~~

---

### 使用命令行传参

使用DOS找到顶级目录，在顶级目录下找到需要执行的java文件，用java命令同时传参

---

### 可变参数

使用后可以传入多个参数（数组）。

1、一个方法中只能使用一个可变参数

2、任何普通参数必须在其之前声明

~~~java
    public static void varyNb(int... a){
        System.out.println(a[0]);
    }
~~~



