package com.swd.ljdw.location.entity.dto.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/9/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MileageDayStaBaseInfoDto {

    /**
     * 天
     */
    @ApiModelProperty(value = "天")
    private String day;

    /**
     * 里程总和
     */
    @ApiModelProperty(value = "里程总和(米)")
    private Integer mileage;

    /**
     * 停车次数
     */
    @ApiModelProperty(value = "停车次数")
    private Integer stopCount;

    /**
     * 总油耗
     */
    @ApiModelProperty(value = "总油耗")
    private Double fuelConsumptionSum;

    public static MileageDayStaBaseInfoDto buildEmpty(String day) {
        return MileageDayStaBaseInfoDto.builder().day(day).mileage(0).stopCount(0).fuelConsumptionSum(-1D).build();
    }

}
