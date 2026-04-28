package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PackageVO implements Serializable {
    @ApiModelProperty("套餐id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("套餐类型")
    private Integer packType;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    private Integer standard;

    @ApiModelProperty("指导价")
    private BigDecimal guidingPrice;

    @ApiModelProperty("成本价")
    private BigDecimal primePrice;

    @ApiModelProperty("套餐状态：1.生效 0.失效")
    private Integer packStatus;

    @ApiModelProperty("套餐开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("套餐结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("套餐内容")
    private String packContent;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    private Integer universal;


    @ApiModelProperty("增值功能")
    private List<PackageFunctionRuleVO> functionRules;

    public String getGuidingPrice() {
        return Objects.isNull(guidingPrice) ? null : guidingPrice.toString().replaceAll("\\.?0*$", "");
    }

    public String getPrimePrice() {
        return Objects.isNull(primePrice) ? null : primePrice.toString().replaceAll("\\.?0*$", "");
    }
}
