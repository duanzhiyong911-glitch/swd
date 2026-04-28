package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import java.util.Date;

/**
 * @author zcone
 */
@Deprecated
@Data
@Builder
@ApiModel(value = "订单关联版本功能规则日志")
@TableName(value = "t_saas_order_version_function_rule_log")
public class SaasOrderVersionFunctionRuleLog {

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "订单关联版本日志id")
    @TableField(value = "order_version_log_id")
    private Long orderVersionLogId;

    @ApiModelProperty(value = "功能id")
    @TableField(value = "func_id")
    private Long funcId;

    @ApiModelProperty(value = "参数类型：1.围栏 2.轨迹")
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