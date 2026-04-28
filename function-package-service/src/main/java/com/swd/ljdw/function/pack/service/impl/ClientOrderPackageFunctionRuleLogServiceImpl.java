package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.mapper.core.ClientOrderPackageFunctionRuleLogMapper;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.ClientOrderPackageFunctionRuleLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ClassName ClientFunctionRuleLogServiceImpl
 * @Author wuyz
 * @Date 2023/4/6 13:58
 **/
@Service
public class ClientOrderPackageFunctionRuleLogServiceImpl extends ServiceImpl<ClientOrderPackageFunctionRuleLogMapper, ClientOrderPackageFunctionRuleLog> implements ClientOrderPackageFunctionRuleLogService {

    @Autowired
    private ClientOrderPackageFunctionRuleLogMapper clientOrderPackageFunctionRuleLogMapper;

    @Override
    public void saveFunctionRuleLog(Long packId, ClientOrderPackageLog customPackageLog) {
        List<ClientOrderPackageFunctionRuleLog> list = clientOrderPackageFunctionRuleLogMapper.generateFunctionRuleLog(packId);
        list.forEach(entity -> entity.setOrderPackLogId(customPackageLog.getId()));
        this.saveBatch(list);
    }

    @Override
    public ClientOrderPackageFunctionRuleLog selectByPackIdAndFuncId(Long packLogId, Long funcId) {
        LambdaQueryWrapper<ClientOrderPackageFunctionRuleLog> query = Wrappers.lambdaQuery(ClientOrderPackageFunctionRuleLog.class)
                .eq(ClientOrderPackageFunctionRuleLog::getOrderPackLogId, packLogId)
                .eq(ClientOrderPackageFunctionRuleLog::getFuncId, funcId);
        ClientOrderPackageFunctionRuleLog ruleLog = clientOrderPackageFunctionRuleLogMapper.selectOne(query);
        return ruleLog;
    }

    @Override
    public List<ClientOrderPackageFunctionRuleLog> selectByPackLogId(Long packLogId) {
        LambdaQueryWrapper<ClientOrderPackageFunctionRuleLog> query = Wrappers.lambdaQuery(ClientOrderPackageFunctionRuleLog.class)
                .eq(ClientOrderPackageFunctionRuleLog::getOrderPackLogId, packLogId);
        return clientOrderPackageFunctionRuleLogMapper.selectList(query);
    }
}
