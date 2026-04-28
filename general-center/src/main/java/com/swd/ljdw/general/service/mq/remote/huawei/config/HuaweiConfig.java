package com.swd.ljdw.general.service.mq.remote.huawei.config;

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
@ConfigurationProperties(prefix = "push.huawei")
public class HuaweiConfig implements ApiConfig {
    /**
     * 推送服务Host
     */
    private String pushBaseUrl;
    private Map<String, HuaweiAccountConfig> clients;

    @Getter
    @Setter
    public static class HuaweiAccountConfig {
        private String clientType;
        private String clientName;
        /**
         * 客户端ID
         */
        private String clientId;

        /**
         * 客户端密钥
         */
        private String clientSecret;

        /**
         * 项目ID
         */
        private String projectId;
        /**
         * 回调用户名
         */
        private String cbUser;
        /**
         * 回调密钥
         */
        private String cbSecret;
    }

    @Override
    public String getConfigType() {
        return PushTypeEnum.HUAWEI.getName();
    }
}
