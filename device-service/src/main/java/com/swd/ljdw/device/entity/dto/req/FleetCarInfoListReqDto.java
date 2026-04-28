package com.swd.ljdw.device.entity.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("车队版分页设备列表请求实体")
public class FleetCarInfoListReqDto {
    @ApiModelProperty(value = "组织id", required = true)
    private Long entId;
    @ApiModelProperty("全部：0，运动：1，静止：2，超速：3，怠速：4，离线：5，到期：6，未激活：7")
    private Integer statusType;
    @ApiModelProperty(value = "数量")
    private Integer pageSize = 20;
    @ApiModelProperty(value = "页码")
    private Integer pageIndex = 1;
    @ApiModelProperty(value = "排序规则（0：速度 1：名称）")
    private Integer orderRule;
    @ApiModelProperty(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = true)
    private Integer mapType;
    @ApiModelProperty(value = "搜索内容")
    private String searchContent;
}
