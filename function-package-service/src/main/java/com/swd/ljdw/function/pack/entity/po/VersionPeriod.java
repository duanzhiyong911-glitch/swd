package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "版本周期")
@TableName(value = "t_saas_version_period")
public class VersionPeriod {

    @TableId(value = "period_id", type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "周期id")
    private Long periodId;

    @TableField(value = "version_id")
    @ApiModelProperty(value = "版本id")
    private Long versionId;

    @TableField(value = "guiding_price")
    @ApiModelProperty(value = "指导价")
    private BigDecimal guidingPrice;

    @TableField(value = "prime_price")
    @ApiModelProperty(value = "成本价")
    private BigDecimal primePrice;

    @TableField(value = "lifetime")
    @ApiModelProperty(value = "是否终身：1.是 0.否")
    private Integer lifetime;

    @TableField(value = "start_time")
    @ApiModelProperty(value = "版本开始时间")
    private Date startTime;

    @TableField(value = "end_time")
    @ApiModelProperty(value = "版本结束时间")
    private Date endTime;

    @TableField(value = "deleted")
    @TableLogic
    @ApiModelProperty(value = "逻辑删除：1.是 0.否")
    private Integer deleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

}