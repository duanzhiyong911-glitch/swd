package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("音视频资源列表请求入参")
@Data
public class VideoListResultReq {

    @ApiModelProperty(value = "指令序列号", required = true)
    private String serNO;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "密钥", required = true)
    private String key;
}
