### 使用MQ的原因

**MQ的优势：**

1、应用解耦

![image-20260226165409217](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226165409217.png)

> 有新的业务需求时，使它监听队列即可，不会影响生产方代码；

2、异步提速

![image-20260226165853567](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226165853567.png)

> 生产者发送消息后可以继续执行后续任务，发送的消息由消费者异步执行；

3、削峰填谷

![image-20260226170348062](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226170348062.png)

**MQ的劣势：**

![image-20260226170621819](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226170621819.png)

---

### RocketMq

![image-20260226173857592](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260226173857592.png)

> Broker就是搭建了RocketMq的服务器；
>
> 命名服务器中注册有生产者、消息服务器、消息消费者的所有ip，并且规定了消息生产者向哪个消息Broker发送消息，规定消息消费者从哪个Broker获取消息；
>
> 消息生产者、Broker、消息消费者向命名服务器汇报健康状态；
>
> 消息根据类别分为不同的主题，同一主题中的消息可以细分类别细分为不同标题；

**安装和启动**

1、进入RocketMq安装包bin目录下，输入cmd进入黑窗口，<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305144247599.png" alt="image-20260305144247599" style="zoom: 50%;" />

2、输入指令start mqnamesrv.cmd启动NameServer，

![image-20260305144517358](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305144517358.png)

3、cmd中继续输入start mqbroker. cmd -n 127. 0. 0. 1:9876 autoCreateTopicEnable=true启动Broker；（nameserver的端口号就是9876）

![image-20260305145149909](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305145149909.png)

4、使用测试工具包测试安装是否生效，tools.cmd org.apache.rocketmq.example.quickstart.Producer

![image-20260305151005110](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305151005110.png)

tools.cmd org.apache.rocketmq.example.quickstart.Consumer

![image-20260305151227659](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305151227659.png)

**简单使用**

创建生产者流程：

```java
//1、注册发送者
DefaultMQProducer simple = new DefaultMQProducer("simple");
//2、设置发向的命名服务器地址
simple.setNamesrvAddr("localhost:9876");
simple.start();
//3、建立消息
Message message = new Message("topic1", "tag", "hello world".getBytes());
//4、发送消息，接收返回数据
SendResult send = simple.send(message);
System.out.println(send);
//5、关闭发送者
simple.shutdown();
```

创建消费者流程：

```java
//1、创建消费者
    DefaultMQPushConsumer consumer = new DefaultMQPushConsumer("consumerGroup");
    //2、设置消费者监听方向
    consumer.setNamesrvAddr("127.0.0.1:9876");
    //3、监听哪个消息队列
    consumer.subscribe("topic1","*");
    //4、创建监听器、编写消费逻辑
    consumer.registerMessageListener(new MessageListenerConcurrently() {
        @Override
       public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> var1, ConsumeConcurrentlyContext var2)
        {
            for (MessageExt msg : var1)
            {
                System.out.println(var1);
                byte[] body = msg.getBody();
                System.out.println(new String(body));
            }
            return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
        };
    });
    consumer.start();
    System.out.println("Consumer Started");
```

**消费者模式解析**

1、负载均衡模式（默认）

当在同一个消费者组中的多个消费者监听同一个topic时，topic中的消息会被均匀分布到多个消费者中；

![image-20260305175600877](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305175600877.png)

2、广播模式

想让多个消费者监听到同一个topic中的完整消息，可以将消费者们划分到不同的消费者组中；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260305175623068.png" alt="image-20260305175623068" style="zoom: 50%;" />

3、同组消费者实现广播模式

需要通过代码设置：

```java
//2.1、手动设置同组消费者使用广播模式获取消息
consumer.setMessageModel(MessageModel.BROADCASTING);
```

---

### 消息类别

**同步消息**

生产者将消息发送到消息服务器后，消息服务器需要立即将消息发送的成功与否返回到生产者处：

![image-20260306151313242](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306151313242.png)

**异步消息**

生产者发送消息后，消息服务器延迟返回结果：

![image-20260306151708666](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306151708666.png)

发送异步消息，

```java
//3、建立消息
for (int i = 0; i < 10; i++) {
    String data = "Hello RocketMQ yibu" + i;
    Message message = new Message("topic4", "tag", data.getBytes());
    //4、发送消息，接收返回数据
    simple.send( message, new SendCallback() {
        @Override
        public void onSuccess(SendResult sendResult) { //消息发送成功时的回调函数
            System.out.println(sendResult);
        }

        @Override
        public void onException(Throwable throwable) { //消息发送失败时的回调函数
            System.out.println(throwable);
        }
    });
    System.out.println("异步发送消息");
}
```

发送消息后，通过回调函数的逻辑处理队列返回的结果，因此发送消息后生产者继续执行后续代码；

![image-20260306155218133](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306155218133.png)

**单向消息**

生产者只顾发消息，不管是否有结果返回：

![image-20260306154003746](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306154003746.png)

发送单向消息，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306154142121.png" alt="image-20260306154142121" style="zoom: 80%;" />

**延时消息**

消息发送时不直接发送到消息服务器，而是根据设定的等待时间发送；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306155830009.png" alt="image-20260306155830009" style="zoom:67%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306155904859.png" alt="image-20260306155904859" style="zoom:67%;" />

**批量消息**

将多个消息放入到集合中，然后将集合发送出去；

```java
List<Message> msgs = new ArrayList<>();

String msg = "hello world";
Message message = new Message("topic5", "tap", msg.getBytes());
msgs.add(message);

String msg1 = "hello world";
Message message1 = new Message("topic5", "tap", msg.getBytes());
msgs.add(message1);

String msg2 = "hello world";
Message message2 = new Message("topic5", "tap", msg1.getBytes());
msgs.add(message2);

simple1.send(msgs);
```

注意点，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306161409774.png" alt="image-20260306161409774" style="zoom: 50%;" />

---

### 消息过滤

对消息进行区分，从而为消息分配给不同的消费者处理；

**方法一，tag过滤法：**

消费者，

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306163950970.png" alt="image-20260306163950970" style="zoom:67%;" />

生产者，

![image-20260306164017732](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306164017732.png)

在监听时指定接收消息的subExpression属性，则只能接收指定消息；

**方法二，为消息追加属性（sql过滤）：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306164806681.png" alt="image-20260306164806681" style="zoom:50%;" />

生产者，

![image-20260306164854883](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306164854883.png)

消费者，

![image-20260306165042980](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306165042980.png)

sql过滤需要依赖服务器支持，要在broker.conf文件中添加对应功能项开启：

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306165323036.png" alt="image-20260306165323036" style="zoom:50%;" />

![image-20260306165546625](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20260306165546625.png)
