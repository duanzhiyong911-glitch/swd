package com.swd.ljdw.multimedia.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@ApiModel("未解决事件列表")
public class UnsolvedAlarmListVo {
    
    @ApiModelProperty("事件详细信息")
    private List<UnsolvedAlarmVo> alarmInfo;

} 