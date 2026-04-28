package com.swd.ljdw.pay.config;

import com.swd.ljdw.pay.util.LogUtil;
import com.swd.ljdw.pay.util.StringUtils;
import com.yunzhanghu.sdk.apiusersign.ApiUserSignServiceClient;
import com.yunzhanghu.sdk.authentication.AuthenticationClient;
import com.yunzhanghu.sdk.base.YzhConfig;
import com.yunzhanghu.sdk.notify.NotifyClient;
import com.yunzhanghu.sdk.payment.PaymentClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * @author ch
 * @since 2023年7月25日
 * 云平台配置文件
 */
@Configuration
public class YunZhangHuConfig {

    @Value("${spring.profiles.active}")
    private String active;

    @Bean
    public YzhConfig config() {
        try {
            if (!StringUtils.isEmpty(active)) {
                StringBuffer fileName = new StringBuffer();
                fileName.append("yzh-").append(active).append(".properties");
                String configFileName = fileName.toString();
                LogUtil.info("加载云账户配置文件 {} 成功",configFileName);
                return YzhConfig.loadConfig(configFileName);
            }
            LogUtil.error("加载云账户配置文件失败！");
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Bean
    public ApiUserSignServiceClient apiUserSignServiceClient() {
        return new ApiUserSignServiceClient(config());
    }

    @Bean
    public PaymentClient paymentClient() {
        return new PaymentClient(config());
    }

    @Bean
    public AuthenticationClient authenticationClient() {
        return new AuthenticationClient(config());
    }

    @Bean
    public NotifyClient notifyClient() {
        return new NotifyClient(config());
    }
}
