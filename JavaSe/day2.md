## 强制类型转换

![不同数据类型的内存大小](C:\Users\y\Pictures\Screenshots\屏幕截图 2025-05-16 112319.png)

需要注意：转换时，高到低要强制类型转换；低到高自动转换；

~~~java
public class demo{
    public static void main(String[] args)
    {
        int s=20;
        short a=(short)s;//高到低
        System.out.println(a);
        
        double b=a;//低到高
        System.out.prinyln(b);
    }
}
~~~

---

---



## 变量命名规范

![规范](C:\Users\y\Pictures\Screenshots\屏幕截图 2025-05-16 140011.png)    **常量全大写，类名首字母大写**

---

## 位运算符

1、位与

2、位或

3、异或（不一样的位，为1）

4、取反

**均按位比较**

---

## 包名设置规则

一般利用公司域名倒置作为包名

> www.baidu.com    com.baidu.www

