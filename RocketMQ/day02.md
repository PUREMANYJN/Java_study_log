### SpringBoot整合

**1、搭建Spring项目**

**2、导入rocketmq包**

```java
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.2.2</version> 
</dependency>
```

**3、配置文件添加信息**

```java
rocketmq:
  name-server: localhost:9876
  producer:
    group: demo_producer
```

**4、当自定义类作为传输对象时，需要对该自定义类进行序列化**

生产者：

```java
User lisi = new User("lisi", 18);
rocketTemplate.convertAndSend("myTopic1", lisi);
```

实体类序列化：

```java
@Data
public class User implements Serializable {
    String name;
    int age;

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

消费者：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260307111941996.png" alt="image-20260307111941996" style="zoom: 67%;" />

---

### 发送不同种类消息

**同步消息**

```java
rocketTemplate.syncSend("myTopic1", lisi);
```

**异步消息**

```java
rocketTemplate.asyncSend("myTopic1",lisi,new SendCallback() {
    @Override
    public void onSuccess(SendResult sendResult) {
        System.out.println(sendResult);
    }

    @Override
    public void onException(Throwable throwable) {
        System.out.println(throwable);
    }
},1000);
```

**单向消息**

```java
rocketTemplate.sendOneWay("myTopic1", lisi);
```

**延时消息**

```java
rocketTemplate.syncSend("myTopic1", MessageBuilder.withPayload(lisi).build(), 3000,3);
```

**批量消息**

```java
List<User> users = new ArrayList<>();

User zhangsan = new User("zhangsan", 13);
users.add(zhangsan);
User wanger = new User("wanger", 19);
users.add(wanger);
User wangwu = new User("wangwu", 33);
users.add(wangwu);
rocketTemplate.syncSend("myTopic1", users);
```

**过滤消息**

```java
@RocketMQMessageListener(topic = "myTopic1", consumerGroup = "group1",
        selectorType = SelectorType.SQL92,selectorExpression = "age > 18")
```

**更改消费者模式**

```java
@RocketMQMessageListener(topic = "myTopic1", consumerGroup = "group1",
        selectorType = SelectorType.SQL92,selectorExpression = "age > 18",
        messageModel = MessageModel.BROADCASTING)
```

---

### 消息的特殊处理

**消息错乱**

高并发时大量不属于一个用户的多条消息到达消息服务器，不同的消费者会读到不属于一个用户的消息，导致消息不完整无法正常处理：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260307153652981.png" alt="image-20260307153652981" style="zoom: 67%;" />

> 一个topic中存在三个队列；

为了解决上述问题，需要将同一用户的消息存放到一个队列中，即队列内有序、队列外无序：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260307154149405.png" alt="image-20260307154149405" style="zoom: 67%;" />

**代码实现**

在发送消息时指定消息存放的队列；

1、**生产者**使用对用户id取模方式，确定存放队列号：

```java
for (order order : orders) {
            Message message = new Message("topic11", "tap1", order.toString().getBytes());
            SendResult send = productor.send(message,new MessageQueueSelector() {
                @Override
                public MessageQueue select(List<MessageQueue> list, Message message, Object o) {
                    //获取当前topic中有多少个队列
                    int size = list.size();   
                     //对订单号取模，使得同一个订单的所有消息发送到同一个队列
                    int listId = (int) order.getId()/size;  
                    MessageQueue messageQueue = list.get(listId);   
                    return messageQueue;
                }
            },null);
        }
```

2、**消费者**使用顺序兼容听方式，一个线程只监听一个队列：

```java
simple1.registerMessageListener(new MessageListenerOrderly() {
    @Override
    public ConsumeOrderlyStatus consumeMessage(List<MessageExt> list, ConsumeOrderlyContext consumeOrderlyContext) {
        for(MessageExt list1 : list)
        {
            System.out.println(list1);
            byte[] body = list1.getBody();
            System.out.println(new String(body));
        }
        return null;
    }
});
```

---

### 事务消息

确保消息在传输过程中不被丢失；

![image-20260307173649272](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260307173649272.png)

> 红线为正常事务过程；
>
> 蓝线为事务补偿过程；
>
> 事务消息只与生产者有关，与消费者无关；

**事务消息共有三种状态：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260307174115464.png" alt="image-20260307174115464" style="zoom: 50%;" />

**代码实现**

生产者中，

1、注册事务消息生产者

```java
TransactionMQProducer productor = new TransactionMQProducer("productor");
```

2、设置事务消息监听器

```java
productor.setTransactionListener(new TransactionListener() {
    @Override   //正常事务逻辑
    public LocalTransactionState executeLocalTransaction(Message message, Object o) {
        //将消息保存到mysql中，根据得到的返回值来确定返回什么东西

       // return LocalTransactionState.COMMIT_MESSAGE;  //数据库运行正常时，broker继续执行
        // return LocalTransactionState.ROLLBACK_MESSAGE;  //数据库运行出错时，回滚
         return LocalTransactionState.UNKNOW;    //数据库长时间无返回值，运行事务补偿逻辑
    }

    @Override   //事务补偿逻辑
    public LocalTransactionState checkLocalTransaction(MessageExt messageExt) {
        //到数据库中检查消息是否存储完毕

        return LocalTransactionState.COMMIT_MESSAGE;
        //该过程中再次返回UNKNOW时，需要人工介入；
    }
});
```

3、发送消息

```java
productor.sendMessageInTransaction(message,null);
```



