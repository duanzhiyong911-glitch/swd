package com.swd.ljdw.api.pojo.user.department;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/6/27
 */
@Data
public class RemoteDepartmentEmployeeResDto {
    private Long id;
    private Long deptId;
    private Long employeeId;
    private Boolean subAlarm;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
