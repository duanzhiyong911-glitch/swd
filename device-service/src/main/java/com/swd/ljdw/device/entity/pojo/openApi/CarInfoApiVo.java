package com.swd.ljdw.device.entity.pojo.openApi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CarInfoApiVo {
    /** 车牌号 */
    @ApiModelProperty(value = "车牌号")
    private List<String> carNos;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "组织ID")
    private Long userId;

    /** 用户类型*/
    @ApiModelProperty(value = "用户类型")
    private Integer userType;

}
