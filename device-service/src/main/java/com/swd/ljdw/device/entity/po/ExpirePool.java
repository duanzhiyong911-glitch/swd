package com.swd.ljdw.device.entity.po;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
public class ExpirePool implements Serializable {

    private static final long serialVersionUID = -2303286556651240082L;
    private Long carId;

    private String imei;
    /**
    * 正数 ： 距离到期时间， 负数：过期天数
    */
    private Integer expireDay;
    /**
    * 更新时间
    */
    private String updateTime;

    /** 用户到期时间 */
    private String customExpireTime;
    /** 到期时间 */
    private String serviceTime;

    public ExpirePool(Long carId, String imei, Integer expireDay, String updateTime, String customExpireTime, String serviceTime) {
        this.carId = carId;
        this.imei = imei;
        this.expireDay = expireDay;
        this.updateTime = updateTime;
        this.customExpireTime = customExpireTime;
        this.serviceTime = serviceTime;
    }
}
