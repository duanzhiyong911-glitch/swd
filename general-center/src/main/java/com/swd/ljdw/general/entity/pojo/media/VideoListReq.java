package com.swd.ljdw.general.entity.pojo.media;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@ApiModel("视频回放资源列表请求入参")
@Data
public class VideoListReq {

    @ApiModelProperty(value = "设备imei", required = true)
    private String deviceId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "密钥", required = true)
    private String key;
}
