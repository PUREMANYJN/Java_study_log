package com.yi.array;

public class Demo03 {
    public static void main(String[] args) {
        int[] a=new int[5];
        for(int i=0;i<a.length;i++)
        {
            a[i]=i+1;
        }
        int[] c=reversArray(a);
        printArray(c);
    }
    //反转数组
    public static int[] reversArray(int[] a)
    {
        int[] b=new int[a.length];
        for(int i=0,j=a.length-1;i<a.length;i++,j--)
        {
            b[i]=a[j];
        }
        return b;
    }
    //打印数组
    public static void printArray(int [] a)
    {
        for(int array : a)
        System.out.println(array);
    }
}
