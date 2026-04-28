package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 推送绑定VO
 */
@Data
public class BoundPushVo {

    @ApiModelProperty(value = "客户端类型（1：安卓；2：苹果）")
    private Integer clientType;
    @ApiModelProperty(value = "语言")
    private String lang;
    @ApiModelProperty(value = "客户端编号")
    private String clientId;
    @ApiModelProperty(value = "推送类型（0：极光 1：apns 2：fcm 3：华为 4：小米 5:荣耀 6:OPPO 7:VIVO）")
    private Integer pushType;
}
