package com.swd.ljdw.location.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetCarStatementResp {
    @ApiModelProperty("id")
    private Integer id;
    @ApiModelProperty("类型（0:ACC开启统计、1:ACC关闭统计、2:超速统计、3:怠速统计、4:AC开统计、5:离线统计）")
    private Integer type;
    @ApiModelProperty("开始时间（UTC）")
    private String startTime;
    @ApiModelProperty("结束时间（UTC）")
    private String endTime;
    @ApiModelProperty("设备id")
    private Integer carId;
    @ApiModelProperty("持续时间（秒）")
    private Long duration;
    @ApiModelProperty("里程（米）")
    private String mileage;
    @ApiModelProperty("油耗")
    private String oil;
    @ApiModelProperty("位置")
    private FleetCarLocationVO fleetCarLocationVO;
    @ApiModelProperty("创建时间（UTC）")
    private String createTime;
}
