package com.swd.ljdw.location.entity.dto.business;

import lombok.*;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/19 14:09
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OverSpeedStaV2VO {

    /**
     * 点位
     */
    private List<OverSpeedDetails> speedPositions;

    /**
     * 数量
     */
    private Integer count;
}
