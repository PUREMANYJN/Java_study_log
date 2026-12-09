###                                                                              Seata四种模式实践

---

### AT模式

弥补XA模型中资源锁定周期过长缺陷；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260221112559888.png" alt="image-20260221112559888" style="zoom:200%;" />

> 利用数据快照实现数据回滚；
>
> 实现最终一致，不是强一致，因为从分支事务提交 → 全局回滚完成前，其他事务能读到 “中间状态” 的数据，之后又被回滚恢复；
>
> **强一致性**：事务执行期间，中间状态对其他事务**完全不可见**，要么所有分支事务全部成功提交，要么全部回滚，数据在事务结束后瞬间达到一致，不存在 “短暂不一致” 的窗口；
>
> **最终一致性**：允许事务执行过程中存在**短暂的中间状态不一致**（其他事务可能读到未提交的中间数据），但通过补偿机制（如回滚），最终所有数据会恢复到一致状态；

**AT模式的脏读问题：**

![image-20260221113354706](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260221113354706.png)

> 事务1在回滚时，根据自己的快照恢复数据，事务2对数据库的更新丢失；

解决：写隔离，

![image-20260222101336783](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222101336783.png)

> 与XA模式的区别：全局锁的力度小于数据库锁，全局锁锁上的时候，表中的无关字段可以被其他事务访问；数据库锁锁的是整个表；

新问题：Seata没有管理的事务无需获取全局锁也可以修改数据库表，导致丢失更新，

![image-20260222103646724](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222103646724.png)

> 在使用快照恢复数据前，使用更新后快照与当前数据库中数据进行对比，如果一致则继续恢复，否则记录异常、人工介入；

![image-20260222104406573](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222104406573.png)

**实现AT模式：**

1、数据库中建立存储全局锁的表

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222104704860.png" alt="image-20260222104704860" style="zoom:50%;" />

2、在所有的微服务的配置文件中修改模式为AT

![image-20260222104934544](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222104934544.png)

3、重启服务

---

### TCC模式

通过人工编码实现数据恢复，需要实现三个方法：

![image-20260222111623311](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222111623311.png)

**应用实例：**![image-20260222111912136](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222111912136.png)

**模式原理：**

![image-20260222154751850](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222154751850.png)

**优缺点：**![image-20260222155020846](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222155020846.png)

> 幂等：指：**对同一个操作执行多次，最终效果和只执行一次完全一致，不会产生重复的副作用**；
>
> TCC 的 `Confirm`（确认提交）和 `Cancel`（取消回滚）方法，**可能因为网络波动、超时重试等原因被重复调用**：
>
> - 比如 TC 发送了 `Confirm` 指令，但微服务没及时响应，TC 会认为指令失败，重新发送 `Confirm`，导致同一个事务的 `Confirm` 被执行多次；

**应用需求：**

不是所有的业务都适合使用TCC实现分布式事务，有以下需求时，使用TCC：

![image-20260222155637174](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222155637174.png)

> **空回滚**：当某分支事务的**try阶段阻塞**时，可能导致全局事务超时而触发二阶段的cancel操作。在未执行try操作时先执行了cancel操作，这时cancel不能做回滚，就是空回滚。
>
> ![image-20260222160028199](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222160028199.png)
>
> **业务悬挂**：空回滚后，阻塞消失，继续执行try，但是空回滚后，全局事务已经结束，TC 不会再向该分支发送 `Confirm` 或 `Cancel` 指令，`Try`执行并锁定了资源，所以因该阻止空回滚后的try操作；
>
> ![image-20260222160419001](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222160419001.png)

**实现空回滚、防止业务悬挂：**

在数据库中添加一张表，记录当前事务id和执行状态，

![image-20260222161804948](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222161804948.png)

**代码实现（在接口中基于注解来声明）：**

1、编写接口类

基础的 TCC 模板接口，

![image-20260222162209594](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222162209594.png)

> **`@LocalTCC`**：标记该接口为一个 TCC 资源；
>
> prepare为try的方法名，可以自定义；
>
> 接口名称可以自定义；

针对账户余额扣减业务的具体 TCC 接口实现，

![image-20260222163627760](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222163627760.png)

> **`@BusinessActionContextParameter`**：将 Try 阶段的参数注入到 `BusinessActionContext` 中，以便在 Confirm/Cancel 阶段获取这些参数；
>
> BusinessActionContext ctx中包含的内容可分为两类：**框架自动填充的元信息** （全局事务 ID、分支事务 ID等）和 **手动注入的业务参数**（ Try 阶段通过 `@BusinessActionContextParameter` 注解主动注入的）；

2、为新增的数据库表定义实体类

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222163541841.png" alt="image-20260222163541841" style="zoom:50%;" />

3、建立TCC接口实现类，其中编写三个方法

![image-20260222163911016](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222163911016.png)

①try![image-20260222164825454](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222164825454.png)

添加避免业务悬挂逻辑：

![image-20260222171551149](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222171551149.png)

②confirm

![image-20260222164906515](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222164906515.png)

> **冻结记录是辅助控制数据**：用于追踪分布式事务的状态。Confirm 阶段的任务就是 “清理控制信息”，确保资源释放，而不是在该阶段将数据库中的金额扣减；

③cancel![image-20260222170159894](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222170159894.png)

添加回滚判断逻辑（即当freeze对应记录为空时，更新freeze数据库表为默认状态）：

![image-20260222172315341](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222172315341.png)

> cancel会在业务超时时被调用，为了避免cancel被重复调用，需要添加一个判断保证幂等性：
> ![image-20260222172253867](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260222172253867.png)

---

### Saga模式

![image-20260223100559674](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223100559674.png)

![image-20260223100811970](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223100811970.png)

---

### 高可用

TC服务作为Seata的核心服务，要保证高可用和异地容灾；

TC异地多机房容灾架构：

![image-20260223101725529](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223101725529.png)

> 业务可以动态切换使用TC集群；
>
> Nacos 是 Seata 客户端（微服务）和 TC 服务端之间的**桥梁**，负责定义连接规则，Seata 客户端（微服务）通过 Nacos 发现 TC 服务；

**实际搭建：**

1、搭建多个seata服务

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223103825410.png" alt="image-20260223103825410" style="zoom:50%;" />

在配置文件中修改配置名称，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223103904362.png" alt="image-20260223103904362" style="zoom:50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223103951444.png" alt="image-20260223103951444" style="zoom: 50%;" />

2、启动配置好的seata服务

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223104244723.png" alt="image-20260223104244723" style="zoom:50%;" />

![image-20260223104301739](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223104301739.png)

3、在nacos控制台新建配置文件，将事务组映射配置到nacos上，使微服务可以动态切换seata服务集群

![image-20260223105551940](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223105551940.png)

4、在微服务中读取nacos配置

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223110214795.png" alt="image-20260223110214795" style="zoom: 50%;" />

5、重启微服务

6、在nacos控制台上编辑配置文件即可动态切换TC集群

![image-20260223110716107](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260223110716107.png)

