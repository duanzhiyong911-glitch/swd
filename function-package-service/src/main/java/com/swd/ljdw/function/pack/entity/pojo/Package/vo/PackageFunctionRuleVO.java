package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;


/**
 * <p>
 * C端-功能规则表
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Data
@Accessors(chain = true)
public  class PackageFunctionRuleVO implements Serializable {

    private static final long serialVersionUID = 1L;
    @ApiModelProperty("增值功能id")
    private Long funcId;

    @ApiModelProperty("套餐id，主键")
    @JsonSerialize(using = ToStringSerializer.class)
    public Long packId;

    @ApiModelProperty("功能规则id，主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long ruleId;

    @ApiModelProperty("有效时长")
    private Integer validDuration;

    @ApiModelProperty("生效规则：1.天 2.月 3.年")
    private Integer validDurationUnit;

    @ApiModelProperty("按月计算：0.否 1.是")
    private Integer calculateByMonth;

    @ApiModelProperty("功能参数：用来表示录音时长、可查询天数、定位间隔")
    private Integer param;

    @ApiModelProperty("生效类型;1.当月生效 2.次月生效")
    private Integer validType;

    @ApiModelProperty("成本价")
    private BigDecimal primePrice;

    @ApiModelProperty("备注")
    private String remark;

    public String getPrimePrice() {
        return Objects.isNull(primePrice) ? null : primePrice.toString().replaceAll("\\.?0*$", "");
    }
}
