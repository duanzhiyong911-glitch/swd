package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 13:49
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RemoteCarMaintenanceMsgReqDto {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("是否已读：1.是 0.否")
    private Boolean readFlag;

}
