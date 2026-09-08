package com.yi.method;

public class demo03 {
    public static void main(String[] args) {
         demo03 d03=new demo03();
         d03.varyNb(3);
    }
    public static void varyNb(int... a){
        System.out.println(a[0]);
    }
}
