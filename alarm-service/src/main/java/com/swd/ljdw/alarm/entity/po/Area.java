package com.swd.ljdw.alarm.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 区域数据
 * @author: saiuna
 * @Date: 2020/11/30  17:50
 */
@Data
public class Area {

    @ApiModelProperty(value = "行政编码")
    private String adcode;

    @ApiModelProperty(value = "经度")
    private String lon;

    @ApiModelProperty(value = "纬度")
    private String lat;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "0 国家， 1 省， 2 市  3 县")
    private Integer level;


    /**
     * 父级行政编码
     */
    @ApiModelProperty(value = "父级行政编码")
    private String parent;

    @ApiModelProperty(value = "子集")
    private List<Area> children;

    @ApiModelProperty(value = "首字母")
    private String initial;

}