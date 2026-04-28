package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.feign.service.EnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class EnterpriseServiceImpl implements EnterpriseService {
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Override
    public RemoteEnterprise getEnterpriseByEntId(Long entId) {
        JsonResult<RemoteEnterprise> jsonResult = remoteEnterpriseService.getEnterpriseByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<RemoteEnterprise> getEnterpriseByEntType(Integer entType) {
        JsonResult<List<RemoteEnterprise>> result = remoteEnterpriseService.getEnterpriseByEntType(entType);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteEnterprise> queryChildrenByEntId(Long entId, Boolean subFlag) {
        JsonResult<List<RemoteEnterprise>> result = remoteEnterpriseService.queryChildrenByEntId(entId, subFlag);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public List<RemoteEnterprise> getEntList(Integer pageIndex, Integer pageSize) {
        JsonResult<List<RemoteEnterprise>> result = remoteEnterpriseService.getEntList(pageIndex, pageSize);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
    
    @Override
    public RemoteEntResDto getParentEnt(Long entId) {
        JsonResult<RemoteEntResDto> result = remoteEnterpriseService.getParentEnt(entId);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(null);
    }
    
    @Override
    public List<Long> getChildEntIdList(Long entId, Boolean subFlag) {
        JsonResult<List<Long>> listJsonResult = remoteEnterpriseService.queryChildrenIdList(entId, subFlag);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
