package com.swd.ljdw.user.entity.dto.geoKey;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取地址解析key入参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientGeoKeyRequestDto {

    @ApiModelProperty(value = "key平台类型 0：网页 1：安卓 2：IOS  除了百度key，全都区分平台")
    private Integer clientType;

    @ApiModelProperty(value = "登录平台 1：国内 2：国外")
    private Integer platformCode;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "版本控制 决定key类型优先级和是否需要验证useType")
    private Integer version;

    @ApiModelProperty(value = "使用模块")
    private Integer businessType;

    @ApiModelProperty(value = "精度")
    private String lon;

    @ApiModelProperty(value = "纬度")
    private String lat;
}
