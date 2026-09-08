### 保证线程安全

***方法一：同步代码块***（性能好）

为访问共享资源的核心代码上锁，以保证线程安全；

~~~java
synchronized("任意java对象,作为锁对象"){
    //核心代码
}
~~~

>如果在静态方法中使用锁，则将字节码（类名.class）作为锁对象

***方法二：同步方法***（可读性好）

把访问共享资源的核心方法上锁；

~~~java
public synchronized void test()
{
    //核心方法
}
~~~

***方法三：Lock锁***

在核心代码所在类中，创建Lock对象，然后调用其方法进行加锁和解锁

~~~java
Lock lc=new ReentrantLock();//在类的开头写

lc.lock();//上锁

lc.unlock();//解锁，二者将核心代码包裹
~~~

> 为了防止程序执行过程中出错，导致解锁未被执行，可以使用try  catch finally进行处理

---

### 线程通信

多线程之间相互唤醒、轮流等待，达到协同完成任务的效果；

需要注意的是线程通信的基础是保证线程安全；

线程应该先唤醒其他线程，然后再进入等待；

~~~java
this.notifyAll();//唤醒所有线程
this.wait();//等待自己
~~~

---

### 线程池

可以复用线程的技术（因为大量创建线程会导致系统性能大幅下降）

**1、建立线程池：**

![image-20250526130016022](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250526130016022.png)

~~~java
ExcutorService pool = new ThreadPoolExecutor(3,5,8,TimeUnit.SECONDS,new ArrayBlockingQueue<>(4),Executors,defaultThreadFactory(),new ThreadPoolExecutor.AbortPolicy());
//ExcutorService为接口，ThreadPoolExecutor是它的实现类
~~~

> 当任务队列满，且核心线程忙时，创建**临时线程**；
>
> 当核心、临时线程都忙，且任务队列满时，**拒绝新任务**；

**2、使用线程池：**

①线程池处理Runnable任务

~~~java
Runnable target = new MyRunnable();
pool.execute(target);//创建线程
pool.execute(target);//创建线程
pool.execute(target);//创建线程
pool.execute(target);//复用已有线程
pool.execute(target);//复用已有线程

pool.shutdown();//待所有任务完成后关闭
pool.shutdownNow();//立即关闭
~~~

②线程池处理Callable任务

~~~java
Future<String> f1 = pool.submit(new MyCallable());
sout f1.get();
~~~

**3、新任务拒绝策略：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250526133021319.png" alt="image-20250526133021319" style="zoom: 50%;" />

**4、使用Executors类的静态方法创建线程池对象：**

![image-20250526134955034](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250526134955034.png)

> 底层还是通过类ThreadPoolExecutor创建线程池对象

 ~~~java
 ExecutorService pool = Executors.newFixedThreadPool(3);
 ~~~

---

### 并发与并行

并发指的是cpu可以同时处理n个线程；并行指的是cpu在不同的线程间迅速切换执行，使得大量线程可以同时运行；

### 线程的六种状态

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250526141718856.png" alt="image-20250526141718856" style="zoom:50%;" />

---

### 乐观锁和悲观锁

悲观锁：开始就加锁，线程访问完毕解锁，频繁加解锁导致效率低下；

乐观锁：开始不上锁，等出现线程安全问题是才控制，效率高；（线程在将修改后的数据存储之前，比较内存中的数据与自己的数据是否一致，如果不一致说明内存数据已经被其他线程修改，则重新进行运算）



