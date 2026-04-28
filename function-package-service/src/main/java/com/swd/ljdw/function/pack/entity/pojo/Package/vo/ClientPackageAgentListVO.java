package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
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
@ApiModel(value = "ClientPackageAgentVO对象", description = "C端-代理;")
public class ClientPackageAgentListVO {

    @ApiModelProperty("主键")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("套餐类型")
    private Integer packType;

    @ApiModelProperty("套餐状态：1.生效 0.失效")
    private Integer packStatus;

    @ApiModelProperty("服务商名称")
    private String serviceProviderName;

    @ApiModelProperty("代理配置id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long agentConfigId;

    @ApiModelProperty("服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    @ApiModelProperty("指导价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal guidingPrice;

    @ApiModelProperty("代理价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal agentPrice;

    @ApiModelProperty("父节点Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    @ApiModelProperty("套餐开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("套餐结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("子节点")
    private List<ClientPackageAgentListVO> children;

    @ApiModelProperty("销售价")
    private BigDecimal salePrice;

    @ApiModelProperty("折扣（%）")
    private Integer discount;

    public String getGuidingPrice() {
        return Objects.isNull(guidingPrice) ? null : guidingPrice.toString().replaceAll("\\.?0*$", "");
    }

    public String getAgentPrice() {
        return Objects.isNull(agentPrice) ? null : agentPrice.toString().replaceAll("\\.?0*$", "");
    }

}
