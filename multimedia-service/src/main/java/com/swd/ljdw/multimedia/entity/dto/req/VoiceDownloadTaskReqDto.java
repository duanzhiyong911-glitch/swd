package com.swd.ljdw.multimedia.entity.dto.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/6/28
 */
@Data
@ApiModel("新建录音下载任务")
public class VoiceDownloadTaskReqDto {
    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;
    @ApiModelProperty(value = "任务名称（不可包含斜杠/）", required = true)
    private String taskName;
    @ApiModelProperty(value = "录音下载时间范围开始时间（UTC） yyyy-MM-dd HH:mm", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime voiceStartTime;
    @ApiModelProperty(value = "录音下载时间范围结束时间（UTC） yyyy-MM-dd HH:mm", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime voiceEndTime;
}