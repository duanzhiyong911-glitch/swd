package com.swd.ljdw.device.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 总里程修改日志
 * @Author ZCone
 * @Since 2022/10/22 14:22
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PositionTotalArchiveLog {

    /**
     * 车辆id
     */
    private Long carId;
    /**
     * imei号
     */
    private String imei;
    /**
     * 总里程
     */
    private Integer mileages;
    /**
     * 总超速次数
     */
    private Integer speeds;
    /**
     * 总停留次数
     */
    private Integer stops;
    /**
     * 创建时间
     */
    private String createTime;
    /**
     * 更新时间
     */
    private String updateTime;
}
