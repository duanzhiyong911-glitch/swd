package com.swd.ljdw.api.pojo.alarm.api;

import cn.hutool.core.text.CharSequenceUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CarPathPlanAlarmSwitchAddOrUpdateDto {
    // 更新必传
    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "线路id")
    private Long pathPlanId;

    @ApiModelProperty(value = "开始触发时间")
    private String triggerStartTime;

    @ApiModelProperty(value = "结束触发时间")
    private String triggerEndTime;

    @ApiModelProperty(value = "偏移距离")
    private Double offsetDistance;

    @ApiModelProperty(value = "总开关")
    private Integer mainSwitch;

    @ApiModelProperty(value = "超速告警开关")
    private Integer overSpeedOpen;

    @ApiModelProperty(value = "超速告警阈值")
    private Double overSpeedThreshold;

    @ApiModelProperty(value = "告警时间间隔 分钟")
    private Integer alarmTimeInterval;

    @ApiModelProperty(value = "绑定设备")
    private List<Long> carIds;


    public void checkParam(){
        if(this.getPathPlanId() == null ){
            throw new IllegalStateException("路线id不能为空");
        }
        if(CharSequenceUtil.isBlank(this.getTriggerStartTime())){
            throw new IllegalStateException("triggerStartTime不能为空");
        }
        if(CharSequenceUtil.isBlank(this.getTriggerEndTime())){
            throw new IllegalStateException("triggerEndTime不能为空");
        }
        if(this.getAlarmTimeInterval() == null ){
            throw new IllegalStateException("告警时间间隔不能为空");
        }
        if(this.getCarIds() == null ){
            throw new IllegalStateException("carIds不能为空");
        }

    }
}
