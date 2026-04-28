package com.swd.ljdw.user.entity.pojo.kingmed;

import lombok.Data;

/**
 * @Description 金域医学-每日调拨记录入参
 * @Author ZCone
 * @Since 2022/8/9 11:49
 */
@Data
public class AssetsDailyRecordDto {

    /**
     * 资产记录id
     */
    private Long recordId;
    /**
     * imei号
     */
    private String imei;
    /**
     * 记录日期（UTC+8）
     */
    private String recordDate;
    /**
     * 省份
     */
    private String province;
    /**
     * 城市
     */
    private String city;
    /**
     * 区县
     */
    private String district;
    /**
     * 比上日是否调拨
     */
    private Integer allocated;
    /**
     * 记录创建时间
     */
    private String createTime;
    /**
     * 记录更新时间
     */
    private String updateTime;
    /**
     * 记录开始日期
     */
    private String startDate;
    /**
     * 记录结束日期
     */
    private String endDate;
}
