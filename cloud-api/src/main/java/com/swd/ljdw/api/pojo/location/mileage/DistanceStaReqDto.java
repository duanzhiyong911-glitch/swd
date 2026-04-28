package com.swd.ljdw.api.pojo.location.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DistanceStaReqDto {
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("地图类型")
    private Integer mapType;
    @ApiModelProperty("间隔时间")
    private Long intervalTime;
    @ApiModelProperty("里程")
    private BigDecimal mileage;
    @ApiModelProperty("行驶时长")
    private Integer driveTime;
    @ApiModelProperty("语言")
    private String lang;
    @ApiModelProperty("页数，默认20")
    private Integer pageSize = 20;

    @ApiModelProperty("页码，默认1")
    private Integer pageIndex = 1;

    @ApiModelProperty("开始时间, 例如：2023-02-22 09:18:05")
    private String startTime;

    @ApiModelProperty("结束时间, 例如：2023-02-22 09:18:05")
    private String endTime;

    private Integer offset;
    
    @ApiModelProperty(value = "token, 仅用于对外api")
    private String token;
}
