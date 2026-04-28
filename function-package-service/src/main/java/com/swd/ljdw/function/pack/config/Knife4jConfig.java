package com.swd.ljdw.function.pack.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.paths.DefaultPathProvider;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Knife4j配置类
 * @author ivanhuang
 */
@Configuration
@EnableSwagger2
public class Knife4jConfig {

    @Value("${spring.application.name}")
    private String serviceName;

    @Bean(value = "functionPackageOpenApi")
    public Docket functionPackageOpenApi() {
        Docket docket = new Docket(DocumentationType.OAS_30)
                .apiInfo(new ApiInfoBuilder()
                        .title(serviceName + "接口文档")
                        .description("功能包服务swagger接口文档")
//                        .termsOfServiceUrl("http://localhost:8081/doc.html")
                        .contact(new Contact("斯沃德", "http://127.0.0.1", "swd@qq.com"))
                        .version("3.0")
                        .build())
                .select()
                //这里指定Controller扫描包路径
                .apis(RequestHandlerSelectors.basePackage("com.swd.ljdw.function.pack.controller"))
                .paths(PathSelectors.any())
                .build();
        // 在knife4j前端页面的地址路径中添加gateway网关的项目名，解决在调试接口、发送请求出现404的问题
        docket.pathProvider(new DefaultPathProvider());
        return docket;
    }
}
