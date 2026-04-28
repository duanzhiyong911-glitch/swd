package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.commons.pojo.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/21 15:15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteOnlineStatusReqDto {

    @ApiModelProperty("用户")
    private User user;

    @ApiModelProperty("目标用户编号 优先级最高")
    private Long targetUserId;

    @ApiModelProperty("是否包含下级")
    private Boolean subFlage;

    @ApiModelProperty("设备状态 1：在线 2：离线 3：未激活")
    private Integer status;

}
