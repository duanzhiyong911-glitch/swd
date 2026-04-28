package com.swd.ljdw.function.pack.entity.vo.version;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@Builder
@ApiModel(value = "版本列表返参")
public class VersionListVo {

    @ApiModelProperty(value = "主键id")
    @JsonSerialize(using = ToStringSerializer.class)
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
    @ApiModelProperty("排序号")
    private Integer sort;
    @ApiModelProperty(value = "代理价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal agentPrice;

}
