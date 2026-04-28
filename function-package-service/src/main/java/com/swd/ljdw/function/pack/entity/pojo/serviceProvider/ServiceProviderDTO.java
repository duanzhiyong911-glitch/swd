package com.swd.ljdw.function.pack.entity.pojo.serviceProvider;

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
import java.util.Date;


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
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ServiceProviderDTO", description="服务商")
public class ServiceProviderDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，服务商id
     */
    @ApiModelProperty(value = "主键，服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String name;

    /**
     * 父级id，如果没有父级，为-1
     */
    @ApiModelProperty(value = "父级id，如果没有父级，为-1")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    /**
     * 服务商层级，平台为0，服务商最多只能三级
     */
    @ApiModelProperty(value = "服务商层级，平台为0，服务商最多只能三级")
    private Integer level;

    /**
     * 累计人民币收入
     */
    @ApiModelProperty(value = "累计人民币收入")
    private BigDecimal accruingAmountCny;

    /**
     * 累计美元收入
     */
    @ApiModelProperty(value = "累计美元收入")
    private BigDecimal accruingAmountUsd;

    /**
     * 服务商类型，0：平台，1：普通服务商
     */
    @ApiModelProperty(value = "服务商类型，0：平台，1：普通服务商")
    private Integer type;

    /**
     * 状态，0：可用，1：停用，2：删除
     */
    @ApiModelProperty(value = "状态，0：可用，1：停用，2：删除")
    private Integer status;

    /**
     * B端用户id
     */
    @ApiModelProperty(value = "B端用户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long bisUserId;

    /**
     * 语音余量显示类型，0：M（默认），1：分钟，2：条数
     */
    @ApiModelProperty(value = "语音余量显示类型，0：M（默认），1：分钟，2：条数")
    private Integer voiceShowType;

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

    /**
     * 分账比例
     */
    @ApiModelProperty(value = "分账比例")
    private BigDecimal proportion;

    /**
     * 套餐一级分类，100：设备服务类、101：软件服务类、102：设备激活类
     */
    @ApiModelProperty(value = "套餐一级分类，100：设备服务类、101：软件服务类、102：设备激活类")
    private Integer packClassify;

}
