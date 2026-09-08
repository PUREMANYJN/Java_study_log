### 点赞排行榜功能实现

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251120112052501.png" alt="image-20251120112052501" style="zoom: 50%;" />

1、将存储格式换为Zset，可以使用score值进行记录排序

2、添加方法用于排序用户

3、在方法中获取到Zset中的前五名用户

4、将获取到达数据转换为UserDto返回

---

### 求共同关注

1、实现主页接口

2、改造关注功能，在改动数据库同时，将关注消息存入redis

3、新建方法求两个用户的关注交集，对redis中存储的信息做交集运算

4、对结果进行数据类型转换

---

### Feed流产品

**信息分发的核心载体**—— 用户打开产品后，无需主动搜索，就能看到系统推送的、符合自身兴趣或关系链的内容流，像 “刷不完的动态墙”；

两种常见模式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251124150030430.png" alt="image-20251124150030430" style="zoom: 50%;" />

**Timeline模式有三种实现方案：**

1、拉模式：也叫读扩散，关注者读取消息时，临时从发件箱中拉取出消息；（延迟较高）![image-20251124150542663](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251124150542663.png)

2、推模式：也叫写扩散，被关注者发送消息时，会给每个关注者的收件箱发送消息，关注者查看消息时，直接从自己的收件箱读取即可；（延迟低，但是当粉丝数过多时，消息存储量大）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251124151120899.png" alt="image-20251124151120899" style="zoom:50%;" />

3、推拉结合模式：

粉丝量大的博主，对活跃粉丝使用推模式，对普通粉丝使用拉模式；粉丝量少的博主对所有粉丝使用拉模式；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251124152022511.png" alt="image-20251124152022511" style="zoom:50%;" />

**Feed流滚动分页：**

问题：Feed流不断更新，数据角标也变化，不能采用传统的分页模式；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251124153219887.png" alt="image-20251124153219887" style="zoom:67%;" />

> 需要使用sortedSet数据结构（能够按照score值进行记录排序）实现滚动分页；

**按照score值进行记录排序：**

<img src="file:///C:/Users/y/AppData/Roaming/Typora/typora-user-images/image-20251124165625113.png?lastModify=1763975339" alt="image-20251124165625113" style="zoom: 67%;" /> 

图中，1000和0分别指的是最大和最小的score值，0和3分别指的是是否偏移和查询记录数；

偏移量：指的是从最大值开始的第几个元素查询；

最大score值设置逻辑：第一次分页，设置为当前时间戳（不重要，无限大即可）；不是第一次，设置为上次查询score值的最小值（时间戳）；

查询记录数：与前端一致；

**可能问题：**score值出现同样值，导致重复查询；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251124170438639.png" alt="image-20251124170438639" style="zoom:50%;" />

解决，上次查询的最小值有几个重复，则将偏移值设置为几；

---

### GEO数据结构

该数据结构可以存储地理坐标信息，允许根据经纬度检索数据；

常见命令：

![image-20251125122232766](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251125122232766.png)

---

### BitMap用法

**问题：**使用数据库表记录用户签到，会导致内存占用过大且数据库压力大；

**解决方法：**![image-20251127122302714](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251127122302714.png)

**BitMap用法：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251127122411629.png" alt="image-20251127122411629" style="zoom: 50%;" />

~~~java
BITFIELD bm1 GET u2 0    //从0开始获取2位，带符号，输出十进制
BITPOS bm1 0  2 6  //查第一个0的位置，查找范围从2开始到6结束
~~~

---

### HyperLogLog

UV：独立访客记录，一个人一天多次访问一个网站，仅记录一次浏览数；

PV：页面访问量，用户每访问一次，网站浏览数加一；

**HLL：**是一种概率算法，用于确定非常大的集合的基数，而不需要存储其所有值；

![image-20251128120237608](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251128120237608.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251128120500500.png" alt="image-20251128120500500" style="zoom:50%;" />

> PFADD存储，PFCOUNT基于概率统计数量（不统计重复元素），PFMERGE将两个容器融合在一起；

eg：用户访问时，使用PFADD存储用户id，使用PFCOUNT即可得到总的用户访问数量；
