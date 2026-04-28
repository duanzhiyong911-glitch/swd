package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-点名指令批量下发反参")
public class RollCallBatchVo {
    @ApiModelProperty("成功数量")
    private Integer successCount;
    @ApiModelProperty("失败数量")
    private Integer failCount;
    @ApiModelProperty("失败设备详情")
    private List<RollCallBathFailVo> failCarsReason;

}
