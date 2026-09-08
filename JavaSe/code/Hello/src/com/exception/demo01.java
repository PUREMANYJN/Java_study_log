package com.exception;

public class demo01 {
    public static void main(String[] args) {
        int a=190;
        int b=0;
        try {
            System.out.println(a/b);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
