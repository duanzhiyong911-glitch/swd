package com.swd.ljdw.api.pojo.device.api;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class RemoteCarInfoApiVo {
    /** 车牌号 */
    @ApiModelProperty(value = "车牌号")
    private List<String> carNos;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    /** 用户类型*/
    @ApiModelProperty(value = "用户类型")
    private Integer userType;

}
