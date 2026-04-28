package com.swd.ljdw.multimedia.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author lrk
 * @date 2025/9/10
 */
@Data
public class VideoCalendarReq {

    @NotBlank
    @ApiModelProperty("指令流水号")
    private String serNO;

    @NotNull
    @ApiModelProperty("时区时差")
    private Integer timeZoneSecond;

    @NotBlank
    @ApiModelProperty("月份，yyyy-MM")
    private String month;

}
