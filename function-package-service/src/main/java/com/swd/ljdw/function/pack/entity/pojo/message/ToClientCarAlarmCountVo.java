package com.swd.ljdw.function.pack.entity.pojo.message;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-车辆告警数量返参
 * @Author ZCone
 * @Since 2022/11/17 16:01
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarAlarmCountVo {

    @ApiModelProperty(value = "报警次数")
    private Long totalCount;

    @ApiModelProperty(value = "报警类型总数")
    private Long alarmTypeCount;

}
