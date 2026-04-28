package com.swd.ljdw.multimedia.entity.dto.res;

import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.ToStringSerializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/6/28
 */
@Data
@ApiModel("录音下载任务")
public class VoiceDownloadTaskResDto {
    @ApiModelProperty("录音下载任务id")
    @JSONField(serializeUsing = ToStringSerializer.class)
    @JsonSerialize(using = com.fasterxml.jackson.databind.ser.std.ToStringSerializer.class)
    private Long id;
    @ApiModelProperty("车辆id")
    @JSONField(serializeUsing = ToStringSerializer.class)
    @JsonSerialize(using = com.fasterxml.jackson.databind.ser.std.ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("录音下载时间范围开始时间（UTC）")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime voiceStartTime;
    @ApiModelProperty("录音下载时间范围结束时间（UTC）")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime voiceEndTime;
    @ApiModelProperty("任务状态（1: 执行中 2: 已完成 3: 执行失败）")
    private Integer taskStatus;
    @ApiModelProperty("任务文件url")
    private String url;
    @ApiModelProperty("任务创建时间（UTC）")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @ApiModelProperty("任务更新时间（UTC）")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    @ApiModelProperty("过期剩余天数,0代表当天过期")
    private Integer remainingDays;
}
