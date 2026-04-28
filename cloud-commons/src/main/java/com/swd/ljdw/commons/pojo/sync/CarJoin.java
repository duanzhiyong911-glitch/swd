package com.swd.ljdw.commons.pojo.sync;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Description CarJoin
 * @Author wangyi
 * @Date 2025-01-18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarJoin {
    private Long carId;
    private Long entId;
    private String imei;
    private Long carGroupId;
    private Long versionId;
    private Integer machineType;
    private LocalDateTime customExpireTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
