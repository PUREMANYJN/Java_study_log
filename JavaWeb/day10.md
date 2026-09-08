### @Conditional

![image-20250617111854981](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250617111854981.png)

~~~java
@Bean
@ConditionalOnClass(name = "io.jsonwebtoken.Jwts")//环境中有这个类才会将bean加入容器
public HeaderParser headerParser()
{
   return new HeaderParser();
}
~~~

