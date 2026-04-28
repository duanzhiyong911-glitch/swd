package com.swd.ljdw.user.entity.po;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Data
public class Customer {
    private Long cusId;
    private String cusName;
    private String password;
    private String nickName;
    private String email;
    private String address;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
