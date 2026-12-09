### synchronized优化

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403094430756.png" alt="image-20260403094430756" style="zoom:50%;" />

**轻量级锁**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403094835441.png" alt="image-20260403094835441" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403100803975.png" alt="image-20260403100803975" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403095519893.png" alt="image-20260403095519893" style="zoom: 50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403100609434.png" alt="image-20260403100609434" style="zoom: 50%;" />

>将对象当前「无锁」的 Mark Word 复制到自己栈的锁记录中（备份原状态，用于后续解锁）；
>
>解锁：先销毁线程1的栈帧中对应同步块的锁记录（重入计数 - 1，重入计数 = 当前线程进入该对象同步代码块的总层数，只有计数减到 0，才代表线程彻底用完了锁，真正释放），线程 1 用 CAS 将锁记录中备份的「原无锁 Mark Word」写回对象头，CAS 成功，对象回到无锁状态，轻量级锁完全释放；

**锁膨胀**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403101912234.png" alt="image-20260403101912234" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403102019273.png" alt="image-20260403102019273" style="zoom:50%;" />

> 修改成重量锁的同时需要在对象的Mark Word中添加重量锁指针，为了线程1释放锁后找到并唤醒阻塞线程；
>
> 线程1解锁失败的原因是对象Mark Word中的轻量锁已经被修改成了重量锁，需要按照重量锁方式解锁；

**重量锁自旋**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403104728962.png" alt="image-20260403104728962" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403103144081.png" alt="image-20260403103144081" style="zoom:50%;" />

>每个 Java 对象的对象头，都会关联一个 Monitor 实例，`synchronized` 加锁的本质，就是线程尝试抢占这个对象的 Monitor 的所有权，只有成功拿到 Monitor 所有权的线程，才能进入 `synchronized` 同步块执行；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403103229548.png" alt="image-20260403103229548" style="zoom:50%;" />

**偏向锁**

同一个线程对同一对象使用不同的同步代码块时，同样需要重入锁，这是不必要的，使用偏向锁进行优化，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403105215927.png" alt="image-20260403105215927" style="zoom:50%;" />

> 访问hashCode会撤销偏向锁，因为对象头中的空间比较金贵，无锁状态下存储的是hashCode，使用偏向锁后，对象头中存储的就是线程id，hashCode就会被存储到加锁线程中；

**其他优化**

①减少上锁时间

同步代码块中尽量短，过长容易导致锁膨胀，轻量锁升级为重量锁；

②减少锁粒度

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403110240335.png" alt="image-20260403110240335" style="zoom:50%;" />

③锁粗化

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403110705973.png" alt="image-20260403110705973" style="zoom:50%;" />

④锁消除

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403110833211.png" alt="image-20260403110833211" style="zoom:50%;" />

⑤读写分离

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260403110902073.png" alt="image-20260403110902073" style="zoom:50%;" />

> 在原数组上读，在复制的新数组写，只要对写的数组进行同步即可；