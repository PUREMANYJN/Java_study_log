### Nacos的服务订阅和拉取机制

查询实例列表接口：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315115507151.png" alt="image-20260315115507151" style="zoom:50%;" />

**服务拉取源码：**

由于负载均衡由ribbon实现，因此查看负载均衡器中的源码：

![image-20260315120240465](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315120240465.png)

> 更新服务列表：![image-20260315120303069](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315120303069.png)
>
> > 获取需要更新的服务列表：![image-20260315120430851](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315120430851.png)
> >
> > >![image-20260315120714873](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315120714873.png)
> > >
> > >>该方法经过多次重载到达一下方法：
> > >>
> > >>![image-20260315145930908](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315145930908.png)
> > >>
> > >>> 根据是否订阅，执行不同的服务拉取逻辑：
> > >>>
> > >>> 默认订阅，缓存中没有立即更新、缓存中有定时更新，
> > >>>
> > >>> ![image-20260315154527824](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315154527824.png)
> > >>>
> > >>> > ①getServicInfo0为以服务名称作为key从本地缓存中获取服务信息；
> > >>>
> > >>> >②立即更新![image-20260315153457227](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315153457227.png)
> > >>> >
> > >>> >>![image-20260315155748005](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315155748005.png)
> > >>> >>
> > >>> >>> 查询服务列表，组织请求参数、发送请求：
> > >>> >>>
> > >>> >>> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315153645663.png" alt="image-20260315153645663" style="zoom:33%;" />
> > >>> >>>
> > >>> >>> ![image-20260315153623965](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315153623965.png)
> > >>> >>>
> > >>> >>> processServiceJson方法：获取到信息之后，如果没有旧信息直接保存信息到内存和磁盘中，如果有旧信息，对比新和旧，将更加新的信息存入；
> > >>> >>
> > >>> >>>发送请求时，使用PushReceiver中的方法传入UDP端口，
> > >>> >>>
> > >>> >>>PushReceiver的构造函数中，初始化udpSocket即套接字，然后使用线程任务执行该类的run方法（同样是定时执行）：
> > >>> >>>
> > >>> >>>![image-20260315160344296](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315160344296.png)![image-20260315160529734](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315160529734.png)
> > >>> >>>
> > >>> >>>run方法中使用套接字与缓冲区关联，创建数据报的包，使用套接字接收数据，然后取出得到的数据并转为字符串，获得的数据报实际上就是服务端返回的变更信息，获取到信息后要向服务端返回ACK：
> > >>> >>>
> > >>> >>>![image-20260315161618642](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315161618642.png)
> > >>>
> > >>> > ③定时更新：![image-20260315151326880](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315151326880.png)
> > >>> >
> > >>> > > UpdateTask的run方法，实现定时更新服务信息：
> > >>> > >
> > >>> > > ![image-20260315151451749](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315151451749.png)![image-20260315151544074](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315151544074.png)

**服务端接收请求：**						

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315163744847.png" alt="image-20260315163744847" style="zoom:33%;" />

![image-20260315164046377](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315164046377.png)

> 处理请求：
>
> ![image-20260315170102891](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315170102891.png)
>
> > 后续逻辑是封装结果并返回；
>
> > ![image-20260315171505855](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315171505855.png)
> >
> > > 大致逻辑：将client存入map![image-20260315171112749](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315171112749.png)
> >
> > 然后就需要有定时通知：
> >
> > ![image-20260315173042749](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315173042749.png)
> >
> > > 主要是处理客户端返回的ACK通知：
> > >
> > > ![image-20260315172228781](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315172228781.png)
> >
> > 当服务变更、心跳失败时，都会触发服务列表的变化，也就会触发该方法：
> >
> > <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315173353587.png" alt="image-20260315173353587" style="zoom:50%;" />
> >
> > ![image-20260315173437226](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315173437226.png)
> >
> > > 此处发布的事件会被自己监听：
> > >
> > > 主要逻辑是利用UDP套接字把服务变化的信息推送出去，
> > >
> > > ![image-20260315174538516](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315174538516.png)![image-20260315175245204](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315175245204.png)
> > >
> > > > ![image-20260315174623959](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315174623959.png)
> > > >
> > > > >最终跳转到拉去服务列表的逻辑中：
> > > > >
> > > > >![image-20260315174829449](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315174829449.png)