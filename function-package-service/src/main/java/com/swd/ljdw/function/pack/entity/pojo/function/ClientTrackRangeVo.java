package com.swd.ljdw.function.pack.entity.pojo.function;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 轨迹可查范围
 * @Author ZCone
 * @Since 2023/4/17 16:53
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientTrackRangeVo {

    @ApiModelProperty(value = "轨迹查询范围，单位：天")
    private Integer trackUsedDay;

}
