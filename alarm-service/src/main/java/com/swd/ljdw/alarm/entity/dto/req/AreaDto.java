package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 区域数据
 * @author: saiuna
 * @Date: 2020/11/30  17:50
 */
@Data
public class AreaDto {
    @ApiModelProperty(value = "行政编码")
    private String adcode;

    @ApiModelProperty(value = "经度")
    private String lng;

    @ApiModelProperty(value = "纬度")
    private String lat;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "0 国家， 1 省， 2 市  3 县")
    private String level;

    @ApiModelProperty(value = "父级行政编码")
    private String parent;
}