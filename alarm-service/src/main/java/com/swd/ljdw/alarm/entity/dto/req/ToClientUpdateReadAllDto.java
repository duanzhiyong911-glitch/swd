package com.swd.ljdw.alarm.entity.dto.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUpdateReadAllDto {



    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;
}
