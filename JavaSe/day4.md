### 数组

使用for-each方法遍历数组

~~~java
int[] a={1,2,3,4,5,6,7,8};
for(int array : a)
{
  System.out.println(array);
}
~~~

---

使用Arrays类

~~~java
int[] a={1,7,3,98,234,123,58};
System.out.println(a);
System.out.println(Arrays.toString(a));//打印数组元素
Arrays.sort(a);//升序排序
System.out.println(Arrays.toString(a));
Arrays.fill(a,0);//填充数组
~~~

---

稀疏数组（压缩数组）

1、为n行三列的二维数组，第一行为原数组的行、列高、有效数据的个数；

2、其余行记录有效数据在原数组中的行、列，以及原数据；



