package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 展示对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ProfitSharingConfigVO展示对象", description="")
public class ProfitSharingConfigVO implements Serializable {

    /**
    * 序列化版本 UID.
    */
    private static final long serialVersionUID=1L;
    /**
     * 主键，配置id
     */
    @ApiModelProperty(value = "主键，配置id")
    private Long id;
    /**
     * 企业（服务商）id
     */
    @ApiModelProperty(value = "企业（服务商）id")
    private Long entId;
    /**
     * 类型，0：平台，1：普通服务商
     */
    @ApiModelProperty(value = "类型，0：平台，1：普通服务商")
    private Integer type;

    /**
     * 分账比例，至少为1
     */
    @ApiModelProperty(value = "分账比例，至少为1")
    private BigDecimal proportion;
    /**
     * 所属一级服务商的id（标记分账链路）
     */
    @ApiModelProperty(value = "所属一级服务商的id（标记分账链路）")
    private Long belongServiceId;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;



}
