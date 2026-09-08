package com.yi.array;

public class Demo05 {
    public static void main(String[] args) {
        int[][] array1 = new int[11][11];
        array1[3][4]=1;
        array1[2][10]=2;
        array1[10][10]=1;
        array1[8][2]=2;
        array1[6][10]=1;
        printArray(array1);
        int count=0;
        for(int i=0;i<array1.length;i++)
            for(int j=0;j<array1[i].length;j++)
                if(array1[i][j]!=0)
                    count++;
        int[][] array2=new int [count+1][3];
        array2[0][0]=11;
        array2[0][1]=11;
        array2[0][2]=count;
        count=1;
        for(int i=0;i<array1.length;i++)
            for(int j=0;j<array1[i].length;j++)
                if(array1[i][j]!=0) {
                    array2[count][0] = i;
                    array2[count][1]=j;
                    array2[count++][2]=array1[i][j];
                }
        printArray(array2);

        int[][] array3=new int[array2[0][0]][array2[0][1]];
        for(int i=1;i<array2.length;i++)
            for(int j=0;j<3;j++)
            {
                array3[array2[i][0]][array2[i][1]]=array2[i][2];
            }
        printArray(array3);

    }
    public static void printArray(int[][] array) {
        for(int i=0;i<array.length;i++)
        { for(int j=0;j<array[i].length;j++)
                System.out.print(array[i][j]+" ");
        System.out.println();}
    }
}
