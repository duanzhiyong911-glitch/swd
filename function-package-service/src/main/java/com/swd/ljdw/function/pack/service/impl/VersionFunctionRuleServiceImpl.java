package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionFunctionRuleDTO;
import com.swd.ljdw.function.pack.entity.po.VersionFunctionRule;
import com.swd.ljdw.function.pack.mapper.core.VersionFunctionRuleMapper;
import com.swd.ljdw.function.pack.service.VersionFunctionRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zcone
 */
@Deprecated
@Service
public class VersionFunctionRuleServiceImpl extends ServiceImpl<VersionFunctionRuleMapper, VersionFunctionRule> implements VersionFunctionRuleService {

    @Autowired
    private VersionFunctionRuleMapper versionFunctionRuleMapper;

    @Override
    public List<VersionFunctionRuleDTO> getListByVersionId(Long versionId) {
        return versionFunctionRuleMapper.getListByVersionId(versionId);
    }

}