package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author lrk
 * @date 2025/03/14
 */
@Data
@Builder
public class EventCenterStatVo {

    @ApiModelProperty("设备数量")
    private Integer machineCount;

    @ApiModelProperty("在线设备数量")
    private Integer onlineMachineCount;

    @ApiModelProperty("离线设备数量")
    private Integer offlineMachineCount;

    @ApiModelProperty("风险设备数量")
    private Integer riskMachineCount;

    @ApiModelProperty("今日低风险事件数量")
    private Integer todayLowRiskEventCount;

    @ApiModelProperty("今日中风险事件数量")
    private Integer todayMediumRiskEventCount;

    @ApiModelProperty("今日高风险事件数量")
    private Integer todayHighRiskEventCount;

}
