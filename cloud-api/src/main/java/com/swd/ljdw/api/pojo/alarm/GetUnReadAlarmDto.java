package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Data
public class GetUnReadAlarmDto {
    private Integer userType;
    private Long userId;
}
