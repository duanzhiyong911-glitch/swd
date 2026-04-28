package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.constant.YseOrNoConstant;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageFunctionMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageFunction;
import com.swd.ljdw.function.pack.service.ClientPackageFunctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * C端-功能套餐关联表 服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Service
public class ClientPackageFunctionServiceImpl extends ServiceImpl<ClientPackageFunctionMapper, ClientPackageFunction> implements ClientPackageFunctionService {

    @Autowired
    private ClientPackageFunctionMapper clientPackageFunctionMapper;

    @Override
    public List<ClientPackageFunction> selectByPackId(Long packId) {
        LambdaQueryWrapper<ClientPackageFunction> eq = Wrappers.lambdaQuery(ClientPackageFunction.class)
                .eq(ClientPackageFunction::getPackId, packId)
                .eq(ClientPackageFunction::getDeleted, YseOrNoConstant.NO);
        return list(eq);
    }

    @Override
    public List<Long> getFuncIdsByPackId(Long packId) {
        return clientPackageFunctionMapper.getFunctionsIdsByPackageId(packId);
    }

}
