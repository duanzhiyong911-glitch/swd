package com.swd.ljdw.api.pojo.device;

import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ToString
public class RemoteCarStaVo {
    /** 车辆id */
    private Long carId;
    /** 车牌号 */
    private String carNO;
    /** IMEI */
    private String imei;
    /** 用户id */
    private Long userId;
    /** 设备名称 */
    private String machineName;
    /** 代理商名称 */
    private String userName;
    /** sim卡号 */
    private String simNO;
    /** 设备类型 */
    private Integer machineType;
    /** 激活时间 */
    private String joinTime;
    /** 平台时间 */
    private String platformTime;
    /** 用户时间 */
    private String serviceTime;
    /** 服务状态 */
    private Integer serviceState;
    /** 时间 */
    private String dataDt;
    /**组名*/
    private String name;
    /**组ID*/
    private Integer carGroupId;
    /**状态*/
    private CarStatusDto carStatus;
    /**全部分组*/
    private List<CarGroup> carGroups;
    /** 部门id */
    private Long deptId;
    /** pointDt */
    private String pointDt;
    /** 经度 */
    private Double lon;
    /** 纬度 */
    private Double lat;
}
