package com.swd.ljdw.user.entity.pojo;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/6/19
 */
@Data
public class PunchMsg {
    private String imei;
    private String cardNumber;
    private Integer punchType;
    private Integer punchMethod;
    private Integer punchStatus;
    private String punchTime;
    private Double lon;
    private Double lat;
    private Boolean reusePos;
}
