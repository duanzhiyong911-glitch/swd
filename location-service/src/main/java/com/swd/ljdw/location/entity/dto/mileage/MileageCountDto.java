package com.swd.ljdw.location.entity.dto.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/9/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MileageCountDto {

    /*
     * 总超速次数
     */
    @ApiModelProperty(value = "总超速次数")
    private Integer totalOverSpeedCount;
    /**
     * 总油耗
     */
    @ApiModelProperty(value = "总油耗")
    private Double totalFuelConsumptionSum;

    /**
     * 总停留次数
     */
    @ApiModelProperty(value = "总停留次数")
    private Integer totalStopCount;

    /**
     * 总公里
     */
    @ApiModelProperty(value = "总公里(KM)")
    private Double totalMileage;

    /**
     * 总里程
     */
    @ApiModelProperty(value = "总里程(M)")
    private Double totalMileageMeter;

    /**
     * 运动时长
     */
    @ApiModelProperty(value = "运动时长")
    private Long totalSportTime;

}
