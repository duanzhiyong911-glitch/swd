package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 回收站录音删除vo
 * @Author ZCone
 * @Since 2023/6/14 16:07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientVoiceDeletedVo {

    @ApiModelProperty("录音id")
    private String voiceId;

    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("接收时间")
    private String recTime;

    @ApiModelProperty("状态 0：未读 1：已读")
    private Integer state;

    @ApiModelProperty("录音时长，单位：s")
    private Integer duration;

    @ApiModelProperty("录音标识：0是默认值，1是声音包，2是空包")
    private Integer voiceIdentification;

    @ApiModelProperty("录音品质：0普通录音，1高清录音")
    private Integer voiceQuality;

    @ApiModelProperty("逻辑删除：1.是 0.否")
    private Integer deleted;

    @ApiModelProperty("距离还有多少天删除，单位：天")
    private Integer deleteDay;


}
