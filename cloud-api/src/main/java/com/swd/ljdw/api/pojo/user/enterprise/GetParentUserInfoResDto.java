package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2025/6/11
 */
@Data
public class GetParentUserInfoResDto {
    private Long entId;
    private Long parentId;
    private Integer entType;
    private String userName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String entName;
    private String linkMan;
    private String phone;
    private String email;
    private String address;
    private String imageUrl;
    private String remark;
    private Boolean subAlarm;
    private Integer status;
    private Integer timeZone;
    private String lang;
    private String parentLink;
}
