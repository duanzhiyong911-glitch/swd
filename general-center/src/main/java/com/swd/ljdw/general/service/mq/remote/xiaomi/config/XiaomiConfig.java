package com.swd.ljdw.general.service.mq.remote.xiaomi.config;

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
@ConfigurationProperties(prefix = "push.xiaomi")
public class XiaomiConfig implements ApiConfig {

    private Map<String, XiaomiAccountConfig> clients;

    @Getter
    @Setter
    public static class XiaomiAccountConfig {
        private String clientType;
        private String clientName;

        /**
         * 客户端密钥
         */
        private String clientSecret;
        /**
         * 回调地址
         */
        private String callbackUrl;
        // 通道类别id
        private String channelId;
    }

    @Override
    public String getConfigType() {
        return PushTypeEnum.XIAOMI.getName();
    }
}
