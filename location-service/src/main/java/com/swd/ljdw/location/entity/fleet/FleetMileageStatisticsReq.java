package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetMileageStatisticsReq {
    @ApiModelProperty("搜索内容")
    private String searchContent;
    @ApiModelProperty("部门ID")
    private Long entId;
    @ApiModelProperty("开始时间")
    private String startTime;
    @ApiModelProperty("结束时间")
    private String endTime;
    @ApiModelProperty("当前页")
    private Integer pageIndex;
    @ApiModelProperty("页大小")
    private Integer pageSize;
    @ApiModelProperty("导出类型")
    private Integer exportType;
}
