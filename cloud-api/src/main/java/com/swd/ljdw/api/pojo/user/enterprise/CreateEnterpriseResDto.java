package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2025/6/9
 */
@Data
public class CreateEnterpriseResDto {
    private Long entId;
    private Long parentId;
    private String entName;
    private String userName;
    private String password;
    private Integer entType;
    private String linkMan;
    private String phone;
    private String address;
    private String email;
    private String remark;
    private String parentLink;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
