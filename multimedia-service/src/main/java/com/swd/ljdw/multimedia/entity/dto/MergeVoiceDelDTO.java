package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MergeVoiceDelDTO {
    /**
     * carId
     */
    @ApiModelProperty(value = "carId")
    private Long carId;
    /**
     * 合并录音时长配置
     */
    @ApiModelProperty(value = "合并录音时长配置")
    private List<String> voiceIds;
}
