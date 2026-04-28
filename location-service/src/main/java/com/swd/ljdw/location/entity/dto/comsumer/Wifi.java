package com.swd.ljdw.location.entity.dto.comsumer;

import lombok.Data;

import java.util.Date;

@Data
public class Wifi {


    /**
     * 6字节转成long的数值
     */
    private Long wifiId;
    /**
     * 经度
     */
    private Double lon;
    /**
     * 纬度
     */
    private Double lat;
    /**
     * 信号强度
     */
    private Integer lev;

    private Date createTime;
    /**
     * 是否定制，1：是，0：否
     */
    private Integer customize;

}
