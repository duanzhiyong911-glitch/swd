package com.swd.ljdw.user.entity.pojo.kingmed;

import lombok.Data;

/**
 * @Description 金域医学-调拨记录返参
 * @Author ZCone
 * @Since 2022/8/9 11:48
 */
@Data
public class AssetsAllocationVo {

    /**
     * 调拨id
     */
    private Long allocationId;
    /**
     * imei号
     */
    private String imei;
    /**
     * 调出省份
     */
    private String fromProvince;
    /**
     * 调出日期（UTC+8）
     */
    private String fromDate;
    /**
     * 调入省份
     */
    private String toProvince;
    /**
     * 调入日期（UTC+8）
     */
    private String toDate;
    /**
     * 产权归属
     */
    private String proprietary;
    /**
     * 设备类型
     */
    private String assetsType;
    /**
     * 归属部门
     */
    private String department;
    /**
     * 记录创建时间
     */
    private String createTime;
    /**
     * 记录更新时间
     */
    private String updateTime;
    /**
     * 记录日期（UTC+8）
     */
    private String recordDate;
    /**
     * 省份
     */
    private String province;
    /**
     * 比上日是否调拨
     */
    private Integer allocated;
}
