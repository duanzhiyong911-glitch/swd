package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通用消息req
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CommomMsgReqDto extends CommonBaseReq {
    @ApiModelProperty("true: 已读， false 未读")
    private Boolean readFlag;
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("提醒状态 1：首次达到100km， 2： 达到指定里程， 3：邮箱设定前3天，4到达邮箱指定日期")
    private String state;
}
