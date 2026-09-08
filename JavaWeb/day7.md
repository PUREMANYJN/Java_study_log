### 新增

~~~java
//插入语句前加上注解
@Options(useGeneratedKeys = true,keyProperty = 'id')//可以返回插入记录的主键值

Emp emp = new Emp();

empMapper.insert(emp);
sout emp.getId();//打印返回的主键值
~~~

---

### 数据封装

当类属性与数据库表字段不匹配时，不匹配的字段在封装时不会被自动封装；

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250608104836468.png" alt="image-20250608104836468" style="zoom:67%;" />

![image-20250608104054614](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250608104054614.png)

***为了让数据自动封装：***

1、在sql语句中，为字段起与数据库字段相同的别名

~~~sql
select dept_Id  deptId......
~~~

2、通过Results注解手动映射封装

~~~java
@Results(
    {
         @Result(column = "",property = "")//column中填入数据库字段
         @Result(column = "",property = "")//property中填入类属性
         @Result(column = "",property = "")
    })
@Select(......)
~~~

3、开启mybatis的驼峰命名自动映射开关（dept_Id自动转换为deptId）

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250608105316566.png" alt="image-20250608105316566" style="zoom:67%;" />

---

### 模糊查询

~~~java
@Select("select * from user where name like '%#{name}%' and gender = #{gender} and age between #{ageDown} and #{ageUp} order by age desc")//无法正常查询,因为预编译时产生问号，不能出现在引号内
public List<User> selectByMoHu( String name,Short ageUp,Short ageDown,Short gender);
~~~

***解决方法：***

1、将#替换为$（直接拼接参数）

2、使用concat拼接字符串

~~~java
@Select("select * from user where name like concat('%’,'name','%‘) and gender = #{gender} and age between #{ageDown} and #{ageUp} order by age desc")
~~~

---

### XML映射文件

用于映射sql语句（复杂的）

![image-20250608114827158](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250608114827158.png)

~~~java
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
    
<mapper namespace="com.itheima.mapper.UserMapper">
    
<!--resultType:单条记录所封装的类型--> 
  <select id="selectByMoHu" resultType="com.itheima.pojo.User">
      select *
      from user
      where name like '%${name}%' and gender = #{gender} and age between #{ageDown} and #{ageUp}
      order by age desc
  </select>
</mapper>
~~~

---

### 动态SQL

> ctrl+alt+l格式化SQL语句

1、if判断

~~~java
   select *
      from user
      <where>
      <if test="name != null">
          name like '%${name}%'
      </if>
       <if test="gender != null">
        and gender = #{gender}
       </if>
      <if test="ageDown != null and ageUp != null">
        and age between #{ageDown} and #{ageUp}
      </if>
     </where>//可以根据子标签判断结果动态生成sql语句；自动去除多余的and
   order by age desc
~~~

2、foreach循环

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250608133255693.png" alt="image-20250608133255693" style="zoom:67%;" />

~~~java
    <delete id="deleteByIds">
        delete from user where id in
        <foreach collection="ids" item="id" separator="," open="(" close=")">
            #{id}
        </foreach>
    </delete>
~~~

**需要在Mapper文件中的实参前加上@Param("实参名")**

3、sql片段抽取

~~~java
<sql id="commonSelect">
    select name,id,age,gender
      from user
</sql>    //抽取
    
<include refid="commonSelect"/>   //引用sql片段
      <where>
      <if test="name != null">
          name like '%${name}%'
      </if>
       <if test="gender != null">
        and gender = #{gender}
       </if>
      <if test="ageDown != null and ageUp != null">
        and age between #{ageDown} and #{ageUp}
      </if>
     </where>//可以根据子标签判断结果动态生成sql语句；自动去除多余的and
order by age desc
~~~

---

### 过滤器Filter

~~~java
@WebFilter(urlPatterns = "/*")//该注解用于标注需要拦截的路径

public class DemoFilter implements Filter {
    
    @Override//初始化方法,执行一次
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("init初始化");
    }
    
    @Override//拦截到请求后调用
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        System.out.println("拦截请求");
        filterChain.doFilter(servletRequest,servletResponse);//放行
    }
    
    @Override//销毁方法，执行一次
    public void destroy() {
        System.out.println("destroy方法执行");
    }
}
~~~

>@ServletComponentScan，开启了对servlet组件的支持，需要在所有启动类上标注，从而运行时使用过滤器

执行流程，放行前逻辑-->放行-->放行后逻辑(包含从web资源中获取的数据)
