package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 *
 * @author zhangqin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="PackageTransferRecordQueryDTO", description="套餐转移记录查询dto")
public class PackageTransferRecordQueryDTO extends CommonBaseReq {
    /**
     * 旧设备号
     */
    @ApiModelProperty(value = "旧设备号")
    private String oldImei;

    /**
     * 新设备号
     */
    @ApiModelProperty(value = "新设备号")
    private String newImei;

    /**
     * 操作账号
     */
    @ApiModelProperty(value = "操作账号")
    private String operateAccount;
}
