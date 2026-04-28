package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientTrackRangeVo {

    @ApiModelProperty(value = "轨迹查询范围，单位：天")
    private Integer trackUsedDay;

}
