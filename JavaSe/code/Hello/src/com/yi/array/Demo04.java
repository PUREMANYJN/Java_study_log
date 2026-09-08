package com.yi.array;

import java.util.Arrays;

public class Demo04 {
    public static void main(String[] args) {
        int[] a={1,7,3,98,234,123,58};
        System.out.println(a);
        System.out.println(Arrays.toString(a));
        Arrays.sort(a);
        System.out.println(Arrays.toString(a));
        Arrays.fill(a,0);
    }
}
