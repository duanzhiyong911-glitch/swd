package com.swd.ljdw.api.pojo.user.serviceProvider;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 服务商
 *
 * @author : hugc
 * @version 1.0
 * @since 2023-01-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "ServiceProviderVO展示对象", description = "服务商")
public class RemoteServiceProviderVO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID = 1L;
    /**
     * 父级id，如果没有父级，为-1
     */
    @ApiModelProperty(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;


    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商(显示)")
    private String name;
    /**
     * 父级id，如果没有父级，为-1
     */
    @ApiModelProperty(value = "父级id，如果没有父级，为-1")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    @ApiModelProperty(value = "服务商账号")
    private String serviceProviderAccount;

    private Long bisUserId;
    /**
     * 父级id，如果没有父级，为-1
     */
    @ApiModelProperty(value = "上级服务商(显示)")
    private String parentName;
    /**
     * 服务商层级，平台为0，服务商最多只能三级
     */
    @ApiModelProperty(value = "服务商层级，平台为0，服务商最多只能三级")
    private Integer level;

    @ApiModelProperty(value = "服务商等级(显示)")
    private String levelStr;

    /**
     * 分账比例
     */
    @Deprecated
    @ApiModelProperty(value = "分账比例")
    private BigDecimal proportion;


    /**
     * 分账比例
     */
    @ApiModelProperty(value = "分账比例(显示)")
    private String proportionStr;

    /**
     * 累计分账
     */
    @ApiModelProperty(value = "累计分账")
    private BigDecimal accruingAmount;

    /**
     * 累计分账(显示)
     */
    @ApiModelProperty(value = "累计分账(显示)")
    private String accruingAmountStr;

    /**
     * 账号余额
     */
    @ApiModelProperty(value = "账号余额")
    private BigDecimal balance;

    /**
     * 账号余额(显示)
     */
    @ApiModelProperty(value = "账号余额(显示)")
    private String balanceStr;

    /**
     * 状态，0：可用，1：停用，2：删除
     */
    @ApiModelProperty(value = "状态，0：可用，1：停用，2：删除")
    private Integer status;

    /**
     * 语音余量显示类型，0：M（默认），1：分钟，2：条数
     */
    @ApiModelProperty(value = "语音余量显示类型，0：M（默认），1：分钟，2：条数")
    private Integer voiceShowType;

    /**
     * 下级
     */
    @ApiModelProperty(value = "下级")
    private List<RemoteServiceProviderVO> children = new ArrayList<>();

    @ApiModelProperty(value = "实名验证(0.否，1.企业实名 2.个人实名 3.企业实名、个人实名)")
    private Integer realNameCheck;

    @ApiModelProperty(value = "实名验证(0.否，1.企业实名 2.个人实名 3.企业实名、个人实名)")
    private String realNameCheckString;

    /**
     * 占比
     */
    @ApiModelProperty(value = "设备服务类比例")
    private BigDecimal deviceServiceProportion;
    @ApiModelProperty(value = "设备服务类比例展示")
    private String deviceServiceProportionStr;

    /**
     * 占比
     */
    @ApiModelProperty(value = "软件服务类比例")
    private BigDecimal softwareServiceProportion;
    @ApiModelProperty(value = "软件服务类比例展示")
    private String softwareServiceProportionStr;

    /**
     * 占比
     */
    @ApiModelProperty(value = "设备激活类比例")
    private BigDecimal deviceActiveProportion;
    @ApiModelProperty(value = "设备激活类比例展示")
    private String deviceActiveProportionStr;
    @ApiModelProperty(value = "是否可以编辑")
    private boolean edit;


}
