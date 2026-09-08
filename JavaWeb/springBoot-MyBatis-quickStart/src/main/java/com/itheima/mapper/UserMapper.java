package com.itheima.mapper;

import com.itheima.pojo.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper //运行时，会自动生成该接口的实现类，并且将该对象交给IOC容器管理
public interface UserMapper {
    @Select("select * from user")
     public List<User> list();

    @Delete("delete from user where id=#{id}")
    public int delete(Integer id);

    @Insert("insert into user(id,name,age,gender,phone) values(#{id},#{name},#{age},#{gender},#{phone})")
    public void insert(User user);

    @Update("update user set name = #{name},age = #{age},gender = #{gender},phone = #{phone} where id = #{id}")
    public void update(User user);

    @Select("select * from user where id = #{id}")
    public User selectById(Integer id);


    public List<User> selectByMoHu(@Param("name") String name,@Param("ageUp") Short ageUp,
                                   @Param("ageDown") Short ageDown,@Param("gender") Short gender);

    public void deleteByIds(@Param("ids") List<Integer> ids);
}
