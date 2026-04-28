package com.swd.ljdw.api.pojo.device;

import com.swd.ljdw.commons.pojo.User;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/26 10:50
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarTransferReqDto {

    @ApiModelProperty("用户")
    private User user;

    @ApiModelProperty("目标用户id")
    private Long targetUserId;

    @ApiModelProperty("车辆id列表")
    private List<Long> carIds;

}
