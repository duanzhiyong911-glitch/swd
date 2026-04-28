package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * C端-自定义套餐表
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Getter
@Setter
@Accessors(chain = true)
public class ClientCustomPackageExportDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long packId;

    @ApiModelProperty("套餐名称")
    private String packName;

    @ApiModelProperty("套餐类型")
    private Integer packType;

    @ApiModelProperty("适用类型;0.有线 1.无线 2.all")
    private Integer wirelessType;

    @ApiModelProperty("是否为标配套餐;1.是 0.否")
    private Integer standard;

    @ApiModelProperty("套餐状态：1.生效 0.失效")
    private Integer packStatus;

    @ApiModelProperty("是否为通用套餐：1.是 0.否")
    private Integer universal;

    @ApiModelProperty("服务商id")
    private Long serviceProviderId;
}
