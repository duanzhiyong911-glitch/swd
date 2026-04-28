package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.device.entity.dto.CarGroupDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆分组拖拽排序
 *
 * @author admin
 */
@Data
public class CarGroupDragSortDto {
    @ApiModelProperty(value = "被拖拽对象")
    private CarGroupDto source;

    @ApiModelProperty(value = "拖拽位置")
    private CarGroupDto target;
}
