package com.swd.ljdw.device.entity.po;

import lombok.Data;

import java.io.Serializable;

/**
 * @author admin
 */
@Data
public class ExpireMsg implements Serializable {

    private static final long serialVersionUID = 3819377173438130231L;
    private Long carId;

    private Integer expireDay;
    /**
    * 用户到期时间
    */
    private String serviceTime;
    /**
    * 平台到期时间
    */
    private String platformTime;

    /**
    * 创建时间
    */
    private String createTime;

    private String detailId;
}
