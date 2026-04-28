package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取录音列表（仅录音文件）返参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientVoiceVo {

    @ApiModelProperty(value = "语音id")
    private String voiceId;

    @ApiModelProperty(value = "imei")
    private String imei;

    @ApiModelProperty(value = "接收时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String recTime;

    @ApiModelProperty(value = "状态 0：未读 1：已读")
    private Integer state;

    @ApiModelProperty(value = "url")
    private String url;

    @ApiModelProperty(value = "语音内容")
    private byte[] voiceContent;

    @ApiModelProperty(value = "录音时长")
    private Integer duration;

    @ApiModelProperty(value = "录音标识：0是默认值，1是声音包，2是空包")
    private Integer voiceIdentification;

    @ApiModelProperty(value = "录音品质：0普通录音，1高清录音")
    private Integer voiceQuality;
}
