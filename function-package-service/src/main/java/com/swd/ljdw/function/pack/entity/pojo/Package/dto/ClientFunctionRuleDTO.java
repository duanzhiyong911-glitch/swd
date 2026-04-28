package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientFunctionRuleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键;雪花id")
    private Long ruleId;

    @ApiModelProperty("套餐id")
    private Long packId;

    @ApiModelProperty("有效时长")
    private String validDuration;

    @ApiModelProperty("生效规则;1.天 2.月 3.年")
    private Integer validDurationUnit;

    @ApiModelProperty("按月计算;0.否 1.是")
    private Integer calculateByMonth;

    @ApiModelProperty("功能参数;用来表示录音时长、可查询天数、定位间隔")
    private Integer param;

    @ApiModelProperty("生效类型;1.当月生效 2.次月生效")
    private Integer validType;

    @ApiModelProperty("成本价")
    private BigDecimal primePrice;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @ApiModelProperty("功能ID")
    private Long funcId;
}
