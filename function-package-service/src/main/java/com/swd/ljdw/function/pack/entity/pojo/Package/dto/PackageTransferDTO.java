package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 套餐转移入参
 * @create 2023-08-29 13:45
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PackageTransferDTO {

    @ApiModelProperty(value = "旧的imei")
    private String oldImei;

    @ApiModelProperty(value = "新的imei")
    private String newImei;
}
