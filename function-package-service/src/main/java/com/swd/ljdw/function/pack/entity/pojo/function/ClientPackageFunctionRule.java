package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * <p>
 * C端-功能规则表
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("client_package_function_rule")
@ApiModel(value = "PackageFunctionRule对象", description = "套餐功能规则表")
public class ClientPackageFunctionRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键;雪花id")
    @TableId(value = "rule_id", type = IdType.ASSIGN_ID)
    private Long ruleId;

    @ApiModelProperty("套餐id")
    @TableField("pack_id")
    private Long packId;

    @ApiModelProperty("有效时长")
    @TableField("valid_duration")
    private Integer validDuration;

    @ApiModelProperty("生效规则;1.天 2.月 3.年")
    @TableField("valid_duration_unit")
    private Integer validDurationUnit;

    @ApiModelProperty("按月计算;0.否 1.是")
    @TableField("calculate_by_month")
    private Integer calculateByMonth;

    @ApiModelProperty("功能参数;用来表示录音时长、可查询天数、定位间隔")
    @TableField("param")
    private Integer param;

    @ApiModelProperty("生效类型;1.当月生效 2.次月生效")
    @TableField("valid_type")
    private Integer validType;

    @ApiModelProperty("成本价")
    @TableField(value = "prime_price", updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal primePrice;

    @ApiModelProperty("备注")
    @TableField("remark")
    private String remark;

    @ApiModelProperty("创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 逻辑删除(0.未删除，1.已删除)
     */
    @TableField(value = "deleted", select = false)
    @TableLogic
    private Integer deleted;
}
