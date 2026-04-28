package com.swd.ljdw.alarm.entity.dto.mid;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description C端APP-告警消息全部更新已读 入参
 * @Author ZCone
 * @Since 2023/5/8 18:45
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ToClientReadAllDto {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("告警类型")
    private Integer alarmType;
}
