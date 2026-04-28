package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VaildPackageVo {
    @ApiModelProperty("是否订阅套餐")
    private Integer validPackage;

    public VaildPackageVo() {
    }

    public VaildPackageVo(Integer validPackage) {
        this.validPackage = validPackage;
    }
}
