package com.swd.ljdw.device.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @description: cmp 配置
 * @author: yanliang
 * @create: 2025-08-27 15:24
 **/
@Getter
@Configuration
@RefreshScope
public class IotLinkProperties {

	@Value("${iotLink.remote.loginUrl}")
	private String loginUrl;

	@Value("${iotLink.remote.loginName}")
	private String loginName;

	@Value("${iotLink.remote.password}")
	private String password;

	@Value("${iotLink.remote.getDataUsageUrl}")
	private String getDataUsageUrl;

}
