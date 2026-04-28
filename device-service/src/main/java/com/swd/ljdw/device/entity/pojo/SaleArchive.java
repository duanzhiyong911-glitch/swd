package com.swd.ljdw.device.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaleArchive implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("销售id")
    private Long saleId;

    @ApiModelProperty("对象id")
    private Long objectId;

    @ApiModelProperty("设备数量")
    private Integer underCount;

    @ApiModelProperty("创建时间")
    private String createTime;

    @ApiModelProperty("已过期设备")
    private Integer underStateCount;

    @ApiModelProperty("即将过期设备")
    private Integer underExpiringCount;

    @ApiModelProperty("用户数量")
    private Integer userCount;

    @ApiModelProperty("用户活跃度 数量")
    private Integer livelyUserCount;

    @ApiModelProperty("对象类型：1.组织 2.部门")
    private Integer objectType;

    @ApiModelProperty("导入数量")
    private Integer  importCount;

    @ApiModelProperty("激活数量")
    private Integer  activeCount;

    @ApiModelProperty("续费数量")
    private Integer  renewCount;
}
