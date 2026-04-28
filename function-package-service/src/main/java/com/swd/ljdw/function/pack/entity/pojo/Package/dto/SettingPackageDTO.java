package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author yanzu
 * @description 套餐赠送dto
 * @create 2023-11-15 15:42
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SettingPackageDTO {

    private List<String> notBelongImeis;

    private List<String> notBelongHDImeis;

    private List<String> successImeis;

    private List<String> notActiveImeis;

    private List<String> notInitImeis;

    private Map<String, Long> maps;

    private ClientPackage customClientPackage;
}
