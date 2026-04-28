package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 套餐赠送异常imei导出
 * @create 2023-11-15 16:38
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SettingPackageErrorDTO {

    private Integer id;

    private String imei;

    private String errorMsg;
}
