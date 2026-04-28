package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/21
 */
@Data
public class GetByTypeAndCarIdsDto {
    private List<Long> carIds;
    private Integer type;
}
