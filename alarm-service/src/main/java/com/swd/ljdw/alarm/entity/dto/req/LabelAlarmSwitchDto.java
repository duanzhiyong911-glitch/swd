package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description LabelAlarmSwitchDto
 * @Author wangyi
 * @Date 2024-08-14
 */
@Data
public class LabelAlarmSwitchDto {

    @ApiModelProperty(value = "标签告警列表")
    private List<LabelAlarmSwitch> labelAlarmSwitch;
}
