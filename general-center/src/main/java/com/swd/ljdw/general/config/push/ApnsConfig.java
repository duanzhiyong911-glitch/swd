package com.swd.ljdw.general.config.push;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Data
@Slf4j
@Configuration
@ConfigurationProperties(prefix="push.apns")
public class ApnsConfig {

    private Map<String, ApnsDetail> clients;

    @Data
    public static class ApnsDetail {
        private String cerPath;
        private String teamId;
        private String keyId;
        private String password;
    }
}
