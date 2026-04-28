package com.swd.ljdw.api.pojo.function.pack;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@Builder
public class RemoteSystemMessageDto {

    @ApiModelProperty("主键id")
    private Long id;
    @ApiModelProperty("用户id")
    private Long userId;
    @ApiModelProperty("设备id")
    private Long carId;
    @ApiModelProperty("设备imei号")
    private String imei;
    @ApiModelProperty("设备名称")
    private String machine_name;
    @ApiModelProperty("消息类型：1.订阅支付成功 2.订阅到期提醒 3.订阅过期提醒 4.订阅续订成功 5.订阅续订失败")
    private Integer msg_type;
    @ApiModelProperty("消息产生时间（UTC）")
    private String msg_time;
    @ApiModelProperty("消息内容")
    private String msg_content;
    @ApiModelProperty("是否已读：1.已读 0.未读")
    private Integer isRead;
    @ApiModelProperty("逻辑删除：1.已删除 0.未删除")
    private Integer deleted;
    @ApiModelProperty("业务订单号")
    private String busTradeNo;
    @ApiModelProperty("创建时间")
    private String create_time;
    @ApiModelProperty("更新时间")
    private String update_time;

}
