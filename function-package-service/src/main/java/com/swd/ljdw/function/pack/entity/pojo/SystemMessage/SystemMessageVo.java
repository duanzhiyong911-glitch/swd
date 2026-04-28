package com.swd.ljdw.function.pack.entity.pojo.SystemMessage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class SystemMessageVo {

    @ApiModelProperty("主键id")
    private String messageId;
    @ApiModelProperty("用户id")
    private Long userId;
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("设备imei号")
    private String imei;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("消息类型：1.订阅支付成功 2.订阅过期提醒")
    private Integer msgType;
    @ApiModelProperty("消息产生时间 （UTC yyyy-MM-dd HH:mm:ss）")
    private String msgTime;
    @ApiModelProperty("消息内容")
    private String msgContent;
    @ApiModelProperty("是否已读：1.已读 0.未读")
    private String isRead;
    @ApiModelProperty("业务订单号")
    private String busTradeNo;
    @ApiModelProperty("创建时间 （UTC yyyy-MM-dd HH:mm:ss）")
    private String createTime;
    @ApiModelProperty("更新时间 （UTC yyyy-MM-dd HH:mm:ss）")
    private String updateTime;

}
