package com.swd.ljdw.api.pojo.location.mileage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 今日里程vo
 * @Author ZCone
 * @Since 2023/4/24 14:06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodayMileageVo {

    /**
     * 今日里程
     */
    private Integer todayMileage;

}
