package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lrk
 * @date 2025/9/11
 */
@Data
public class VideoListReq {

    @NotBlank
    @ApiModelProperty("开始时间，yyyy-MM-dd HH:mm:ss，当地时间一天的开始")
    private String startTime;

    @NotBlank
    @ApiModelProperty("结束时间，yyyy-MM-dd HH:mm:ss，当地时间一天的结束")
    private String endTime;

    @NotBlank
    @ApiModelProperty("设备ID")
    private Long carId;

    @NotNull
    @ApiModelProperty("时区时差")
    private Integer timeZoneSecond;

}
