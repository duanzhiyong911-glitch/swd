package com.swd.ljdw.user.entity.pojo.dto;

import com.swd.ljdw.user.entity.pojo.business.Page2Dto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DistanceStaDto extends Page2Dto {
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty("间隔时间")
    private Long intervalTime;
    @ApiModelProperty("里程")
    private Integer mileage;
    @ApiModelProperty("行驶时长")
    private Integer driveTime;
    @ApiModelProperty("语言")
    private String lang;
}
