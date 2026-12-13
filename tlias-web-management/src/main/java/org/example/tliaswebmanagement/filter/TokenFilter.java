package org.example.tliaswebmanagement.filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.example.tliaswebmanagement.util.CurrentHolder;
import org.example.tliaswebmanagement.util.JwtUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * 令牌校验过滤器
 */
@Slf4j
@WebFilter(urlPatterns = "/*") //配置过滤器要拦截的请求路径
public class TokenFilter implements Filter {

    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain ) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        //1. 获取请求url
        String url = request.getRequestURL().toString();

        //2. 判断请求url中是否包含login，如果包含，说明是登录操作，放行
        if (url.contains("login")) {
            //登录请求
            log.info("登录请求 , 直接放行");
            chain.doFilter(request, response);
            return;
        }

        //2.1 静态图片资源（上传后的头像等）无需令牌，直接放行
        if (url.contains("/img/")) {
            chain.doFilter(request, response);
            return;
        }

        //3. 获取请求头中的令牌（token）
        String jwt = request.getHeader("token");

        //4. 判断令牌是否存在，如果不存在，返回错误结果（未登录）
        if(!StringUtils.hasLength(jwt)) {
            log.info("获取到jwt令牌为空, 返回错误结果");
            // SC_UNAUTHORIZED:响应 401
            response.setStatus(HttpStatus.SC_UNAUTHORIZED);
            return;
        }

        //5. 解析token，如果解析失败，返回错误结果（未登录）
        try {
            Claims claims = JwtUtils.parseToken(jwt);
            Integer empId = Integer.valueOf(claims.get("id").toString());
            //只有 static 修饰的方法（称为静态方法或类方法），才能不通过创建对象实例，而是直接通过“类名.方法名”的方式来调用
            CurrentHolder.setCurrentLocal(empId);
            log.info("token解析成功, 放行");
        } catch (Exception e) {
            e.printStackTrace();
            log.info("解析令牌失败, 返回错误结果");
            // SC_UNAUTHORIZED:响应 401
            response.setStatus(HttpStatus.SC_UNAUTHORIZED);
            return;
        }

        //6. 放行
        log.info("令牌合法, 放行");
        chain.doFilter(request , response);

        //7. 清空当前线程绑定的id
        CurrentHolder.remove();
    }

}
