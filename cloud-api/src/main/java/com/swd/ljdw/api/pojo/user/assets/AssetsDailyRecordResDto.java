package com.swd.ljdw.api.pojo.user.assets;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/8/5
 */
@Data
public class AssetsDailyRecordResDto {
    private Integer recordId;
    private String imei;
    private String recordDate;
    private String province;
    private String city;
    private String district;
    private Integer allocated;
    private String createTime;
    private String updateTime;

}