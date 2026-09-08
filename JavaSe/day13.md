### Lambda表达式

简化实现函数式接口（有且仅有一个抽象方法的接口）；

当多个类继承了某个接口，并实现了接口中的抽象函数，那么可以实现多态：

~~~java
public interface Message
{
    void send();
}

public class Email implements Message
{
    public Email()
    {
        
    }
    void send()
    {
        sout "this is email";
    }
}

------------------------------------------
    //main中
p s v m (String[] args)
{
   // Message M = new Email();
   // sendMessage(M);
    sendMessage(() -> {sout "this is email";});      //lambda写法
    //小括号中为重写方法的形参列表，箭头后的花括号中为重写方法的方法体；
    //使用该写法，不需要单独新建继承接口的类；
}
static void sendMessage(Message message)
{
    message.send();
}
~~~

函数式接口注解：@FunctionalInterface；

**总的来说，该表达式就是用于简化函数式接口的方法的重写；**

即新建了接口实现类，也重写了接口中的方法；