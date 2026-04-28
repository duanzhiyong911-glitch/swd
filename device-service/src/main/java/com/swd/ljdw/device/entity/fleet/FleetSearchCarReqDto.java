package com.swd.ljdw.device.entity.fleet;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 14:37
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FleetSearchCarReqDto {

    @ApiModelProperty("是否包含下级")
    private Boolean recursion;

    @ApiModelProperty("昵称,包括imei，车牌号，设备名")
    @NotNull
    private String name;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    @ApiModelProperty("组织ID，填了就查询这个组织下的设备")
    private Long entId;


}
