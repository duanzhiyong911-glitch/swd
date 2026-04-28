package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;
import com.swd.ljdw.function.pack.entity.po.VersionFunction;
import com.swd.ljdw.function.pack.mapper.core.SaasOrderVersionLogMapper;
import com.swd.ljdw.function.pack.service.SaasOrderVersionLogService;
import com.swd.ljdw.function.pack.service.VersionFunctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
public class SaasOrderVersionLogServiceImpl extends ServiceImpl<SaasOrderVersionLogMapper, SaasOrderVersionLog> implements SaasOrderVersionLogService {

    @Autowired
    private VersionFunctionService versionFunctionService;

    @Override
    public Long saveVersionLog(VersionRelationDTO relationDTO) {
        Long versionId = relationDTO.getVersion().getVersionId();
        LambdaQueryWrapper<VersionFunction> query = new LambdaQueryWrapper<>();
        query.eq(VersionFunction::getVersionId, versionId);
        List<VersionFunction> list = versionFunctionService.list();
        List<Long> funcIdList = list.stream().map(VersionFunction::getFuncId).collect(Collectors.toList());
        String funcIdListStr = CollUtil.join(funcIdList, StrPool.COMMA);
        SaasOrderVersionLog versionLog = SaasOrderVersionLog.builder()
                .versionId(relationDTO.getVersion().getVersionId())
                .versionName(relationDTO.getVersion().getVersionName())
                .versionType(relationDTO.getVersion().getVersionType())
                .versionContent(relationDTO.getVersion().getVersionContent())
                .periodId(relationDTO.getVersionPeriod().getPeriodId())
                .guidingPrice(relationDTO.getVersionPeriod().getGuidingPrice())
                .primePrice(relationDTO.getVersionPeriod().getPrimePrice())
                .lifetime(relationDTO.getVersionPeriod().getLifetime())
                .startTime(relationDTO.getVersionPeriod().getStartTime())
                .endTime(relationDTO.getVersionPeriod().getEndTime())
                .agentPrice(relationDTO.getVersionAgentConfigDetail().getAgentPrice())
                .funcIdList(funcIdListStr)
                .build();
        this.save(versionLog);
        return versionLog.getId();
    }

}
