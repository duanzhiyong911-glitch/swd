package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 临时导入高德数据用
 *
 * @author: saiuna
 * @Date: 2020/12/1  9:43
 */
@Data
public class AreaListDto {

    @ApiModelProperty(value = "地区vo")
    List<AreaDto> areaVos;
}
