package com.swd.ljdw.location.entity.dto.mileage;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author lrk
 * @date 2025/9/17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MileageDayStaFullInfoDto extends MileageDayStaBaseInfoDto {

    /**
     * 超速次数
     */
    @ApiModelProperty(value = "超速次数")
    private Integer overSpeedCount;


    public MileageDayStaFullInfoDto(String day, Integer mileage, Integer stopCount, Double fuelConsumptionSum, Integer overSpeedCount) {
        super(day, mileage, stopCount, fuelConsumptionSum);
        this.overSpeedCount = overSpeedCount;
    }
}
