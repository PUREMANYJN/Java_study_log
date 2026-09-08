package com.itheima;

import com.itheima.mapper.UserMapper;
import com.itheima.pojo.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
class SpringBootMyBatisQuickStartApplicationTests {

    @Autowired
    private UserMapper userMapper;
    @Test
//    public void testListUser() {
//               List<User> userList= userMapper.list();
//        userList.stream().forEach(user ->
//        {
//            System.out.println(user);
//        });
//    }
    public void deleteById()
    {
       int delete = userMapper.delete(3);
        System.out.println(delete);
    }

    @Test
    public void insertInfo()
    {
        User user = new User();
        user.setName("蜘蛛侠");
        user.setId(8);
        user.setPhone("12345678765");
        user.setGender((short) 2);
        user.setAge((short)23);

        userMapper.insert(user);
    }

    @Test
    public void updateInfo()
    {
        User user = new User();
        user.setName("蜘蛛");
        user.setId(8);
        user.setPhone("56677453381");
        user.setGender((short) 1);
        user.setAge((short)13);
        userMapper.update(user);
    }

    @Test
    public void selectById()
    {
        User user = userMapper.selectById(2);
        System.out.println(user);
    }

    @Test
    public void selectByMh()
    {
       List<User> user = userMapper.selectByMoHu("王",null,(short)40,(short)1);
       user.forEach(s->{
           System.out.println(s);
       });
    }

    @Test
    public void delectByIds()
    {
        List<Integer> ids = Arrays.asList(1,2);
        userMapper.deleteByIds(ids);
    }

    @Autowired
    private ApplicationContext applicationContext;//IOC容器对象

    @Test
    public void contextLoads() {
        //根据bean名获取
        applicationContext.getBean("userMapper");//名称为将类名的首字母小写
        //根据bean的类型获取
        applicationContext.getBean(UserMapper.class);
        //根据bean名称和类型获取
        applicationContext.getBean("userMapper",UserMapper.class);
    }
}
