package com.swd.ljdw.api.pojo.user.employee;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EmployeeVo {
    private Long employeeId;
    private String userName;
    private String password;
    private Long entId;
    private String nickName;
    private String phone;
    private String email;
    private String linkMan;
    private String address;
    private String postcode;
    private String imageUrl;
    private String remark;
    private Integer status;
    private Integer timeZone;
    private String lang;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
