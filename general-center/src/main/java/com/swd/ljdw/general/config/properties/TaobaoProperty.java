package com.swd.ljdw.general.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/5/20 9:51
 */
@Data
@Component
public class TaobaoProperty {

    @Value("${taobao.appKey}")
    private String appKey;
    @Value("${taobao.appSecret}")
    private String appSecret;
    @Value("${taobao.userId-alibaba}")
    private Long entIdAlibaba;

}
