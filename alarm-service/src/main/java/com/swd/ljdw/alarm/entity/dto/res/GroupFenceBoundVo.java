package com.swd.ljdw.alarm.entity.dto.res;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 围栏关联 用户分组
 * @Date: 2021/2/20  11:31
 */
@Data
public class GroupFenceBoundVo {
    //todo 用户层级改造未确定
    @ApiModelProperty("用户ID，以前版本已废弃, 现在使用的是objectId")
    private Long userId;

    @ApiModelProperty("对象ID，组织/部门/个人")
    private Long objectId;

    /**绑定车的数量*/
    @ApiModelProperty("绑定车的数量")
    private Integer carNum;

    /**组织/*/
    @ApiModelProperty("组织/部门/个人")
    private String name;

    /**绑定的车辆*/
    @ApiModelProperty("绑定的车辆")
    private List<CarVo> boundCars;
}
