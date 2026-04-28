package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderFunctionPackageLogVO {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("功能包类型：1.套餐 2.版本 3.增值服务")
    private Integer funcPackType;

    @ApiModelProperty("功能包id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long funcPackId;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("类型")
    private Integer type;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    private Integer standard;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    private Integer universal;

    @ApiModelProperty("指导价")
    private BigDecimal guidingPrice;

    @ApiModelProperty("成本价")
    private BigDecimal primePrice;

    @ApiModelProperty("套餐开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("套餐结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("套餐内容")
    private String funcPackContent;

    @ApiModelProperty("增值功能")
    private List<PackageFunctionRuleVO> functionRules;

    public String getGuidingPrice() {
        return Objects.isNull(guidingPrice) ? null : guidingPrice.toString().replaceAll("\\.?0*$", "");
    }

    public String getPrimePrice() {
        return Objects.isNull(primePrice) ? null : primePrice.toString().replaceAll("\\.?0*$", "");
    }
}
