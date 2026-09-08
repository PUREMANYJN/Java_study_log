package com.yi.array;

public class Demo02 {
    public static void main(String[] args) {
        int[] a=new int[10];
        int i=0;
        for(int array:a)
        {
             a[i]=i++;
        }
        for(int array:a)
        {
            System.out.println(array);
        }
    }
}
