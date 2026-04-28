package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author LSY
 * @since 2023/8/21
 */
@Data
public class GetCarFenceIdsByUserIdAndCarIdDto {
    private Long carId;
    private Long userId;
}
