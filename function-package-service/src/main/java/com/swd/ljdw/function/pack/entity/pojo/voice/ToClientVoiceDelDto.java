package com.swd.ljdw.function.pack.entity.pojo.voice;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-  删除语音  入参实体
 * @Author ldy
 * @Since 2022/11/24 21:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientVoiceDelDto {

    @ApiModelProperty(value = "录音id,道号隔开")
    private String voiceIds;
}
