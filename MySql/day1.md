 ### DCL

**1、管理用户：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618133957190.png" alt="image-20250618133957190" style="zoom: 50%;" />

**2、管理权限：**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618134436031.png" alt="image-20250618134436031" style="zoom: 50%;" />

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618134706515.png" alt="image-20250618134706515" style="zoom:50%;" />

---

### 函数

**1、字符串函数**

![image-20250618135705854](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618135705854.png)

**2、数值函数**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618141111479.png" alt="image-20250618141111479" style="zoom: 50%;" />

**3、日期函数**

<img src="C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618141854370.png" alt="image-20250618141854370" style="zoom: 50%;" />

~~~sql
select date_add(now(),INTERVAL 70 day);
select datediff('2021','2010');//前减后
~~~

**4、流程函数**

![image-20250618143039251](C:\Users\y\AppData\Roaming\Typora\typora-user-images\image-20250618143039251.png)

~~~sql
select name,
	case workaddress when '北京' then '一线城市' when '上海' then '二线城市' else '二线城市' end
from emp
~~~

