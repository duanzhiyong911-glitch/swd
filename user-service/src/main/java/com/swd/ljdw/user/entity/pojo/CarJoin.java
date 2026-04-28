package com.swd.ljdw.user.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarJoin {

    private Long carId;
    private Long entId;
    private String imei;
    private Long carGroupId;
    private Integer machineType;
    private Long versionId;
    private String customExpireTime;
    private String createTime;
    private String updateTime;

}
