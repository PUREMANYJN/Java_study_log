package com.oop;

import com.oop.demo01.Student;

public class Application {
    public static void main(String[] args) {

        Student S = new Student();
        S.name="小明";
        S.age=20;
        System.out.println(S.name);
        System.out.println(S.age);
    }
}
