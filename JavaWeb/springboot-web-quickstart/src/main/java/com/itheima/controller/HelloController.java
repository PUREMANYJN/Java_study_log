package com.itheima.controller;

import com.itheima.pojo.Student;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.xml.ws.RequestWrapper;

//请求处理类
@RestController
public class HelloController {
    @RequestMapping("/hello")
    public String hello(){
        System.out.println("hello");
        return "Hello World";
    }

    @RequestMapping("/student")
    public String student(Student student){
        System.out.println(student);
        return "ok";
    }
}
