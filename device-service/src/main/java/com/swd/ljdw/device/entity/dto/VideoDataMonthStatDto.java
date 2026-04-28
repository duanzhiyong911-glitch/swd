package com.swd.ljdw.device.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/4/28
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VideoDataMonthStatDto {

    public static final VideoDataMonthStatDto EMPTY = new VideoDataMonthStatDto(null, 0, 0L, 0L);

    private Long carId;

    private Integer detailType;

    private Long standardFreeUsedSize;

    private Long proDataSize;

}
