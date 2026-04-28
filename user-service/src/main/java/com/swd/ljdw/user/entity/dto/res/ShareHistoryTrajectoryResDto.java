package com.swd.ljdw.user.entity.dto.res;

import com.swd.ljdw.api.pojo.location.position.PositionDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/12/13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShareHistoryTrajectoryResDto {
    private List<PositionDto> positionList;
    private String shareToken;
}
