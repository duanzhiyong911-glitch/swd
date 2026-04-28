package com.swd.ljdw.general.service.mq.remote.oppo.config;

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
@ConfigurationProperties(prefix = "push.oppo")
public class OppoConfig implements ApiConfig {
    private Map<String, OppoAccountConfig> clients;

    @Getter
    @Setter
    public static class OppoAccountConfig {
        private String clientType;
        private String clientName;
        private String appKey;
        private String masterSecret;
        private String appid;
        private String callbackUrl;
        private String channelId;
    }

    @Override
    public String getConfigType() {
        return PushTypeEnum.OPPO.getName();
    }
}
