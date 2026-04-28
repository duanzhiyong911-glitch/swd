package com.swd.ljdw.device.entity.pojo.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

/**
 * @author admin
 */
@Data
@AllArgsConstructor
public class CarClusterVo implements Serializable {

    private static final long serialVersionUID = 3603746270966573521L;

    /**
     * 对象id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long objectId;
    /**
     * 对象类型 1.组织 2.部门
     */
    private Integer objectType;
    /** 经度 */
    private Double lon;
    /** 纬度 */
    private Double lat;
    /** 经度 */
    private Double lonc;
    /** 纬度 */
    private Double latc;
    /**
     * 全部数量
     */
    private Integer amount;

    /** 在线数量 */
    private Integer onlineCount;

    /** 离线数量 */
    private Integer offlineCount;


}
