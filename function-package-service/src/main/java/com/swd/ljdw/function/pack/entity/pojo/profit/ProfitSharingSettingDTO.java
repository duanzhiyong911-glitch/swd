package com.swd.ljdw.function.pack.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 数据对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ProfitSharingSettingDTO", description="")
public class ProfitSharingSettingDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long serviceProviderId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceProviderName;

    /**
     * 类型，0：平台，1：普通服务商
     */
    @ApiModelProperty(value = "类型，0：平台，1：普通服务商")
    private Integer type;

    /**
     * b端用户id
     */
    @ApiModelProperty(value = "b端用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long bisUserId;

    /**
     * 分账比例，至少为1
     */
    @ApiModelProperty(value = "分账比例，旧的，待废弃")
    private BigDecimal minProportion;

    /**
     * 分账比例，至少为1
     */
    @ApiModelProperty(value = "分账比例，旧的，待废弃")
    private BigDecimal maxProportion;


    /**
     * 设备服务类分账比例（最小）
     */
    @ApiModelProperty(value = "设备服务类分账比例（最小）")
    private BigDecimal minDeviceServiceProportion;

    /**
     * 设备服务类分账比例（最大）
     */
    @ApiModelProperty(value = "设备服务类分账比例（最大）")
    private BigDecimal maxDeviceServiceProportion;

    /**
     * 软件服务类分账比例（最小）
     */
    @ApiModelProperty(value = "软件服务类分账比例（最小）")
    private BigDecimal minSoftwareServiceProportion;

    /**
     * 软件服务类分账比例（最大）
     */
    @ApiModelProperty(value = "软件服务类分账比例（最大）")
    private BigDecimal maxSoftwareServiceProportion;

    /**
     * 设备激活类分账比例（最小）
     */
    @ApiModelProperty(value = "设备激活类分账比例（最小）")
    private BigDecimal minDeviceActiveProportion;

    /**
     * 设备激活类分账比例（最大）
     */
    @ApiModelProperty(value = "设备激活类分账比例（最大）")
    private BigDecimal maxDeviceActiveProportion;

}
