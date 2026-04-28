package com.swd.ljdw.base.web.config;

import com.swd.ljdw.base.web.handler.UserContextInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvcConfigurer的实现类，用于添加自定义的拦截器
 *
 * @author huangjd
 * @date 2024/7/18 9:42
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
       registry.addInterceptor(new UserContextInterceptor())
               .addPathPatterns("/**");
    }
}
