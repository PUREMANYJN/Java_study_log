### Sentinel的线程隔离与Hystix的线程隔离有什么区别

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316101727150.png" alt="image-20260316101727150" style="zoom:50%;" />

![image-20260316101943358](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316101943358.png)

---

### Sentinel的限流与Gateway的限流差别

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316102143038.png" alt="image-20260316102143038" style="zoom: 33%;" />

**固定窗口计数器算法：**

![image-20260316102805397](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316102805397.png)

> 弊端：当多个请求在两个窗口交接处，使得在1000ms内（不在原窗口中）出现了超出阈值的情况，可能导致服务宕机；

**滑动窗口计数器算法：**

为了解决固定窗口的弊端，

![image-20260316104411117](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316104411117.png)

> 区间数量越大（划分的越细），限流越准确；

**令牌桶算法：**

令牌生产速率要低于服务器处理能力，以应对不规律的请求频次；

![image-20260316105700538](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316105700538.png)

> 代码中的实现，是计算两次请求的时间间隔，在间隔的时间内，能够生产几个令牌，是否足够两次请求消耗；
>
> 请求到达服务器时，不一定平滑，因为只要请求频率低于令牌生产频率，就可以到达服务器；

**漏桶算法：**

令牌桶算法的改进；

![image-20260316110713973](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316110713973.png)

> 代码中用队列实现桶，
>
> ![image-20260316111034558](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316111034558.png)

**限流算法对比：**

![image-20260316111325731](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316111325731.png)

![image-20260316111504111](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316111504111.png)

> Gateway中的限流功能单一且会影响redis性能，所以一般不是用其限流功能；

---

### Sentinel源码分析

![image-20260316114715618](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316114715618.png)

实现上述功能的核心骨架就是一个类**ProcessorSlotChain**，这个类基于责任链模式来设计，将不同的功能封装为一个个Slot，请求进入后逐个执行即可：

![image-20260316115149213](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316115149213.png)

> 用于数据统计：![image-20260316115358792](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316115358792.png)
>
> 用于规则判断：
>
> ![image-20260316115429271](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316115429271.png)
>
> ![image-20260316120111058](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316120111058.png)
>
> > 链路树，实际上就是资源间的调用关系图；

数据构建过程中产生的节点有两类：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316120432247.png" alt="image-20260316120432247" style="zoom:50%;" />

> ![image-20260316121256077](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316121256077.png)
>
> eg：
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316121441654.png" alt="image-20260316121441654" style="zoom: 33%;" />

---

### 核心API：Entry

Sentinel中的资源用Entry来表示，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316145602761.png" alt="image-20260316145602761" style="zoom:50%;" />

使用方法，将业务代码放入（手动定义资源）

![image-20260316150306555](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316150306555.png)

> 实现资源保护，资源的限流、降级等动作即可被sentinel自动实现；

也可以使用注解实现，

![image-20260316150750998](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316150750998.png)

> 实现原理：AOP思想
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316151346210.png" alt="image-20260316151346210" style="zoom:50%;" />
>
> > ![image-20260316151441338](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316151441338.png)![image-20260316151823245](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316151823245.png)

---

### 核心API：Context

什么是Context：

![image-20260316152137703](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316152137703.png)

对应API：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316152908354.png" alt="image-20260316152908354" style="zoom:50%;" />

![image-20260316153133350](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316153133350.png)

> 注册SentinelWeb拦截器（基于SpringMVC拦截器实现）：
>
> ![image-20260316153555749](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316153555749.png)
>
> > 拦截所有来自contorller的请求：
> >
> > ![image-20260316153620560](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260316153620560.png)
> >
> > 
