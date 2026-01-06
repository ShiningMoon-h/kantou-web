package com.haircutsystem.Interceptor;

import com.haircutsystem.Utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * @date 2025-05-09 13:38
 * @description TODO: 拦截器
 */
@Component
@Slf4j
public class LoginCheckInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 放行OPTIONS方法的请求（跨域预检请求）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            log.info("OPTIONS预检请求，直接放行");
            return true;
        }

        //获取请求uri
        String uri = request.getRequestURI();
        log.info("uri: {}", uri);

        //判断是否为登录请求，是直接放行
        if (uri.contains("/Login")){
            log.info("登录请求");
            return true;
        }
        //判断是否为注册请求，是直接放行
        if (uri.contains("/Logon")){
            log.info("注册请求");
            return true;
        }

        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            String value = request.getHeader(name);
            log.info("name: {}, value: {}", name, value);
        }

        //获取请求头中的令牌（token）
        String token = request.getHeader("token");
        //判断令牌是否存在
        if(token == null){  //不存在返回401且不放行
            log.warn("令牌为空");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }
        //解析令牌
        try {
            Map<String, Object> claims = JwtUtils.parseJWT(token);
            log.info("claims = {}", claims);
        } catch (Exception e) {
            log.error("令牌解析失败");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }
        //无异常则放行
        return true;
    }
}
     