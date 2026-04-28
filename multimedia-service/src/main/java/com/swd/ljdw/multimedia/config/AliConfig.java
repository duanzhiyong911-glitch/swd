package com.swd.ljdw.multimedia.config;

import com.swd.ljdw.multimedia.util.AliFunctionUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author LSY
 * @since 2023/6/29
 */
@Data
@Component
public class AliConfig {
    @Value("${ali.region}")
    private String region;
    @Value("${ali.uid}")
    private String uid;
    @Value("${ali.access-key-id}")
    private String accessKeyId;
    @Value("${ali.access-key-secret}")
    private String accessKeySecret;
    @Value("${ali.service}")
    private String service;

    @PostConstruct
    public void initAliFunctionUtil() {
        AliFunctionUtil.init(this);
    }
}
