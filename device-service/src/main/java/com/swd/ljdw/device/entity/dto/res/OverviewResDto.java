package com.swd.ljdw.device.entity.dto.res;

import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.po.Expire;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("设备统计概览响应实体")
public class OverviewResDto {
    @ApiModelProperty("总数")
    private Integer total;
    @ApiModelProperty("列表")
    private List<CarBaseResDto> carList;
    @ApiModelProperty("概览")
    private Expire overview;
}
