package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 服务商
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value="ServiceProviderAddVO", description="服务商编辑实体")
public class ServiceProviderAddVO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String name;

    /**
     * B端用户id
     */
    @ApiModelProperty(value = "B端用户id")
    private Long bisUserId;

    /**
     * 占比
     */
    @Deprecated
    @ApiModelProperty(value = "比例")
    private BigDecimal proportion;

    /**
     * 状态，0：可用，1：停用，2：删除
     */
    @ApiModelProperty(value = "状态，0：可用，1：停用，2：删除")
    private Integer status;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "币种(默认为CNY)")
    private String currency;

    /**
     * 占比
     */
    @ApiModelProperty(value = "设备服务类比例")
    private BigDecimal deviceServiceProportion;

    /**
     * 占比
     */
    @ApiModelProperty(value = "软件服务类比例")
    private BigDecimal softwareServiceProportion;

    /**
     * 占比
     */
    @ApiModelProperty(value = "设备激活类比例")
    private BigDecimal deviceActiveProportion;


    /**
     * 企业id
     */
    @ApiModelProperty(value = "企业id")
    private Long entId;

}
