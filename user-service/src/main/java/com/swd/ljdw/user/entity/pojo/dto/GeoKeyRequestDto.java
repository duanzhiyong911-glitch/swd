package com.swd.ljdw.user.entity.pojo.dto;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GeoKeyRequestDto {
    @ApiModelProperty(value = "key平台类型 0：网页 1：安卓 2：IOS 除了百度key，全都区分平台", example = "1", required = true)
    private Integer clientType;

    @ApiModelProperty(value = "登录平台 1：国内 2：国外", example = "1", required = true)
    private Integer platformCode;

    @ApiModelProperty(value = "插入日志时使用", example = "123456")
    private Long carId;

    @ApiModelProperty(value = "版本控制 决定key类型优先级和是否需要验证useType", example = "4")
    private Integer version;

    @ApiModelProperty(value = "使用模块", example = "1")
    private Integer businessType;

    @ApiModelProperty(value = "经度", example = "116.403973")
    private String lon;

    @ApiModelProperty(value = "纬度", example = "39.915168")
    private String lat;

    @ApiModelProperty(value = "商业模式，用于区分B端和C端", example = "B")
    private String bizModel;

    @ApiModelProperty(value = "用户")
    private TokenUser user;
}
