package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *  查询录音对应的日期Vo
 * @author LiuYadai
 * @date 2022/02/10
 */
@Data
@ApiModel("录音存在响应实体")
public class VoiceExistDto {

    /** 存在录音文件的日期 格式：yyyy-MM-dd */
    @ApiModelProperty("存在录音文件的日期 格式：yyyy-MM-dd")
    private String dayTime;
    /** 当天第一条录音id */
    @ApiModelProperty("当天第一条录音id")
    private String voiceId;

    public VoiceExistDto() {
    }

    public VoiceExistDto(String dayTime, String voiceId) {
        this.dayTime = dayTime;
        this.voiceId = voiceId;
    }
}
