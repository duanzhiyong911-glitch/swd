package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 13:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarMaintenanceMsgResDto {

    @ApiModelProperty("车辆保养消息数量")
    private Integer carMaintenanceMsgCount;

}
