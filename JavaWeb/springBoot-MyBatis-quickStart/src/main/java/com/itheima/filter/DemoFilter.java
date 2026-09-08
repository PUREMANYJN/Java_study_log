package com.itheima.filter;


import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

@WebFilter(urlPatterns = "/*")
public class DemoFilter implements Filter {
    @Override//初始化方法
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("init初始化");
    }
    @Override//拦截到请求后调用
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        System.out.println("拦截请求");
    }
    @Override//销毁方法
    public void destroy() {
        System.out.println("destroy方法执行");
    }
}
