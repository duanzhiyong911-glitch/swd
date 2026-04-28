package com.swd.ljdw.general.service.mq.remote.vivo.config;


import com.swd.ljdw.commons.enums.PushTypeEnum;
import com.swd.ljdw.general.service.mq.remote.service.ApiConfig;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "push.vivo")
public class VivoConfig implements ApiConfig {
    private Map<String, VivoAccountConfig> clients;

    @Getter
    @Setter
    public static class VivoAccountConfig {
        private String clientType;
        private String clientName;
        private int appid;
        private String appKey;
        private String appSecret;
        //        private String callbackUrl;
        private String callbackId;
    }

    @Override
    public String getConfigType() {
        return PushTypeEnum.VIVO.getName();
    }
}
