package com.swd.ljdw.location.entity.dto.appToClient.res;

import com.swd.ljdw.location.entity.po.Position;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Description 超速统计详单返参
 * @Author ZCone
 * @Since 2022/11/19 14:18
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientOverSpeedDetailVo {

    @ApiModelProperty(value = "点位")
    private List<Position> speedPositions;

    @ApiModelProperty(value = "数量")
    private Integer count;
}
