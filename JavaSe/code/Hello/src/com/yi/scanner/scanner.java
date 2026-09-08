package com.yi.scanner;

import java.util.Scanner;

public class scanner {
     public static void main(String[] args)
     {
        Scanner scanner= new Scanner(System.in);

         System.out.println("使用next方式接受：");

         if(scanner.hasNext())
         {
             String str=scanner.next();
             System.out.println("输入内容为："+str);
         }
         scanner.close();
     }
}
