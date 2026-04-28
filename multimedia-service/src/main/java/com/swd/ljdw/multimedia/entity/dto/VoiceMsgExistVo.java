package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  查询录音指令对应的录音文件所在的日期Vo
 * @author LiuYadai
 * @date 2022/02/09
 */
@Data
@ApiModel("录音消息存在请求响应实体")
public class VoiceMsgExistVo {

    /** 存在录音文件的录音指令的日期 格式：yyyy-MM-dd */
    @ApiModelProperty("存在录音文件的录音指令的日期")
    private String dayTime;
    /** 当天第一条存有录音文件的录音指令id */
    @ApiModelProperty("当天第一条存有录音文件的录音指令id")
    private Long voiceMessageId;

    public VoiceMsgExistVo() {
    }

    public VoiceMsgExistVo(String dayTime, Long voiceMessageId) {
        this.dayTime = dayTime;
        this.voiceMessageId = voiceMessageId;
    }
}
