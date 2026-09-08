package com.yi.scanner;

import java.util.Scanner;

public class demo1 {
    public static void main(String[] args) {
       Scanner scanner= new Scanner(System.in);
        System.out.println("使用nextline方式接收：");
        if(scanner.hasNextLine()){
            String str=scanner.nextLine();
            System.out.println(str);
            scanner.close();
        }
    }
}
