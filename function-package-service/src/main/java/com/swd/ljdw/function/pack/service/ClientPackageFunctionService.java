package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageFunction;

import java.util.List;

/**
 * <p>
 * C端-功能套餐关联表 服务类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
public interface ClientPackageFunctionService extends IService<ClientPackageFunction> {

    List<ClientPackageFunction> selectByPackId(Long packId);

    List<Long> getFuncIdsByPackId(Long packId);

}
