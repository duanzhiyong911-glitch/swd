package com.swd.ljdw.user.entity.dto.res;

import com.swd.ljdw.user.entity.dto.mid.CarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/12/12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShareHistoryResDto {
    @ApiModelProperty("设备信息")
    private CarDto car;

    @ApiModelProperty("分享token")
    private String shareToken;
}
