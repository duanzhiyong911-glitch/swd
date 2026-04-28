package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 15:34
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarGroupReqDto {

    @ApiModelProperty(value = "目标用户编号")
    private Long targetUserId;
    @ApiModelProperty(value = "当前用户编号")
    private Long userId;
    @ApiModelProperty(value = "指定分组")
    private Integer carGroupId;
    @ApiModelProperty(value = "设备类型")
    private Integer machineTypeId;
    @ApiModelProperty(value = "多个设备类型id，用逗号隔开")
    private String machineTypeIds;
    @ApiModelProperty(value = "设备名称")
    private Integer machineName;
    @ApiModelProperty(value = "前缀匹配imei号")
    private String imei;
    @ApiModelProperty(value = "所有分组标志")
    private Boolean allGroupFlag;

}
