package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "MergeVoiceLogDto", description = "MergeVoiceLogDto")
public class MergeVoiceLogDto {
    @ApiModelProperty(value = "会话id")
    private String sessionId;
    @ApiModelProperty(value = "录音id")
    private String voiceId;
}
