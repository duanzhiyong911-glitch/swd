package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 车辆分组
 *
 * @author Leon
 * 2017年9月8日 下午8:19:27
 */
@Data
public class CarGroupUpdateReqDto {

    @ApiModelProperty(value = "车辆分组id，更新必填")
    private Integer carGroupId;

//    @ApiModelProperty(value = "部门id")
//    private Long deptId;

    @ApiModelProperty(value = "分组名称，更新必填")
    private String name;

    @ApiModelProperty(value = "排序")
    private Integer sort;


    @ApiModelProperty(value = "对象id")
    private Long objectId;

    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人")
    private Integer objectType;
}
