package com.swd.ljdw.user.entity.pojo.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "获取特定Geo Key请求参数DTO")
public class GeoKeySpecificDto {

    @ApiModelProperty(value = "客户端类型 1：安卓 2：苹果 3：网页", required = true)
    private Integer clientType;

    @ApiModelProperty(value = "Key的归属平台，参考枚举或者下面表格说明，谷歌街景Key的parsePlatform值为8", required = true)
    private Integer parsePlatform;

    @ApiModelProperty(value = "车辆Id", required = false)
    private Long carId;

    @ApiModelProperty(value = "使用场景，网页端必传，app端配合version验证", required = false)
    private Integer businessType;

    @ApiModelProperty(value = "版本 >=4 app端验证businessType", required = false)
    private Integer version;

    @ApiModelProperty(value = "精度", required = false)
    private String lon;

    @ApiModelProperty(value = "纬度", required = false)
    private String lat;
}
