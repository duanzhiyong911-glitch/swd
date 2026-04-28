package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@Builder
@ApiModel(value = "订单关联版本日志")
@TableName(value = "t_saas_order_version_log")
public class SaasOrderVersionLog {

    @ApiModelProperty(value = "主键")
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "版本id")
    @TableField(value = "version_id")
    private Long versionId;

    @ApiModelProperty(value = "版本名称")
    @TableField(value = "version_name")
    private String versionName;

    @ApiModelProperty(value = "版本类型")
    @TableField(value = "version_type")
    private Integer versionType;

    @ApiModelProperty(value = "业务内容")
    @TableField(value = "version_content")
    private String versionContent;

    @ApiModelProperty(value = "版本周期id")
    @TableField(value = "period_id")
    private Long periodId;

    @ApiModelProperty(value = "指导价")
    @TableField(value = "guiding_price")
    private BigDecimal guidingPrice;

    @ApiModelProperty(value = "成本价")
    @TableField(value = "prime_price")
    private BigDecimal primePrice;

    @ApiModelProperty(value = "是否终身：1.是 0.否")
    @TableField(value = "lifetime")
    private Integer lifetime;

    @ApiModelProperty(value = "版本开始时间")
    @TableField(value = "start_time")
    private Date startTime;

    @ApiModelProperty(value = "版本结束时间")
    @TableField(value = "end_time")
    private Date endTime;

    @ApiModelProperty(value = "代理价")
    @TableField(value = "agent_price")
    private BigDecimal agentPrice;

    @ApiModelProperty(value = "功能id集合")
    @TableField(value = "func_id_list")
    private String funcIdList;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}