package com.swd.ljdw.device.entity.pojo.openApi.zison;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 长沙德尚对外api-接口返参
 * @Author ZCone
 * @Since 2023/3/9 14:57
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ZiSonCarVO {

    /**
     * 车辆id
     */
    private String imei;

    /**
     * 今日里程
     */
    private Integer todayMileages;

    /**
     * 总里程
     */
    private Integer totalMileages;

}
