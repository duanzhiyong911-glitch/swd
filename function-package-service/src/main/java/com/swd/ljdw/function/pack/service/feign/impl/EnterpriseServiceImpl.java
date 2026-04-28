package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.constant.VersionAgentConfigConstant;
import com.swd.ljdw.function.pack.convertor.EnterpriseConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Service
public class EnterpriseServiceImpl implements EnterpriseService {

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Override
    public EnterpriseDTO getByEntId(Long entId) {
        JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteToDto)
                .orElse(null);
    }

    @Override
    public EnterpriseDTO getParentEntById(Long entId) {
        if (Objects.equals(entId, VersionAgentConfigConstant.ADMIN_AGENT_CONFIG_ENT_ID)) {
            JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
            return Optional.ofNullable(jsonResult)
                    .map(JsonResult::getData)
                    .map(EnterpriseConvertor.INSTANCE::remoteToDto)
                    .orElse(null);
        }
        JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
        RemoteEnterprise selfEnt = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (Objects.isNull(selfEnt)) {
            return null;
        }
        jsonResult = remoteEnterpriseService.getEnterpriseByEntId(selfEnt.getParentId());
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(EnterpriseConvertor.INSTANCE::remoteToDto)
                .orElse(null);
    }

    @Override
    public List<EnterpriseDTO> getParentEntListById(Long entId) {
        List<EnterpriseDTO> list = new ArrayList<>();
        getLinkList(entId, list, false);
        list.sort(Comparator.comparingInt(EnterpriseDTO::getEntLevel));
        return list;
    }

    private void getLinkList(Long id, List<EnterpriseDTO> output, boolean skipPlatform) {
        EnterpriseDTO enterpriseDTO = this.getByEntId(id);
        if (Objects.isNull(enterpriseDTO)) {
            return;
        }

        if (skipPlatform && VersionAgentConfigConstant.ADMIN_AGENT_CONFIG_ENT_ID.equals(enterpriseDTO.getEntId())) {
            return;
        }
        output.add(enterpriseDTO);
        // TODO 递归调用待优化
        getLinkList(enterpriseDTO.getParentId(), output, skipPlatform);
    }

    @Override
    public List<EnterpriseDTO> getChildEntListById(Long entId) {
        JsonResult<List<RemoteEnterprise>> jsonResult = remoteEnterpriseService.queryChildrenByEntId(entId, Boolean.TRUE);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, EnterpriseDTO.class))
                .orElse(Collections.emptyList());
    }
}
