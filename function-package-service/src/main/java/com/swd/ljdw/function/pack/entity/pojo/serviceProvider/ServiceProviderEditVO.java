package com.swd.ljdw.function.pack.entity.pojo.serviceProvider;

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
@ApiModel(value="ServiceProviderEditVO", description="服务商编辑实体")
public class ServiceProviderEditVO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 服务商id
     */
    @ApiModelProperty(value = "服务商id")
    private Long serviceProviderId;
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


}
