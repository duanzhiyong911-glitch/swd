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
import java.util.Date;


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
@ApiModel(value="ProfitSharingConfigDTO", description="")
public class ProfitSharingConfigDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，配置id
     */
    @ApiModelProperty(value = "主键，配置id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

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
    @ApiModelProperty(value = "分账比例，至少为1")
    private BigDecimal proportion;

    /**
     * 分账比例，至少为1
     */
    @ApiModelProperty(value = "套餐一级分类，100：设备服务类、101：软件服务类、102：设备激活类")
    private Integer packClassify;

    /**
     * 所属一级服务商的id（标记分账链路）
     */
    @ApiModelProperty(value = "所属一级服务商的id（标记分账链路）")
    @JsonSerialize(using = ToStringSerializer.class)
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

    /**
     * 服务商级别，0为平台，1为一级服务商..
     */
    @ApiModelProperty(value = "服务商级别，0为平台，1为一级服务商..")
    private Integer level;


}
