package com.yi.scanner;
import java.util.Scanner;
public class demo2 {
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);

        double sum=0;
        int m=0;
        System.out.println("请开始输入数据：");
        while(sc.hasNextDouble())
        {
            double c=sc.nextDouble();
            m=m+1;
            System.out.println("你输入了第"+m+"个数字");
            sum+=c;
        }
        System.out.println(m+"个数字的和为："+sum);
        System.out.println(m+"个数字的平均数为："+(sum/m));
        sc.close();
    }
}
