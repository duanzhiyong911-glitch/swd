package com.swd.ljdw.general.entity.dto.mq.push;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 推送实体超类
 */
@Data
public class PushDTO {
    /**
     * 推送类型id
     */
    @ApiModelProperty("推送类型id, 0:默认极光推送 1:apns ios推送 2:fcm安卓推送 3:华为推送 4:小米推送 5:荣耀推送 6:OPPO推送 7:VIVO推送")
    private Integer pushTypeId;
    /**
     * 消息标识，用来判断回执
     */
    @ApiModelProperty("消息标识，用来判断回执")
    private Long biTag;

    /**
     * 额外参数，用来透传给APP
     */
    @ApiModelProperty("额外参数，用来透传给APP")
    private Map<String, Object> extraParam;

    /**
     * 国内厂商统一定制intent跳转方式
     */
    @ApiModelProperty("国内厂商统一定制intent跳转方式")
    private String intentUrl;

    public Map<String, Object> getExtraParam() {
        if (extraParam == null) {
            extraParam = new HashMap<>();
        }
        return extraParam;
    }
}
