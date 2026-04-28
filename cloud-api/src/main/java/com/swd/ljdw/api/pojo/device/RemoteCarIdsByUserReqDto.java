package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/24 11:27
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarIdsByUserReqDto {

    @ApiModelProperty("对象id")
    private Long objectId;

    @ApiModelProperty("对象类型")
    private Integer objectType;

    @ApiModelProperty("查询条件：carNo/imei")
    private String searchValue;

    @ApiModelProperty("是否包含下级")
    private Boolean includeChild;

}
