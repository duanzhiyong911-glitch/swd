package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 13:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarRemindMsgResDto {

    @ApiModelProperty("车辆提醒消息数量")
    private Integer carRemindMsgCount;

}
