package com.swd.ljdw.function.pack.entity.vo.version;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author huangjd
 * @date 2024/7/26 14:22
 */
@Data
@ApiModel(value = "产品服务模块的版本、功能、版本价格Dto")
public class ProductVersionDto {
    @ApiModelProperty(value = "主键id")
    private Long versionId;

    @ApiModelProperty(value = "版本编号")
    private String versionNo;

    @ApiModelProperty(value = "版本名称")
    private String versionName;

    @ApiModelProperty(value = "版本类型：1.免费使用 2.付费购买")
    private Integer versionType;

    @ApiModelProperty(value = "版本内容")
    private String versionContent;

    @ApiModelProperty("是否上架：1.是 0.否")
    private Integer onSale;

    @ApiModelProperty(value = "功能id")
    private Long funcId;

    private String funcName;

    private Long funcParentId;

    private Integer funcType;

    @ApiModelProperty(value = "版本代理价格id")
    private Long versionAgentConfigId;

    @ApiModelProperty(value = "版本代理价格")
    private BigDecimal agentPrice;
}
