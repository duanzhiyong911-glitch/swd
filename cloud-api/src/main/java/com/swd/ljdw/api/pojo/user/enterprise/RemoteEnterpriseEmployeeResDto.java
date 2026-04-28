package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/6/27
 */
@Data
public class RemoteEnterpriseEmployeeResDto {
    private Long id;
    private Long entId;
    private Long employeeId;
    private Boolean subAlarm;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
