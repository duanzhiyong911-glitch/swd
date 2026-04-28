package com.swd.ljdw.general.entity.api.taobao;

import lombok.Data;

/**
 * @Description 轨迹详情
 * @Author ZCone
 * @Since 2022/6/1 16:45
 */
@Data
public class TrackDetail {

    /**
     * 位置采集时间
     */
    private String collection_time;

    /**
     * 当前位置经度
     */
    private Double longitude;

    /**
     * 当前位置纬度
     */
    private Double latitude;

    /**
     * 当前⾏驶速度(km/h)
     */
    private Double speed;

    /**
     * 当前地理位置
     */
    private String location;

    /**
     * 事件类型
     */
    private String event_type;
}
