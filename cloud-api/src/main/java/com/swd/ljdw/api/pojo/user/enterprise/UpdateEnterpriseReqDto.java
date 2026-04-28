package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2025/6/10
 */
@Data
public class UpdateEnterpriseReqDto {
    /** enterprise */
    private Long entId;
    private Integer entType;
    private String entName;
    private String phone;
    private String linkMan;
    private String email;
    private String address;
    private String remark;
    private Integer status;
    private LocalDateTime updateTime;

    /** employee */
    private Integer subAlarm;
}
