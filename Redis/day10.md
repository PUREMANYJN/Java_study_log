###                                                                 Redis底层数据结构

---

### 动态字符串SDS

C语言字符串存在问题：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213100957402.png" alt="image-20251213100957402" style="zoom:50%;" />

redis提供动态字符串SDS（是一个结构体，使用c语言实现）：

![image-20251213101914499](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213101914499.png)

> flags根据需要存储字符串长度设置；

**SDS具有动态扩容能力：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213102718689.png" alt="image-20251213102718689" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213102835717.png" alt="image-20251213102835717" style="zoom:50%;" />

---

### **IntSet**

set集合的一种实现方式，长度可变、有序；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213103548178.png" alt="image-20251213103548178" style="zoom:50%;" />

> intset中的所有整数按照升序（基于二分查找）保存在数组contents中；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217201625913.png" alt="image-20251217201625913" style="zoom: 67%;" />

当在数组中添加超出指定编码类型的数据时，编码类型会自动升级到合适大小：

![image-20251213105140273](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213105140273.png)

---

### **Dict**

redis中键与值的映射关系通过Dict实现；

三部分组成：哈希表（DictHashTable）、哈希结点（DictEntry）、字典（Dict）

![image-20251213113454217](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213113454217.png)

![image-20251213122015810](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213122015810.png)

> 将根据key计算出来的hash值与sizemask做与运算，即可得到元素应该存储到哪个索引位置，比取模运算更高效；
>
> **table，
>
> - 第一个`*`：表示`table`是一个指针，指向的是 “桶数组” 的起始地址；
> - 第二个`*`：表示数组里的每个元素是`dictEntry`类型的指针（即指向哈希表节点的指针）。

![image-20251213122927090](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213122927090.png)

![image-20251213123057516](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251213123057516.png)

**Dict扩容：**

![image-20251215112552779](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215112552779.png)

![image-20251215112605041](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215112605041.png)

> 扩容会占用cpu资源，因此当服务器中有后台进程时尽量不进行扩容；

**Dict收缩：**负载因子小于0.1时，会对哈希表进行收缩；

**rehash：**![image-20251215115134357](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215115134357.png)

![image-20251215115153523](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215115153523.png)

> 哈希表的容量（通常采用**2 的整数次幂（2ⁿ）**，因为能通过位运算快速实现哈希取模，提升效率；
>
> 扩容，eg：used=5，新size=8；

事实上，当dict中存在大量数据时，一次性rehash会导致主线程阻塞，因此Dict中的rehash时分多次、渐进式完成的，又称渐进式rehash，![image-20251215120752505](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215120752505.png)

> 导致数据可能在ht[0]中，也有可能在ht[1]中，不会同时存在在两个中；
>
> ![image-20251215121755090](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215121755090.png)

---

### **ZipList**

特殊的双端列表，可以在任意一端进行压入/弹出操作，并且时间复杂度啊O(1)（列表结点间不通过指针连接，通过记录的上一结点和本结点长度来寻址）；

![image-20251215123012475](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215123012475.png)

> zlbytes、zltail、zllen都采用小端字节方式表示，即低位在前：
>
> ![image-20251216111359362](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216111359362.png)

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251215123030369.png" alt="image-20251215123030369" style="zoom:50%;" />

**entry中存储的数据格式：**

![image-20251216104304096](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216104304096.png)

**encoding编码含义：**

![image-20251216105539243](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216105539243.png)

> 前两位标识字符串的长度范围，其余字节标识字符串具体大小；

![image-20251216111434360](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216111434360.png)

**连锁更新问题（小概率）：**

当多个连续的大小为250~253字节的entry时，所有这些entry记录上一个结点大小后，原entry空间会不足，需要扩展，产生多次空间扩展操作，称为**连锁更新**；

---

### QuickList

ZipList虽然节省内存，但是其申请内存必须是连续空间，为了存储更多数据创建多个ZipList会不方便管理和查找；

QuickList是一个双端链表，每一个结点都是一个ZipList；（**将链表与Ziplist的优点结合**）

![image-20251216120030079](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216120030079.png)

**设置：**

1、限制entry数量

![image-20251216120220254](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216120220254.png)

2、压缩ZipList

![image-20251216120732799](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216120732799.png)

**数据结构：**

![image-20251216121223861](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216121223861.png)

![image-20251216121309792](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216121309792.png)

---

 ### SkipList（跳表）

是链表，但与传统链表相比有差异：

1、元素按照升序排列存储

2、一个结点可能包含多个指针，指针跨度不同

![image-20251216122431874](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216122431874.png)

**数据结构：**

![image-20251216123426342](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216123426342.png)

> 结点score值相同则按照ele排序；
>
> 索引层数1~32；
>
> 层级越高，跨度越大；

![image-20251216123351345](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251216123351345.png)

---

### RedisObject

Redis中的任意数据类型的键和值都会被封装为一个RedisObject，也叫Redis对象：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217190300844.png" alt="image-20251217190300844" style="zoom: 50%;" />

> type：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217190438605.png" alt="image-20251217190438605" style="zoom: 50%;" />
>
> encoding：标识底层编码方式，共有11种，占4bit位；
>
> lru:LRU_BITS：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217190638625.png" alt="image-20251217190638625" style="zoom: 67%;" />
>
> refcount：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217190718925.png" alt="image-20251217190718925" style="zoom:67%;" />
>
> *ptr：指向数据存储的空间；

**11种不同数据类型：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217191016878.png" alt="image-20251217191016878" style="zoom: 50%;" />

**数据类型对应的不同编码方式：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217191117736.png" alt="image-20251217191117736" style="zoom:50%;" />

---

### String

**三种编码方式：**

1、基本编码方式是**RAW**，基于简单动态字符串（SDS）实现，存储上限位512mb；

![image-20251217191403520](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217191403520.png)

2、如果SDS长度小于44字节（推荐），会采用**EMBSTR编码**，RedisObject会和SDS使用一段连续空间，效率更高：

![image-20251217191609369](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217191609369.png)

> sds小于44字节，加上redisObject的16字节以及sds头信息4字节，刚好64字节，redis底层的内存分配算法中64字节刚好是一个分片大小，可以避免产生内存碎片；

3、如果存储的字符串是整数值，并且大小在LNOG_MAX范围内，会采用**INT编码**，直接将数据保存在RedisObject的ptr指针位置，不需要SDS；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217192726609.png" alt="image-20251217192726609" style="zoom:50%;" />

---

### List

可以从首、尾操作列表中的元素；

底层使用QuickList实现List：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217194143101.png" alt="image-20251217194143101" style="zoom: 33%;" />

> 头插和尾插都使用同一个函数实现；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217194313112.png" alt="image-20251217194313112" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217194322882.png" alt="image-20251217194322882" style="zoom: 50%;" />

> 第一个参数：redis客户端与服务器建立连接后，会封装出一个对象，对象中包含要执行的命令（在数组argv中，argc为数组argv的大小）；
>
> 第二个参数：插入队列的位置标识；
>
> 第三个参数：标识没有指定队列时是否新建队列；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217195225312.png" alt="image-20251217195225312" style="zoom:67%;" />

> 返回的是封装成RedisObject类型的对象；

**最终数据结构：**

![image-20251217195713046](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217195713046.png)

---

### Set

需要频繁判断元素是否存在；

![image-20251217200509947](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217200509947.png)

因此每次向Set中添加值时，都会判断值是否为整数，从而**动态调整编码**方式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217200903542.png" alt="image-20251217200903542" style="zoom:67%;" />

> 第一个参数为RedisObject对象；

![image-20251217201657843](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251217201657843.png)

---

### ZSet

需要**键值存储、键必须唯一、可排序**；

**方式一：**底层使用**SkipList和HT(Dict)**两种数据结构实现：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218103128718.png" alt="image-20251218103128718" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218103150382.png" alt="image-20251218103150382" style="zoom: 67%;" />

![image-20251218103646036](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218103646036.png)

> 跳表可以实现排序，字典可以快速查找，二者互补；
>
> dictEntry中的key和val对应存储menber和score；
>
> 缺点：内存占用高，一份数据存储两次；

**方式二：**元素数量不多时，采用**ZipList结构**存储，同时需要满足两个条件：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218104900824.png" alt="image-20251218104900824" style="zoom: 50%;" />

> ZipList结构本身不提供键值存储、排序、键查找，只能通过业务逻辑实现：
>
> ![image-20251218110745699](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218110745699.png)

在**创建ZSet集合时**，确定使用的编码方式：

![image-20251218105458254](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218105458254.png)

在每次添加元素时，都会判断是否满足两个条件，动态调整编码方式：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218110233298.png" alt="image-20251218110233298" style="zoom: 67%;" />

---

### Hash

与ZSet非常类似：键值存储、根据键获取值、键必须唯一；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218111551542.png" alt="image-20251218111551542" style="zoom:50%;" />

因此，采用的底层结构与ZSet一致，只需要将SkipList去掉；

方式一：默认采用**ZipList**结构， 相邻的两个entry分别保存field和value：

![image-20251218112105762](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218112105762.png)

方式二：数据量较大时，编码方式采用**Dict**：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218112206475.png" alt="image-20251218112206475" style="zoom:50%;" />

![image-20251218112350554](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218112350554.png)

![image-20251218113737951](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218113737951.png)

> `dbAdd(c->db, key, o)`：将新创建的哈希对象 `o`，与 `key` 关联后添加到数据库中；

转换编码类型：<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218114649153.png" alt="image-20251218114649153" style="zoom: 67%;" />

> `sdsEncodedObject(argv[i])`：判断参数是否是`sds`编码，在不是sds编码的情况下大概率数据为整数，不需要进行长度校验，因为整数存储空间较小；

插入元素：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20251218120358681.png" alt="image-20251218120358681" style="zoom: 67%;" />

> 先判断robj对象指向的ZipList是否为空，为空直接插入，不为空，找到已有field，将其value替换为新的；
>
> 定义`zl`指向当前 Hash 的`ziplist`结构；`fpstr`用于定位`field`在 ziplist 中的位置，`vpstr`定位对应的`value`；

