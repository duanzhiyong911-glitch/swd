package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 21:03
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarRenewMsgReqDto {

    @ApiModelProperty("摘要id")
    private String detailId;

    @ApiModelProperty("页数")
    private Integer pageIndex = 1;

    @ApiModelProperty("页数大小")
    private Integer pageSize = 20;

}
