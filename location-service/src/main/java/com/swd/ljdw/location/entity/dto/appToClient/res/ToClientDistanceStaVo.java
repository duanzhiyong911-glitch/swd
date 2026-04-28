package com.swd.ljdw.location.entity.dto.appToClient.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-行程统计返参实体
 * @Author ldy
 * @Since 2022/11/16 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientDistanceStaVo {

   
    @ApiModelProperty(value = "车辆id")
    private Long carId;
   
    @ApiModelProperty(value = "开始时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String startTime;
  
    @ApiModelProperty(value = "结束时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String endTime;
  
    @ApiModelProperty(value = "里程")
    private Integer mileage;
    
    @ApiModelProperty(value = "开始经度")
    private Double startLon;
   
    @ApiModelProperty(value = "开始纬度")
    private Double startLat;
  
    @ApiModelProperty(value = "结束经度")
    private Double endLon;

    @ApiModelProperty(value = "结束纬度")
    private Double endLat;

    @ApiModelProperty(value = "开始经度")
    private Double startLonC;

    @ApiModelProperty(value = "开始纬度")
    private Double startLatC;

    @ApiModelProperty(value = "结束经度")
    private Double endLonC;

    @ApiModelProperty(value = "结束纬度")
    private Double endLatC;

    @ApiModelProperty(value = "开始主油量")
    private Integer startOil;

    @ApiModelProperty(value = "结束主油量")
    private Integer endOil;

    @ApiModelProperty(value = "开始副油量")
    private Integer startOil1;

    @ApiModelProperty(value = "结束副油量")
    private Integer endOil1;

    @ApiModelProperty(value = "百公里油耗")
    private Integer fuelConsumption;
    
    @ApiModelProperty(value = "tempTime", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String tempTime;


    @ApiModelProperty(value = "平均速度")
    private Integer averageSpeed;

    @ApiModelProperty(value = "最大速度")
    private Integer maxSpeed;
}
