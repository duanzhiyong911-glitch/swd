package com.swd.ljdw.api.pojo.user.assets;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class AssetsDailyRecordReqDto {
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