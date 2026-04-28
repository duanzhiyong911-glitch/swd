package com.swd.ljdw.position;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 定位入库服务启动类
 *
 * @author ch
 */
@Slf4j
@SpringBootApplication(exclude = {
        com.swd.ljdw.base.core.config.RedisClusterConfig.class,
        com.swd.ljdw.base.core.config.RedisSentinelConfig.class,
        com.swd.ljdw.base.core.config.RedissonConfig.class,
        org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration.class
})
public class PositionServiceApplication {

    public static void main(String[] args) {

        ConfigurableApplicationContext application = SpringApplication.run(PositionServiceApplication.class, args);
        Environment env = application.getEnvironment();
        String ip;
        try {
            ip = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
        String port = env.getProperty("server.port");
        String contextPath = env.getProperty("server.servlet.context-path");
        if (CharSequenceUtil.isBlank(contextPath)) {
            contextPath = "";
        }
        String appName = env.getProperty("spring.application.name");

        String msg = "\n---------------------------------------------------------------------------"
                + "\n\tApplication " + appName + " is running! Access URLs:"
                + "\n\tLocal: \t\thttp://localhost:" + port + contextPath
                + "\n\tExternal: \thttp://" + ip + ":" + port + contextPath
                + "\n\tSwagger: \thttp://" + ip + ":" + port + contextPath + "/doc.html"
                + "\n---------------------------------------------------------------------------";

        log.info(msg);
    }

}
