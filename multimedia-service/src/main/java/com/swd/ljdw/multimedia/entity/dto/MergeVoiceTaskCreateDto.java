package com.swd.ljdw.multimedia.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class MergeVoiceTaskCreateDto {
    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("录音ids")
    private List<String> voiceIds;

    @ApiModelProperty("imei")
    private String imei;
}
