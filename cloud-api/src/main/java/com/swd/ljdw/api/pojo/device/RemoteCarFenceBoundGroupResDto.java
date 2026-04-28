package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 15:21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarFenceBoundGroupResDto {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("对象ID")
    private Long objectId;

    @ApiModelProperty("设备数量")
    private Integer carNum;

    @ApiModelProperty("用户昵称")
    private String name;

    @ApiModelProperty("carId")
    private Long carId;

    @ApiModelProperty("entId")
    private Long entId;

    @ApiModelProperty("deptId")
    private Long deptId;
}
