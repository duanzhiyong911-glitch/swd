package com.swd.ljdw.function.pack.entity.pojo.message;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取APP 消息状态 返参
 * @Author ldy
 * @Since 2022/11/24 19:01
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserMsgVo {


    @ApiModelProperty(value = "指令消息")
    private Boolean orderMsg;

    @ApiModelProperty(value = "录音消息")
    private Boolean voiceMsg;

    @ApiModelProperty(value = "查询最新一条的告警")
    private Boolean alarmMsg;

    @ApiModelProperty(value = "好友消息")
    private Boolean friendsMsg;

}
