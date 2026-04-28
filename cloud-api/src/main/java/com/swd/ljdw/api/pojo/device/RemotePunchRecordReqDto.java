package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 15:12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePunchRecordReqDto {

    @ApiModelProperty(value = "设备类型集合")
    List<Integer> machineTypes;

    @ApiModelProperty(value = "组织id")
    private Long entId;

//    @ApiModelProperty(value = "用户类型")
//    private Integer userType;

    @ApiModelProperty(value = "是否激活")
    private Boolean active;

    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlag;

    @ApiModelProperty(value = "车辆分组id")
    private Integer groupId;

}
