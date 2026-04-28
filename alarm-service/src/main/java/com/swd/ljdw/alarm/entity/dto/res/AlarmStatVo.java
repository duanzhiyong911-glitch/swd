package com.swd.ljdw.alarm.entity.dto.res;

import com.swd.ljdw.api.pojo.alarm.RemoteAlarmInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("近30天事件统计数据")
public class AlarmStatVo {
    
    @ApiModelProperty("DSM数量")
    private Integer dsmCount;
    
    @ApiModelProperty("BSD数量")
    private Integer bsdCount;
    
    @ApiModelProperty("ADAS数量")
    private Integer adasCount;
    
    @ApiModelProperty("具体事件类型数量")
    private List<RemoteAlarmInfoDto> alarmTypeCount;
} 