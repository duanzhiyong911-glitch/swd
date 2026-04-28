package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/21
 */
@Data
public class DelBatchAndSynDto {
    private Long carId;
    private List<Long> ids;
}
