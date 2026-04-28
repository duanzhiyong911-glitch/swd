package com.swd.ljdw.device.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 车辆分组
 *
 * @author Leon
 * 2017年9月8日 下午8:19:27
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarGroup {

    @ApiModelProperty(value = "车辆分组id")
    @TableId(type = IdType.AUTO)
    private Long carGroupId;

    @ApiModelProperty(value = "部门id")
    private Long entId;

    @ApiModelProperty(value = "分组名称")
    private String name;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "对象id")
    private Long objectId;

    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人")
    private Integer objectType;
}
