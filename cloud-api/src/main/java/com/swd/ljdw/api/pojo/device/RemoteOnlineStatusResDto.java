package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/21 15:14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteOnlineStatusResDto {

    @ApiModelProperty("状态（在线/离线/未激活）数量")
    private Integer statusCount;

}
