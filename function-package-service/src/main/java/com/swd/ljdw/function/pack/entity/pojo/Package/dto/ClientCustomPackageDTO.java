package com.swd.ljdw.function.pack.entity.pojo.Package.dto;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientCustomPackageDTO {
    @ApiModelProperty("主键")
    private Long packId;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("套餐类型")
    private Integer packType;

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

    @ApiModelProperty(value = "套餐开始时间", example = "yyyy-MM-dd UTC+8")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "套餐结束时间" ,example = "yyyy-MM-dd UTC+8")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("套餐内容")
    private String packContent;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    @ApiModelProperty("捆绑套餐说明")
    private String remark;

    @ApiModelProperty("服务商id")
    private Long serviceProviderId;

    @ApiModelProperty("增值功能")
    private List<ClientFunctionRuleDTO> functionRules;
}
