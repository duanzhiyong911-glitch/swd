package com.swd.ljdw.location.entity.fleet;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class FleetDrivingStatisticsExportReq extends TimeRangePageDto {
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("部门ID")
    private Long entId ;
    @ApiModelProperty("搜索内容")
    private String searchContent;
    @ApiModelProperty("分页滚动id")
    private Long offsetId;
    @ApiModelProperty("导出类型：1.excel 2.pdf")
    private Integer exportType;
}
