package com.swd.ljdw.protocol.protoIridium.entity;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;
import java.util.Set;

/**
 * @author ch
 */
@Data
@Builder
@Accessors(chain = true)
public class ContentData {
    /**
     * 是否是有效数据包
     */
    private Boolean isValidPacket;
    /**
     * 数据时间
     */
    private String dataTime;
    /**
     * 纬度
     */
    private String latitude;
    /**
     * 经度
     */
    private String longitude;
    /***
     * 速度
     */
    private String speed;
    /**
     * 方向
     */
    private Integer direction;
    /**
     * 报警
     */
    private Set<Integer> alarmSet;


    /**
     * 卫星模组id
     */
    private String satelliteId;

    /**
     * 状态
     */
    private Set<Integer> statusSet;

    /**
     * 扩展数据
     */
    private Map<String, String> exDataMap;

}
