### 共享带来的问题

**临界区**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412110413756.png" alt="image-20260412110413756" style="zoom:50%;" />

**竞态条件**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412110613574.png" alt="image-20260412110613574" style="zoom:50%;" />

**解决竞态条件**

**①synchronized解决方案**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412110945395.png" alt="image-20260412110945395" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412112541688.png" alt="image-20260412112541688" style="zoom:50%;" />

锁对象面向对象改进：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412113929048.png" alt="image-20260412113929048" style="zoom:50%;" />

方法上的synchronized：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412114418721.png" alt="image-20260412114418721" style="zoom:50%;" />

实例：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412123949852.png" alt="image-20260412123949852" style="zoom: 50%;" />

> 加锁的是静态方法，锁住的是类对象（Number.class），所有实例共用 1 把锁，实例a获取锁后其他实例就无法获取锁；
>
> 加锁的是非静态方法，则锁住的是当前实例对象（this），每个实例有自己独立的锁，所以实例可以并行执行；

---

### 线程安全分析

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412124940169.png" alt="image-20260412124940169" style="zoom:50%;" />

> 局部变量引用的对象：
>
> ~~~java
> public void test() {  
>     // list：【局部变量】（在栈里，线程私有）  
>     // new ArrayList<>()：【局部变量引用的对象】（在堆里，线程共享） 
>     List<String> list = new ArrayList<>(); 
> }
> ~~~

**局部变量线程安全分析**

①局部变量

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412125345540.png" alt="image-20260412125345540" style="zoom:50%;" />

> 不共享则线程安全；

同理：         

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412145409703.png" alt="image-20260412145409703" style="zoom:50%;" />

> 可能出现错误，线程1还没有添加，线程2就移除，导致报错：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412145535061.png" alt="image-20260412145535061" style="zoom:50%;" />
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412145615020.png" alt="image-20260412145615020" style="zoom:50%;" />

②局部变量引用

为了不出错（保证线程安全），可以将list设为局部变量，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412150108710.png" alt="image-20260412150108710" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412145746278.png" alt="image-20260412145746278" style="zoom:50%;" />

③局部变量的引用暴露给外部

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412150832698.png" alt="image-20260412150832698" style="zoom:50%;" />

> 子类中的重写方法，可能对局部变量的引用进行修改，导致线程安全问题的产生；
>
> 因此private修饰符是可以保证线程安全的；

**常见线程安全类**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412151722482.png" alt="image-20260412151722482" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412153232683.png" alt="image-20260412153232683" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412153834891.png" alt="image-20260412153834891" style="zoom:50%;" />

**不可变类线程安全性**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412154425178.png" alt="image-20260412154425178" style="zoom:50%;" />

> substring返回的结果实际上是将原本的字符串数组复制一份得到的，因此String内部的状态未被改变；

**案例分析**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412161703619.png" alt="image-20260412161703619" style="zoom:50%;" />

> 线程不安全，conn为成员变量，处于堆中，被所有线程共享；
>
> 第一步：线程 A（用户 1）发起请求
>
> 1. 线程 A 执行代码，给 `conn` 赋值：`conn = 数据库连接1`
> 2. 线程 A 正准备用这个连接执行 SQL……
>
>  第二步：线程 B（用户 2）同时发起请求
>
> 1. 线程 B 也执行代码，直接覆盖 `conn`：`conn = 数据库连接2`
> 2. 此时，线程 A 的连接已经被偷偷换掉了！
>
>  第三步：线程 A 继续执行
>
> 线程 A 拿着被线程 B 覆盖后的连接 2，去执行自己的 SQL
>
> 如果将conn放入方法update中，即可保证线程安全，因为此时conn变为局部变量，局部变量存在于线程栈，每个线程有自己独立的栈，互不干扰；

**练习22~25**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412172118256.png" alt="image-20260412172118256" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412172110550.png" alt="image-20260412172110550" style="zoom:50%;" />

> 锁范围this，会导致线程不安全，`synchronized (this)` 只锁定了「当前转出账户」，对「目标转入账户 target」没有任何加锁效果，导致 `target.setMoney()` 这行代码完全处于无锁的并发状态，这是转账线程不安全的根本原因；
>
> 场景：
>
> - 账户 A：1000，账户 B：1000
>
> - 线程 1：A 转 B 100
>
> - 线程 2：C 转 B 100
>
>   两个线程同时执行
>
> 1. 线程 1 锁 A，扣 A 100 → A=900
>
> 2. 线程 2 锁 C，扣 C 100 → C=900
>
> 3. 关键：给 B 加钱时，没有任何锁！
>
>    线程 1 读取 B=1000 → 准备改成 1100
>
>    线程 2 同时读取 B=1000 → 准备改成 1100
>
> 4. 最终 B 的余额是 1100，而不是正确的 1200
>
> 因此需要将锁的范围扩大到Account.class；

---

### Monitor

**java对象头** <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412174908691.png" alt="image-20260412174908691" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260412175102832.png" alt="image-20260412175102832" style="zoom:50%;" />