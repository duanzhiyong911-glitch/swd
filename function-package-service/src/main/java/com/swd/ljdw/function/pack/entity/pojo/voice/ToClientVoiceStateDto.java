package com.swd.ljdw.function.pack.entity.pojo.voice;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-录音状态入参
 * @Author ZCone
 * @Since 2022/12/1 13:42
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientVoiceStateDto {

    @ApiModelProperty(value = "录音id")
    private String voiceId;

    @ApiModelProperty(value = "状态")
    private Integer state;
}
