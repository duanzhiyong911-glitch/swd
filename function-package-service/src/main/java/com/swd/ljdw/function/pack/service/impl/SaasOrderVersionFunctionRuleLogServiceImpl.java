package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionFunctionRuleDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionFunctionRuleLog;
import com.swd.ljdw.function.pack.mapper.core.SaasOrderVersionFunctionRuleLogMapper;
import com.swd.ljdw.function.pack.service.SaasOrderVersionFunctionRuleLogService;
import com.swd.ljdw.function.pack.service.VersionFunctionRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zcone
 */
@Deprecated
@Service
public class SaasOrderVersionFunctionRuleLogServiceImpl extends ServiceImpl<SaasOrderVersionFunctionRuleLogMapper, SaasOrderVersionFunctionRuleLog> implements SaasOrderVersionFunctionRuleLogService {

    @Autowired
    private VersionFunctionRuleService versionFunctionRuleService;

    @Override
    public void saveVersionRuleLog(Long versionId, Long orderVersionLogId) {
        List<VersionFunctionRuleDTO> list = versionFunctionRuleService.getListByVersionId(versionId);
        List<SaasOrderVersionFunctionRuleLog> versionRuleLogList = new ArrayList<>();
        for (VersionFunctionRuleDTO dto : list) {
            SaasOrderVersionFunctionRuleLog versionRuleLog = BeanUtil.copyProperties(dto, SaasOrderVersionFunctionRuleLog.class);
            versionRuleLog.setOrderVersionLogId(orderVersionLogId);
            versionRuleLogList.add(versionRuleLog);
        }
        this.saveBatch(versionRuleLogList);
    }

}
