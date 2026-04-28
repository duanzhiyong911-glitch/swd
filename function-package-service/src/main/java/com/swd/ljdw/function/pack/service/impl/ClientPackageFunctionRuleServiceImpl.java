package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageFunctionRuleMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PackageFunctionRuleVO;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientPackageFunctionRule;
import com.swd.ljdw.function.pack.service.ClientPackageFunctionRuleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * C端-功能规则表 服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Service
public class ClientPackageFunctionRuleServiceImpl extends ServiceImpl<ClientPackageFunctionRuleMapper, ClientPackageFunctionRule> implements ClientPackageFunctionRuleService {


    @Override
    public List<PackageFunctionRuleVO> selectRuleList(Long packId) {
        List<PackageFunctionRuleVO> clientFunctionRules = baseMapper.selectFuncRuleListByPackId(packId);
        return clientFunctionRules;
    }
}
