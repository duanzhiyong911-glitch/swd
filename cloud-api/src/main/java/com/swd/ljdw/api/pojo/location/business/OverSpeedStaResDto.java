package com.swd.ljdw.api.pojo.location.business;

import com.swd.ljdw.api.pojo.location.position.PositionDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/19 14:09
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OverSpeedStaResDto {

    /**
     * 点位
     */
    private List<PositionDto> speedPositions;

    /**
     * 数量
     */
    private Integer count;
}
