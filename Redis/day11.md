###                                                                                                                                **Redis网络模型**

---

### 用户空间和内核空间

![image-20251218122752239](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218122752239.png)

> **进程的寻址空间（通常称为 “虚拟地址空间”）是操作系统为每个进程分配的「独立、连续的虚拟内存范围」，进程通过这个范围的地址来访问内存，实际由操作系统映射到物理内存（或磁盘）**

**为了提高IO效率，会在用户空间和内核空间都加入缓冲区：**用户空间

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218123423851.png" alt="image-20251218123423851" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218123501428.png" alt="image-20251218123501428" style="zoom:50%;" />

> 限制效率的两个点：**等待时间**、**数据缓冲区的数据拷贝**；

---

### 阻塞IO

两个阶段（内核获取数据、内核将数据拷贝到用户空间）都阻塞等待：

![image-20251218153101435](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218153101435.png)

---

### 非阻塞IO

等待数据不阻塞、数据拷贝时阻塞：

![image-20251218153511506](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218153511506.png)

> 由于用户应用反复向内核请求数据，导致cpu负担提升，有时可能并不如阻塞IO；

---

### IO多路复用

**提高效率方法：**

1、增加线程，用于获取磁盘中数据；

2、当某个请求需要的数据准备好后，就可以优先开始拷贝；

**用户进程如何知道内核中数据是否就绪：**

文件描述符，FD，一个从0开始递增的无符号整数，用来关联Linux中的一个文件；（Linux中一切皆文件）；

IO多路复用：利用单个线程专门监听多个FD，当某个FD可读或可写时获得通知，避免无效等待；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218160653848.png" alt="image-20251218160653848" style="zoom: 67%;" />

> 监听的方式有多种实现：select、poll、epoll；
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218161407385.png" alt="image-20251218161407385" style="zoom:50%;" />

​                                                                                     **<u>IO多路复用方式</u>**

**1、Select：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218163118131.png" alt="image-20251218163118131" style="zoom: 67%;" />

> **select函数需要对fd_set进行填充，然后等待FD就绪；**

示范图：

1、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218163522901.png" alt="image-20251218163522901" style="zoom: 67%;" />

> 低位在右；

2、<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218163712097.png" alt="image-20251218163712097" style="zoom: 67%;" />

> 由于不确定具体是哪一个FD的数据就绪，用户空间在获取到拷贝来的fd_set后，需要对其从头遍历，导致性能较差；
>
> 监听的fd数量不能超过1024（被数组限制）；
>
> 需要对fd_set进行多次拷贝；

**2、Poll：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218165211869.png" alt="image-20251218165211869" style="zoom: 67%;" />

> **poll函数需要对pollfd进行填充，然后等待FD就绪；**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218165436304.png" alt="image-20251218165436304" style="zoom: 67%;" />

> 依然没有解决Select模式中存在的问题；
>
> 相比较于Select的改进：pollfd采用链表，理论上监听的fd数量没有上限；同时，监听fd过多后，性能会下降；

**3、epoll：**

共三个函数；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218172322363.png" alt="image-20251218172322363" style="zoom: 67%;" />

> 一个句柄epfd对应一个eventpoll对象；	
>
> 2、添加FD到内核中做监听，为每个要监听的FD都添加一个callback函数，该函数会在FD就绪时自动触发，将对应的FD添加到list_head中；
>
> 3、等待FD就绪；

 <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218172735551.png" alt="image-20251218172735551" style="zoom:67%;" />

> list_head中数据会在应用程序调用epoll_wait时，拷贝到用户空间中；

优势：

1、将FD添加到内核中的操作仅需执行一次，后续仅需使用epoll_wait等待FD就绪，不需要重复将FD拷贝到内核空间（因为select每次调用都要将整个`fd_set`从用户态拷贝到内核态）；

2、FD数量大大提升且不影响性能（使用红黑树存储）；

3、仅会返回就绪FD而不是所有FD；

**事件通知机制：**	

当FD有数据可读时，调用epoll_wait就可以得到通知，通知模式分为两种：

![image-20251219141911016](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251219141911016.png)

当有FD就绪时，就绪列表会被拷贝到用户空间中，同时list_head会被清空；

为了确保就绪FD中数据被读干净，可以采用以下方式：

1、LT模式下，会将没有被处理完成的FD再次添加到list_head中；

2、ET模式下，也可以手动调用epoll_ctl将FD添加到list_head中；

3、ET模式下，获取到FD后，循环获取其中数据，直到FD中数据被读完（不能使用阻塞IO，因为当FD中数据被循环读完后，会陷入阻塞）；

> LT模式的缺点：
>
> 1、重复通知会增加性能负担、出现；
>
> 2、惊群现象：一个FD就绪，所有的监听FD的进程都会被唤醒；

**基于epoll模式的web服务基本流程图：**

![image-20251220112004419](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220112004419.png)

> 判断ssfd是否可读时，如果“是”，说明有新的客户端连接，则需要将新FD添加到红黑树中；如果是“否”，将就绪的FD中的数据读取即可；
>
> serverSocket：绑定服务端指定的端口，监听客户端发起的连接请求，是客户端与服务端建立通信的 “对接端点”， ssfd 注册到 epoll 实例中监听 —— 当有客户端发起连接时，ssfd 会触发 “可读事件”，让`epoll_wait`感知到连接请求，进而通过`accept()`接收客户端连接、生成通信用的客户端 socket FD；

---

### 信号驱动IO

与内核建立SIGIO信号关联并设置回调，当内核中有FD就绪时，会发出SIGIO信号通知用户，期间用户应用可以执行其它业务，无需阻塞等待；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220112726856.png" alt="image-20251220112726856" style="zoom: 67%;" />

>缺点：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220113145646.png" alt="image-20251220113145646" style="zoom:50%;" />

---

### 异步IO

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220113708227.png" alt="image-20251220113708227" style="zoom:50%;" />

缺点：在高并发情况下，会导致内核中积累过多业务；

---

### Redis网络模型

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220114803893.png" alt="image-20251220114803893" style="zoom: 50%;" />

**redis选择单线程的原因：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220114941320.png" alt="image-20251220114941320" style="zoom: 50%;" />

> 上下文切换：CPU 同一时间只能执行**一个线程 / 进程**的指令，但操作系统要 “假装” 同时运行多个任务，就需要**频繁切换 CPU 的执行对象**。

Redis通过IO多路复用来提高网络性能，并且支持各种不同的多路复用实现，将这些实现进行封装，提供**统一高性能事件库API库**：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220115611275.png" alt="image-20251220115611275" style="zoom:50%;" />

**Redis单线程网络模型整个流程：**

1、初始化服务

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220130241130.png" alt="image-20251220130241130" style="zoom:67%;" />

> initServer中的函数对应上图片《基于epoll模式的web服务基本流程图》中的**创建实例**、**创建serverSocket**，**createSocketAcceptHandler**函数用于设置对serverSocket事件就绪（事件就绪指的是，有客户端向该 serverSocket 绑定的端口发起了 TCP 连接请求（三次握手的 SYN 包到达），此时 serverSocket 具备了可处理（accept）这个连接请求的条件）后的处理器，对应图中<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220130940213.png" alt="image-20251220130940213" style="zoom:50%;" />；
>
> 调用epoll_wait函数时，如果没有FD就绪，则线程会sleep，函数**aeSetBeforeSleepProc**用于规定线程sleep前的操作；

2、开始监听事件循环

![image-20251220164053295](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220164053295.png)

> `aeProcessEvents`函数 —— 事件处理的核心逻辑；

for循环中调用的处理器为初始化时为“socket客户端连进来“本身设定的acceptTcpHandler回调函数及对应逻辑：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220164545034.png" alt="image-20251220164545034" style="zoom: 67%;" />

> 大致逻辑：将socket连接中发送来的命令的FD添加到红黑树中，并为该FD绑定readQueryFromClient读处理器（专门用于处理客户端socket上的读事件）；

**Redis单线程网络模型底层代码总览：**

![image-20251220174345322](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220174345322.png)

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220174600144.png" alt="image-20251220174600144" style="zoom:50%;" />等同于：IO多路复用+事件派发；
>
> 其中命令回复处理器以及请求数据写入、解析reids命令两大部分采用多线程模式；
>
> `aeEventLoop处理已触发的事件` → 调用`beforeSleep`做预处理 / 后台任务 → 调用`aeApiPoll`阻塞等待新事件 → （有事件触发后）回到`aeEventLoop`分发事件；

ReadQueryFromClient读处理器代码及流程图：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220170732564.png" alt="image-20251220170732564" style="zoom: 67%;" />

> 第一个函数：将client中的命令转换、封装；
>
> 第二个函数：将命令执行并返回结果，lookupCommand函数用于寻找对应命令函数；（redis中的命令名称与命令函数的映射关系被封装在一个Dict中，key为命令名称、value为命令函数）；
>
> 第三个函数：将结果输出到缓冲区，封装好客户端并装入队列等待输出；
>
> 代码逻辑图：![image-20251220172637839](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220172637839.png)

beforeSleep函数：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251220172841541.png" alt="image-20251220172841541" style="zoom: 67%;" />

> 使用迭代器将上面对列中处理完毕待输出的客户端输出；
>
> 客户端的输出属于写事件，因此需要为队列中的所有客户端socket都绑定一个写处理器（负责将队列中的内容写回客户端）；
