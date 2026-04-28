package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarGroupDragUpdateDto {
//    private Long deptId;
    private Integer minSort;
    private Integer maxSort;

    @ApiModelProperty(value = "对象id")
    private Long objectId;

    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人")
    private Integer objectType;
}
