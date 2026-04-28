package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Data
public class CarAlarmPageCountDto {
    private Long userId;
    private Integer userType;
    private Boolean isNew;
}
