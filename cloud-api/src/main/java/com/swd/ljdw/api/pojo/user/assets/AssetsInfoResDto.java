package com.swd.ljdw.api.pojo.user.assets;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/8/8
 */
@Data
public class AssetsInfoResDto {

    private Integer assetsId;
    private String imei;
    private String assetsName;
    private String proprietary;
    private String assetsType;
    private String department;
    private String producer;
    private String models;
    private String createTime;
    private String updateTime;

}
