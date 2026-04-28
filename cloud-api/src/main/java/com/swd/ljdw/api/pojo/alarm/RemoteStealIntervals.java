package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description RemoteStealIntervals
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoteStealIntervals {
    /**
     * 主键id
     */
    private Long id;
    
    /**
     * 设备imei号
     */
    private String imei;
    
    /**
     * 邮箱号码：0 总油箱，1 主油箱，2 副油箱1号
     */
    private Integer oilNum;
    
    /**
     * 油量变化总量
     */
    private Double volume;
    
    /**
     * UTC0 偷油开始时间（"yyyy-MM-dd HH-mm-ss"）
     */
    private String startTime;
    
    /**
     * UTC0 偷油结束时间（"yyyy-MM-dd HH-mm-ss"）
     */
    private String endTime;
    
    /**
     * 油量变化总时长（s）
     */
    private Long totalRefuelTimes;
    
    /**
     * 初始油量
     */
    private Double startOil;
    
    /**
     * 结束油量
     */
    private Double endOil;
    
    /**
     * 原始经度
     */
    private Double lon;
    
    /**
     * 原始纬度
     */
    private Double lat;
    
    /**
     * 结束经度
     */
    private Double endLon;
    
    /**
     * 结束纬度
     */
    private Double endLat;
    
    /**
     * 油量状态：1 加油，2 偷油
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private String createTime;
    
    /**
     * 更新时间
     */
    private String updateTime;
    
    private static final long serialVersionUID = 1L;
}
