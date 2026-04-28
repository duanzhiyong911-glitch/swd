package com.swd.ljdw.general.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Description QimenProperty
 * @Author wangyi
 * @Date 2025-01-02
 */
@Data
@Component
public class QimenProperty {
    @Value("${qimen.appKey}")
    private String appKey;
    @Value("${qimen.appKeySecret}")
    private String appKeySecret;
    @Value("${qimen.signMethodMd5}")
    private String signMethodMd5;
    @Value("${qimen.signMethodHmac}")
    private String signMethodHmac;
    @Value("${qimen.userIdAlibaba}")
    private Long entIdAlibaba;
}
