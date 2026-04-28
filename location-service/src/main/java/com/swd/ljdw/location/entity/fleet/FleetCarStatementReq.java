package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FleetCarStatementReq {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("统计类型（0:ACC开启统计、1:ACC关闭统计、2:超速统计、3:怠速统计、4:AC开统计、5:离线统计）")
    private List<Integer> types;
    @ApiModelProperty("开始时间（UTC）")
    private String startTime;
    @ApiModelProperty("结束时间（UTC）")
    private String endTime;
    @ApiModelProperty(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = true)
    private Integer mapType;
    @ApiModelProperty("当前页")
    private Integer pageIndex;
    @ApiModelProperty("页大小")
    private Integer pageSize;
}
