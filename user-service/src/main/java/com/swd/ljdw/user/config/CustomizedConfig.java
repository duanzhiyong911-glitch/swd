package com.swd.ljdw.user.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties("custom")
@Data
public class CustomizedConfig {

    private Long entId;

}
