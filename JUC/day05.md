### 同步模式之顺序控制

**wait-notify实现**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424101154806.png" alt="image-20260424101154806" style="zoom: 50%;" />

**park实现**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424101856915.png" alt="image-20260424101856915" style="zoom:50%;" />

**实例**

①wait-notify解决

有3个线程，每个线程可以分别打印3次，分别只能打印a、b、c，要求最后输出5次abc，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424103429246.png" alt="image-20260424103429246" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424103550943.png" alt="image-20260424103550943" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424103652613.png" alt="image-20260424103652613" style="zoom:50%;" />

②ReentrantLock解决

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424105904487.png" alt="image-20260424105904487" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424110106224.png" alt="image-20260424110106224" style="zoom:50%;" />

> 休眠后几行代码是为了主动唤醒a休息室，启动整个交替打印流程；
>
> 休眠是为了保证3个子线程全部启动、进入await阻塞状态；

③park&unpark解决

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424111916636.png" alt="image-20260424111916636" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424111939917.png" alt="image-20260424111939917" style="zoom:50%;" />

---

### JMM

**java内存模型**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424115304545.png" alt="image-20260424115304545" style="zoom: 50%;" />

**设计模式：两阶段中止模式**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424121106919.png" alt="image-20260424121106919" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424121946367.png" alt="image-20260424121946367" style="zoom:50%;" />

> 使用该方法就可以不用考虑sleep过程中的打断标记被清除，因为stop替代了isInterrupted方法，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424122030682.png" alt="image-20260424122030682" style="zoom:50%;" />

**设计模式：犹豫模式（Balking）**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424123303446.png" alt="image-20260424123303446" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424122935640.png" alt="image-20260424122935640" style="zoom:50%;" />

> 使用volatile标识stop无效，因为多线程情况下可能出现并发修改问题；

---

### volatile原理

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424142150540.png" alt="image-20260424142150540" style="zoom:50%;" />

**保证可见性**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424142429860.png" alt="image-20260424142429860" style="zoom:50%;" />

**保证有序性**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424142628517.png" alt="image-20260424142628517" style="zoom:50%;" />

> volatile无法保证原子性：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424142905287.png" alt="image-20260424142905287" style="zoom:50%;" />

**double-checked locking问题**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424143528376.png" alt="image-20260424143528376" style="zoom:50%;" />

> 以上代码中的同步锁只在第一次获取实例时有用，实例产生后就不需要再对该段代码使用同步锁，所以使用两次判断，避免直接加锁产生的性能损耗，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424143847533.png" alt="image-20260424143847533" style="zoom:50%;" />
>
> > 产生新问题：会产生有序性问题，synchronized只能保证，锁外的代码不能重排进锁内、锁内代码不能重排到锁外；

字节码：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424145248958.png" alt="image-20260424145248958" style="zoom:50%;" />

> 17~24对应：INSTANCE = new Singleton();

jvm可能先执行24再执行21，则多线程下，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424145422077.png" alt="image-20260424145422077" style="zoom:50%;" />

> t2返回对象时，对象的构造方法还没有调用；

**解决double-checked locking问题**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424150203568.png" alt="image-20260424150203568" style="zoom:50%;" />

> 在局部变量上添加volatile修饰，就可以防止指令重排，解决问题，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424150416837.png" alt="image-20260424150416837" style="zoom:50%;" />

---

### 习题

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424153949602.png" alt="image-20260424153949602" style="zoom:50%;" />

**一**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424151245455.png" alt="image-20260424151245455" style="zoom:50%;" />

**二**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424152542391.png" alt="image-20260424152542391" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424152921883.png" alt="image-20260424152921883" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424153149554.png" alt="image-20260424153149554" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424153219446.png" alt="image-20260424153219446" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260424153633300.png" alt="image-20260424153633300" style="zoom:50%;" />
