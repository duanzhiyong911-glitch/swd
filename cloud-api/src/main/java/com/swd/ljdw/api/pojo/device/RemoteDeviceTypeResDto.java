package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/21 17:35
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteDeviceTypeResDto {

    @ApiModelProperty("是否属于设备类型：1.是 0.否")
    private Integer deviceType;

}
