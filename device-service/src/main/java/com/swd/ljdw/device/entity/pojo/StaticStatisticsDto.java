package com.swd.ljdw.device.entity.pojo;


import com.swd.ljdw.commons.pojo.User;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel
@Data
public class StaticStatisticsDto {
    @ApiModelProperty(value = "时长  根据flag的属性来区别是小时还是天数，传负数")
    Integer time;
    @ApiModelProperty(value = "时长  根据flag的属性来区别是小时还是天数，传负数")
    Integer timeInterval;
    @ApiModelProperty(value = "5为天数 11为小时")
    Integer flag;
    @ApiModelProperty(value = "是否包含下级 false为不包含 true为包含")
    Boolean subFlag;
    @ApiModelProperty(value = "地址解析平台：1、腾讯；2、谷歌；3、百度；4、其它平台  默认百度")
    Integer mapType;
    @ApiModelProperty(value = "组织")
    long entId;
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;
    @ApiModelProperty(value = "页大小")
    private Integer pageSize = 20;
    @ApiModelProperty(value = "是否导出，1为导出  其他默认不导出")
    Integer exportFlag;
}
