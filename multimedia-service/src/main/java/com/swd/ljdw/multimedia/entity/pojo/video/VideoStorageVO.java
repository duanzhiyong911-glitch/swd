package com.swd.ljdw.multimedia.entity.pojo.video;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class VideoStorageVO {
    @ApiModelProperty(value = "任务id")
    private String id;
    @ApiModelProperty(value = "设备名称")
    private String deviceName;
    @ApiModelProperty(value = "设备id")
    private Long deviceId;
    @ApiModelProperty(value = "通道号")
    private Integer channelNumber;
    @ApiModelProperty(value = "开始时间")
    private String startTime;
    @ApiModelProperty(value = "结束时间")
    private String endTime;
    @ApiModelProperty(value = "时长,单位: s")
    private Long durationTime;
    @ApiModelProperty(value = "文件上传状态")
    private Integer downloadStatus;
    @ApiModelProperty("下载地址")
    private String downloadUrl;
    @ApiModelProperty(value = "信息，主要记录失败原因")
    private String message;
    @ApiModelProperty(value = "创建人")
    private String userName;
    @ApiModelProperty(value = "创建人ID")
    private Long userId;
    @ApiModelProperty(value = "创建时间")
    private String createTime;
    private Long fkId;
    private Integer fkIdType;
}
