package org.example.tliaswebmanagement.config;

import org.example.tliaswebmanagement.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration //配置类
public class webConfig implements WebMvcConfigurer {

    /**
     * 上传文件的磁盘目录（与 UploadController 中的 UPLOAD_DIR 保持一致）
     */
    private static final String UPLOAD_DIR = "D:/JavaProject/img/";

    //拦截器对象
    @Autowired
    private TokenInterceptor tokenInterceptor;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //注册自定义拦截器对象
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**") //设置拦截器拦截的请求路径（ /** 表示拦截所有请求）
                .excludePathPatterns("/img/**"); //静态图片资源直接放行
    }

    /**
     * 静态资源映射：把 /img/** 请求映射到本地上传目录，使上传后的图片可以直接被前端访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/**")
                .addResourceLocations("file:" + UPLOAD_DIR);
    }
}
