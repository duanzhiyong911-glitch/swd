package com.swd.ljdw.device.entity.pojo.rollCall;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("定位监控-车辆信息-分组")
public class RollCallGroupVo {

    @ApiModelProperty("车辆分组id")
    private Long carGroupId;

    @ApiModelProperty("车辆分组名称")
    private String carGroupName;

    @ApiModelProperty("车辆信息列表")
    private List<RollCallCarsVo> rollCallCarsVos;

    public RollCallGroupVo(Long carGroupId) {
        this.carGroupId = carGroupId;
    }

}
