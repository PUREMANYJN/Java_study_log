package com.yi.method;

import java.util.Scanner;

public class demo01 {
    public static void main(String[] args) {
        int a;
        int b;
         Scanner sc=new Scanner(System.in);
        System.out.println("请输入两个整数:");
         a=sc.nextInt();
         b=sc.nextInt();
       boolean c= bigOrSmall(a,b);
        System.out.println(c);
    }

    public static boolean bigOrSmall(int a,int b)
    {
        return a>b ? true : false;
    }
}
