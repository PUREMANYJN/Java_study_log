----

### 面试篇

---

### SpringCloud常见组件

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226095848052.png" alt="image-20260226095848052" style="zoom:80%;" />

---

### Nacos服务注册表结构

 **从两方面了解：**

**1、Nacos的分级存储模型**

![image-20260226100932695](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226100932695.png)

**2、Nacos的服务端源码**

创建一个工程，将nacos源码放到工程下，即可看到源码，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226111215561.png" alt="image-20260226111215561" style="zoom:33%;" />

![image-20260226104907573](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226104907573.png)

![image-20260226105028620](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226105028620.png)

两个proto类型文件准换为java类型文件后，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226110141760.png" alt="image-20260226110141760" style="zoom:50%;" />

nacos控制台启动入口，

![image-20260226110528406](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226110528406.png)

通过配置使得nacos采用单机模式运行，

![image-20260314100904732](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314100904732.png)

**3、为了找到注册表结构，需要找到微服务注册的接口**

注册的请求路径（请求类型为POST）：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314101742976.png" alt="image-20260314101742976" style="zoom:50%;" /><img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314102941799.png" alt="image-20260314102941799" style="zoom:33%;" />

> 请求参数中就对应了nacos的分级模型：命名空间-》分组-》服务-》集群-》实例；

其对应的contorller：

![image-20260314102043561](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314102043561.png)

其中的方法就是服务注册方法（POST请求类型的方法）：

①

![image-20260314105907855](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314105907855.png)

> 该方法的任务是获取并解析请求参数；

②

serviceManager所在的类中的serviceMap就是注册表：

![image-20260314103825555](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314103825555.png)

>Service是一个服务，服务下有集群、集群下有实例：
>
>![image-20260314103927110](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314103927110.png)
>
>该Service类中有一个Map：
>
>![image-20260314104217847](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314104217847.png)
>
>> 该Map的key是集群名称，Value就是集群本身：
>>
>> ![image-20260314104153404](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314104153404.png)
>>
>> 在Cluster类中有两个Set集合，其中保存的就是Instance对象（两个集合，一个存放临时实例、一个存放永久实例）：
>>
>> ![image-20260314104359350](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314104359350.png)

**总结：**

![image-20260314104736469](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314104736469.png)

![image-20260314104936384](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314104936384.png)

---

### Nacos如何支撑数十万服务注册压力

**serviceManager**中的注册实例方法：

![image-20260314120500427](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314120500427.png) 

①

![image-20260314110417325](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314110417325.png)

> ![image-20260314110808006](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314110808006.png)![image-20260314111742866](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314111742866.png)
>
> >将创建好的服务放入Map中：
>>
> >![image-20260314111501139](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314111501139.png)

②优化服务注册性能的关键

![image-20260314113740466](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314113740466.png)

> 最耗时的就是更新、同步注册表操作：
>
> ![image-20260314114329630](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314114329630.png)
>
> > 使用key，判断是否是临时实例，从而选择不同的一致性协议：
> >
> > ![image-20260314114706070](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314114706070.png)
>
> >![image-20260314114858623](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314114858623.png)
> >
> >>![image-20260314151121303](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314151121303.png)
> >>
> >>> 异步执行同步操作；
> >
> >> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314115231459.png" alt="image-20260314115231459" style="zoom:50%;" />
> >>
> >> > ![image-20260314115542065](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314115542065.png)
> >> >
> >> > **放入阻塞队列**的目的就是为了性能优化；
> >>
> >> > onPut方法所在类下，有一个初始化方法，
> >> >
> >> > ![image-20260314115907044](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314115907044.png)
> >> >
> >> > 即notifier的run方法被执行，专门用来从阻塞队列中获取任务，
> >> >
> >> > ![image-20260314120209512](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314120209512.png)
> >> >
> >> > > 该方法不是盲等，仅**当阻塞队列中有消息时才运行**；

**总结：**

![image-20260314152238825](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314152238825.png)

---

### Nacos如何避免并发读写冲突

读写注册表时，出现冲突；

要想知道如何读写注册表的话，必须探究notifier的run方法，也就是处理阻塞队列中任务的业务：

![image-20260314153123932](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314153123932.png)

> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314155015054.png" alt="image-20260314155015054" style="zoom: 50%;" />![image-20260314155607013](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314155607013.png)
>
> >![image-20260314162656191](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314162656191.png)
>>
> >> updateIPs方法执行逻辑：
> >>
> >> ![image-20260314163059382](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314163059382.png)
> >>
> >> ![image-20260314162945376](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314162945376.png)
> >>
> >> ![image-20260314163830739](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314163830739.png)
> >>
> >> > 该updateIps方法：先到旧的实例列表、传入的ips中有新的实例有要更新的实例需要从中找出要更新的实例、记录日志（包括健康状态）、用新实例列表直接覆盖Cluster中的旧实例列表；
> >
> >> 实例列表（第二个实参）的来源：
> >>
> >> ![image-20260314160144957](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314160144957.png)
> >>
> >> > ![image-20260314160208787](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314160208787.png)
> >> >
> >> > > 形参ips就是要新增的实例列表；
> >> > >
> >> > > ![image-20260314160607511](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314160607511.png)![image-20260314161821003](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314161821003.png)![image-20260314162153574](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314162153574.png)![image-20260314162228310](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314162228310.png)
> >> > >
> >> > > > 将本地和远端的列表做合并：
> >> > >>
> >> > > > ![image-20260314161416831](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314161416831.png)

**总结：**

![image-20260314164910379](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314164910379.png)

---

### Nacos与Eureka的区别

主要不同点：**服务心跳检测**、**服务发现**；

Nacos**客户端源码**：

**客户端如何完成服务注册：**

![image-20260314171320135](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314171320135.png)

配置类的两个关键bean：

![image-20260314171351367](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314171351367.png)

![image-20260314171647348](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314171647348.png)

> 用于自动服务注册；
>
> 该类集成了**AbstractAutoServiceRegistration**：
>
> ![image-20260314171831617](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314171831617.png)
>
> > ![image-20260314171857146](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314171857146.png)
>
> 重写了该接口中的方法：
>
> ![image-20260314172137622](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314172137622.png)
>
> >主要用于绑定服务端口；
> >
> >![image-20260314172226489](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314172226489.png)
> >
> >> 微服务注册方法：
> >
> >> ![image-20260314174217373](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314174217373.png)
> >
> >> > namingService用于获取nacos服务注册发现的接口，获取到的信息有nacos集群信息、端口等信息；
> >> >
> >> > 封装实例对象；
> >> >
> >> > 注册实例对象：
> >> >
> >> > ![image-20260314174149162](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314174149162.png)
> >> >
> >> > > **心跳（临时实例需要）：**
> >> > >
> >> > > beatInfo为构建的一些心跳信息，例如心跳频率；
> >> > >
> >> > > ![image-20260314175434308](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314175434308.png)
> >> > >
> >> > > > ![image-20260315101230813](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315101230813.png)
> >> > > >
> >> > > > > BeatTask是一个runnable方法，因此心跳是由它的run方法发出的：
> >> > > > >
> >> > > > > ![image-20260315101509387](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315101509387.png)
> >> > > > >
> >> > > > > >![image-20260315101544128](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315101544128.png)
> >> > > > > >
> >> > > > > >> 向该路径发送请求，即可将心跳信息发送到服务端：
> >> > > > > >>
> >> > > > > >> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315101641366.png" alt="image-20260315101641366" style="zoom:33%;" />
> >> > > > > >>
> >> > > > > >> > 服务端对接收到达心跳信息进行解析，获取集群名称、端口号、ip地址等：
> >> > > > > >> >
> >> > > > > >> > ![image-20260315102048207](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315102048207.png)![image-20260315102315519](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315102315519.png)
> >> > > > > >> >
> >> > > > > >> > > 后续逻辑：判断发现心跳实例不存在，则要重新注册；
> >> > > > > >> >
> >> > > > > >> > ![image-20260315102759621](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315102759621.png)
> >> > > > > >> >
> >> > > > > >> > > 如果存在，从注册表中取出服务，使用服务异步处理服务中实例的心跳：
> >> > > > > >> > >
> >> > > > > >> > > ![image-20260315103722292](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315103722292.png)
> >> > > > > >> > >
> >> > > > > >> > > > ClientBeatProcessor是一个Runnable方法，找到它的run方法：
> >> > > > > >> > > >
> >> > > > > >> > > > ![image-20260315103856052](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315103856052.png)![image-20260315104105280](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315104105280.png)
> >> > > > > >> > > >
> >> > > > > >> > > > > 遍历获取到的实例列表，判断出心跳信息属于哪个实例，找到之后**更新最后一次心跳时间**，健康状态变为true，发布服务状态变更时间；
> >> >
> >> > > **服务注册：**
> >> > >
> >> > > ![image-20260314174312237](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260314174312237.png)
> >> > >
> >> > > > 主要进行信息组装并发送请求，组装完成后，就是服务注册接口需要的信息；

**何时将心跳不正常的实例剔除：**

服务注册逻辑中，创建空服务时，需要初始化，初始化中包含初始化健康检测：

![image-20260315105321271](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315105321271.png)

>![image-20260315105419678](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315105419678.png)
>
>> scheduleCheck就是一个线程池，用于执行心跳检测业务：![image-20260315105624977](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315105624977.png)
>>
>> >ClientBeatCheckTask是一个Runnable方法，
>> >
>> >![image-20260315110655367](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315110655367.png)![image-20260315110956535](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315110956535.png)
>> >
>> >> 遍历实例时，判断实例的最后一次心跳时间距离现在时间间隔，如果超过指定时长，修改实例的健康状态或删除实例；
>> >>
>> >> 删除实例的方式是通过发送http请求实现；

**永久实例的健康监测：**

![image-20260315111820588](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315111820588.png)

> 红线上的函数是对集群的初始化，
>
> <img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315111944492.png" alt="image-20260315111944492" style="zoom:50%;" />
>
> > 使用定时任务执行checkTask任务，HealthCheckTask的run方法：
> >
> > ![image-20260315112459593](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315112459593.png)
> >
> > > ![image-20260315113155347](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315113155347.png)
> > >
> > > > 将当前任务放入阻塞队列；
> > > >
> > > > ![image-20260315113316707](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315113316707.png)
> > > >
> > > > > Processor的run方法中用方法处理阻塞队列中的任务：
> > > > >
> > > > > ![image-20260315114545090](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315114545090.png)
> > > > >
> > > > > > TaskProcessor是一个Callable方法，找到它的call方法：
> > > > > >
> > > > > > 从beat中取出实例信息，使用socketChannel建立连接，每个一段时间向实例的ip地址发送请求，确认实例的健康状态，
> > > > > >
> > > > > > ![image-20260315114653211](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315114653211.png)![image-20260315114844982](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315114844982.png)![image-20260315115002248](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315115002248.png)

**总结：**

![image-20260315115229095](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260315115229095.png)
