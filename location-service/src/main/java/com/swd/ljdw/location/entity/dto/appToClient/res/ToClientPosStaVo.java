package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/17 16:25
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientPosStaVo {

    @ApiModelProperty(value = "总数")
    private Integer count;

    @ApiModelProperty(value = "总公里数")
    private Double totalMileage;

    @ApiModelProperty(value = "总停留次数")
    private Integer stops;

    @ApiModelProperty(value = "总超速次数")
    private Integer speeds;
}
