package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

/**
 * @author zcone
 */
@Deprecated
@Data
@ApiModel(value = "saas-功能规则")
@TableName(value = "t_saas_function_rule")
public class SaasFunctionRule {

    @ApiModelProperty(value = "主键id")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "车辆id")
    @TableField(value = "car_id")
    private Long carId;

    @ApiModelProperty(value = "功能id")
    @TableField(value = "func_id")
    private Long funcId;

    @ApiModelProperty(value = "参数类型")
    @TableField(value = "param_type")
    private Integer paramType;

    @ApiModelProperty(value = "规则")
    @TableField(value = "rule")
    private String rule;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}