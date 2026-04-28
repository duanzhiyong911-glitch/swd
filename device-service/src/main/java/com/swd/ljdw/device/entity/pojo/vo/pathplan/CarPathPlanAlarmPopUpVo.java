package com.swd.ljdw.device.entity.pojo.vo.pathplan;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 车辆弹窗显示
 * */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CarPathPlanAlarmPopUpVo {
    @ApiModelProperty("告警类型")
    private Integer alarmType;
    @ApiModelProperty("路径规划告警id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pathPlanAlarmId;
    @ApiModelProperty("路径id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pathPlanId;
    @ApiModelProperty("路径名称")
    private String pathPlanName;
}
