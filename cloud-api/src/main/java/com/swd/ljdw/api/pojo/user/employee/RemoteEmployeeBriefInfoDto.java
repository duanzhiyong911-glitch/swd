package com.swd.ljdw.api.pojo.user.employee;

import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Data
public class RemoteEmployeeBriefInfoDto {
    private Long employeeId;
    private String userName;
    private String nickName;
    private Long entId;
    private Integer timeZone;
    private Integer subAlarm;
}
