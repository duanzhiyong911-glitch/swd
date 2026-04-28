package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName ClientFunctionRule
 * @Description 功能规则日志表
 * @Author wuyz
 * @Date 2023/4/3 10:53
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_order_package_function_rule_log")
public class ClientOrderPackageFunctionRuleLog {

    @ApiModelProperty(value = "主键")
    @TableId(value = "id")
    private Long id;

    @ApiModelProperty(value = "套餐日志id")
    @TableField(value = "order_pack_log_id")
    private Long orderPackLogId;

    @ApiModelProperty(value = "功能id")
    @TableField(value = "func_id")
    private Long funcId;

    @ApiModelProperty(value = "有效时长")
    @TableField(value = "valid_duration")
    private Integer validDuration;

    @ApiModelProperty(value = "生效规则;1.天 2.月 3.年")
    @TableField(value = "valid_duration_unit")
    private Integer validDurationUnit;

    @ApiModelProperty(value = "按月计算;0.否 1.是")
    @TableField(value = "calculate_by_month")
    private Integer calculateByMonth;

    @ApiModelProperty(value = "功能参数;用来表示录音时长、可查询天数、定位间隔")
    @TableField(value = "param")
    private Integer param;

    @ApiModelProperty(value = "生效类型;1.当月生效 2.次月生效")
    @TableField(value = "valid_type")
    private Integer validType;

    @ApiModelProperty(value = "成本价")
    @TableField(value = "prime_price")
    private BigDecimal primePrice;

    @ApiModelProperty(value = "备注")
    @TableField(value = "remark")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
