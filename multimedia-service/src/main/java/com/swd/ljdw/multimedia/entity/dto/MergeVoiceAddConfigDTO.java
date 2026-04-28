package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MergeVoiceAddConfigDTO {
    /**
     * carId
     */
    @ApiModelProperty(value = "carId")
    private Long carId;
    /**
     * 合并录音时长配置
     */
    @ApiModelProperty(value = "合并录音时长配置")
    private Long mergeVoiceTimeConfig;
}
