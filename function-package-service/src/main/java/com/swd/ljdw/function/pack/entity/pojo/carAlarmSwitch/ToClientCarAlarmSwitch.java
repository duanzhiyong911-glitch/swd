package com.swd.ljdw.function.pack.entity.pojo.carAlarmSwitch;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-车辆平台告警开关实体
 * @Author ZCone
 * @Since 2022/11/12 15:19
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarAlarmSwitch {


    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "告警类型")
    private Integer type;

    @ApiModelProperty(value = "开关")
    private Boolean isOpen;

    @ApiModelProperty(value = "值")
    private String value;
}
