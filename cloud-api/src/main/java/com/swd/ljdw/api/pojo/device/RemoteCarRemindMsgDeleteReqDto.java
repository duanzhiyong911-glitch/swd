package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 * 车辆提醒消息批量删除请求实体
 */
@Data
public class RemoteCarRemindMsgDeleteReqDto {
    @ApiModelProperty(value = "车辆提醒消息id,id之间逗号隔开")
    private String ids;
    @ApiModelProperty(value = "用户id")
    private Long userId;
    @ApiModelProperty(value = "用户类型")
    private Integer userType;
}
