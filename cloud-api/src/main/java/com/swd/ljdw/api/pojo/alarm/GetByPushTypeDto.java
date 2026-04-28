package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/10/27
 */
@Data
public class GetByPushTypeDto {
    private Long fkId;
    private Integer fkIdType;
    private Integer pushType;
}
