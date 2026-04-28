package com.swd.ljdw.function.pack.entity.pojo.phone;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class HistoryShareDTO {
    @ApiModelProperty(value = "车辆id", example = "456")
    private Long carId;
    @ApiModelProperty(value = "分享名称", example = "分享轨迹")
    private String name;
    @ApiModelProperty(value = "有效期（小时）", example = "24")
    private Integer hours;
}
