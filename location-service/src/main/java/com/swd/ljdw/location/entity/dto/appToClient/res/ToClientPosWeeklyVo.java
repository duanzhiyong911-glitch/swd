package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description C端APP-按周点位返参
 * @Author ZCone
 * @Since 2022/11/17 10:29
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPosWeeklyVo {

    @ApiModelProperty(value = "里程数，单位：m，数组格式：[0,0,0,0,0,0,0]，按周一到周日")
    private List<Integer> mileage;
}
