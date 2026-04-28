package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author admin
 * 车辆提醒消息批量更新已读请求实体
 */
@Data
public class RemoteCarRemindMsgUpdateReqDto {
    @ApiModelProperty(value = "提醒消息id列表")
    private List<String> ids;
    @ApiModelProperty(value = "用户id")
    private Long userId;
    @ApiModelProperty(value = "用户类型")
    private Integer userType;
}
