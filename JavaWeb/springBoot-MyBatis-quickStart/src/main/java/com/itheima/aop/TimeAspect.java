package com.itheima.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect  //代表当前类为AOP类
public class TimeAspect {
    @Around("execution(* com.itheima.*.*(..))")
    public Object TimeAspect(ProceedingJoinPoint joinPoint) throws Throwable {

    }
}  
