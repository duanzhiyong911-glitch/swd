package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/17 10:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarPosVo {

    @ApiModelProperty(value = "今日里程")
    private Integer todayMileages;

    @ApiModelProperty(value = "总里程")
    private Integer totalMileages;
}
