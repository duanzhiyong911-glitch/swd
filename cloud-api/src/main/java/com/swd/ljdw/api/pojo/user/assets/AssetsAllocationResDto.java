package com.swd.ljdw.api.pojo.user.assets;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/8/8
 */
@Data
public class AssetsAllocationResDto {
    private Integer allocationId;
    private String imei;
    private String fromProvince;
    private String fromDate;
    private String toProvince;
    private String toDate;
    private String proprietary;
    private String assetsType;
    private String department;
    private String createTime;
    private String updateTime;

}