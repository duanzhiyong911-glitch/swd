package com.swd.ljdw.function.pack.entity.pojo.message;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-绑定APP推送 入参
 * @Author ZCone
 * @Since 2022/11/25 17:18
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientAppPushBoundDto {

    @ApiModelProperty(value = "客户端类型")
    private Integer clientType;

    @ApiModelProperty(value = "客户端id")
    private String clientId;

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "推送类型（0：极光 1：apns 2：fcm）")
    private Integer pushType;
}
