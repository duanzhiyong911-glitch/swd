package com.swd.ljdw.multimedia.entity.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("分享录音响应实体")
public class VoiceShareVo {
    @ApiModelProperty("录音url")
    String voiceUrl;

    @ApiModelProperty("录音转换后url")
    String voiceConvertUrl;

    public VoiceShareVo(String voiceUrl) {
        this.voiceUrl = voiceUrl;
    }
}
