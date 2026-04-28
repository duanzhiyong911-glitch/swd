package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 15:00
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarsByUserIdPageReqDto {

    @ApiModelProperty("对象id")
    private Long objectId;

    @ApiModelProperty("对象类型")
    private Integer objectType;

    @ApiModelProperty("车辆分组id")
    private Long carGroupId;

    @ApiModelProperty("页数")
    private Integer pageIndex;

    @ApiModelProperty("页数大小")
    private Integer pageSize;

    @ApiModelProperty("是否激活")
    private Boolean active;

}
