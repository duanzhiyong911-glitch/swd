package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("事件详细信息")
public class AlarmInfoVo {
    
    @ApiModelProperty("事件类型")
    private Integer alarmType;
    
    @ApiModelProperty("数量")
    private Integer count;
    
    @ApiModelProperty("事件风险等级，1:低风险，2:中风险，3:高风险")
    private Integer riskLevel;
} 