package com.example.reggie.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;

/**
 * 登录状态校验过滤器。
 *
 * 拦截所有请求：
 *   1. 放行静态资源、登录页、登录接口、退出接口、验证码接口；
 *   2. 已登录（Session 中存在 employee）放行；
 *   3. 未登录返回 code=0、msg=NOTLOGIN，前端据此跳回登录页。
 *
 * 启动类上的 @ServletComponentScan 负责扫描 @WebFilter。
 */
@Slf4j
@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
public class LoginCheckFilter implements Filter {

    /** 路径匹配器，支持 ** 通配符 */
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /** 放行路径（未登录可访问） */
    private static final String[] WHITE_LIST = new String[]{
            "/employee/login",
            "/employee/register",
            "/employee/code",
            "/employee/logout",
            "/user/login",
            "/user/logout",
            "/backend/**",
            "/front/**",
            "/common/**",
            "/",
            "/index.html"
    };

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String requestURI = request.getRequestURI();
        log.info("拦截到请求：{}", requestURI);

        // 1. 白名单直接放行
        if (isWhiteListed(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 已登录放行
        if (request.getSession().getAttribute("employee") != null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. 未登录：返回 JSON 提示，msg=NOTLOGIN 供前端判断跳登录页
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":0,\"msg\":\"NOTLOGIN\"}");
    }

    /** 判断请求路径是否在白名单中 */
    private boolean isWhiteListed(String uri) {
        for (String pattern : WHITE_LIST) {
            if (PATH_MATCHER.match(pattern, uri)) {
                return true;
            }
        }
        return false;
    }
}
