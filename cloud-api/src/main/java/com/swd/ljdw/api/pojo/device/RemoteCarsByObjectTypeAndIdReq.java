package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 15:53
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarsByObjectTypeAndIdReq {

    @ApiModelProperty("设备id列表")
    private List<Long> carIds;

    @ApiModelProperty("对象ID")
    private Long objectId;

    @ApiModelProperty("对象类型")
    private Integer objectType;

    @ApiModelProperty("查询条件")
    private String search;

}
