package com.swd.ljdw.device.entity.po;

import lombok.Data;

@Data
public class CarUpgrade {
    
    private Long id;
    /** 操作客户id */
    private Long operateEntId;
    /** 操作客户姓名 */
    private String operateEntName;
    /** 操作用户id */
    private Long operateUserId;
    /** 操作用户姓名 */
    private String operateUserName;
    /** 升级设备数量 */
    private Integer upgradeCount;
    /** 创建时间 */
    private String createTime;
    /** 更新时间 */
    private String updateTime;

}
