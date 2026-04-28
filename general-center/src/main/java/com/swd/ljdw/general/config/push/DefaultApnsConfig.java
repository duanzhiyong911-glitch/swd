package com.swd.ljdw.general.config.push;

import com.swd.ljdw.general.constant.PushConstant;
import com.turo.pushy.apns.ApnsClient;
import com.turo.pushy.apns.ApnsClientBuilder;
import com.turo.pushy.apns.auth.ApnsSigningKey;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.FileCopyUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * @author zcone
 */
@Data
@Slf4j
@Configuration
@ConfigurationProperties(prefix="push.apns.clients.defaultname")
public class DefaultApnsConfig {
    private String cerPath;
    private String teamId;
    private String keyId;
    @Value("${spring.profiles.active}")
    private String environment;


    @Bean("defaultApnsClient")
    public ApnsClient defaultApnsClient() {
        log.info("初始化apns配置");
        EventLoopGroup eventLoopGroup = new NioEventLoopGroup(4);
        Resource resource = new ClassPathResource(cerPath);
        String apnsServer;
        if (environment.equals(PushConstant.PROFILE_DEV) || environment.equals(PushConstant.PROFILE_TEST)) {
            apnsServer = ApnsClientBuilder.DEVELOPMENT_APNS_HOST;
        } else {
            apnsServer = ApnsClientBuilder.PRODUCTION_APNS_HOST;
        }
        try {
            InputStream inputStream = resource.getInputStream();
            // 创建临时文件
            File file = File.createTempFile("seeworld_AuthKey", ".p8");
            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                FileCopyUtils.copy(inputStream, outputStream);
            }
            return new ApnsClientBuilder().setApnsServer(apnsServer)
                    .setSigningKey(ApnsSigningKey.loadFromPkcs8File(file, teamId, keyId))
                    .setConcurrentConnections(4)
                    .setEventLoopGroup(eventLoopGroup)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
