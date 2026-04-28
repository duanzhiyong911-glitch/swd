package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteSaasOrderService;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasVersionAgentConfigService;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasVersionService;
import com.swd.ljdw.api.pojo.function.pack.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.service.FunctionPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2024/4/7
 */
@Service
public class FunctionPackageServiceImpl implements FunctionPackageService {
    @Autowired
    private RemoteSaasOrderService remoteSaasOrderService;
    @Autowired
    private RemoteSaasVersionService remoteSaasVersionService;
    @Autowired
    private RemoteSaasVersionAgentConfigService remoteSaasVersionAgentConfigService;

    @Override
    public List<String> getRenewalImeiList(String startTime, String endTime) {
        JsonResult<List<String>> jsonResult = remoteSaasOrderService.getRenewalImeiList(startTime, endTime);
        return Optional.ofNullable(jsonResult).map(JsonResult::getData).orElse(Collections.emptyList());
    }

    @Override
    public boolean hasOrder(Long batchId, List<Integer> operateTypeList) {
        RemoteGetSaasOrderReqDto remoteGetSaasOrderReqDto = new RemoteGetSaasOrderReqDto(batchId, operateTypeList, null);
        JsonResult<RemoteSaasOrderResDto> jsonResult = remoteSaasOrderService.getOrder(remoteGetSaasOrderReqDto);
        if (JsonResponseUtil.isFail(jsonResult.getRet())) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .isPresent();
    }

    @Override
    public Map<Long, RemoteSaasVersionVo> getVersionMap(Set<Long> versionIds) {
        RemoteSaasVersionReqDto remoteSaasVersionReqDto = new RemoteSaasVersionReqDto();
        remoteSaasVersionReqDto.setVersionIds(new ArrayList<>(versionIds));
        JsonResult<List<RemoteSaasVersionVo>> jsonResult = remoteSaasVersionService.getListByIds(remoteSaasVersionReqDto);
        List<RemoteSaasVersionVo> remoteSaasVersionVos = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        return remoteSaasVersionVos.stream()
                .collect(Collectors.toMap(RemoteSaasVersionVo::getVersionId, Function.identity()));
    }

    @Override
    public RemoteSaasVersionVo getVersion(Long versionId) {
        RemoteSaasVersionReqDto remoteSaasVersionReqDto = new RemoteSaasVersionReqDto();
        remoteSaasVersionReqDto.setVersionIds(Collections.singletonList(versionId));
        JsonResult<List<RemoteSaasVersionVo>> jsonResult = remoteSaasVersionService.getListByIds(remoteSaasVersionReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CollectionUtils::firstElement)
                .orElse(null);
    }

    @Override
    public boolean checkSaasVersionAgentConfigExists(Long entId, Long versionId) {
        JsonResult<Boolean> jsonResult = remoteSaasVersionAgentConfigService.checkSaasVersionAgentConfigExists(entId, versionId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Boolean.FALSE);
    }

    @Override
    public List<RemoteSaasVersionVo> getVersionList(Set<Long> versionIds) {
        RemoteSaasVersionReqDto remoteSaasVersionReqDto = new RemoteSaasVersionReqDto();
        remoteSaasVersionReqDto.setVersionIds(new ArrayList<>(versionIds));
        JsonResult<List<RemoteSaasVersionVo>> jsonResult = remoteSaasVersionService.getListByIds(remoteSaasVersionReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteRenewalCountForSaleArchive> getRenewalSaleArchiveList(String beginOfMonth, String endOfDate) {
        JsonResult<List<RemoteRenewalCountForSaleArchive>> jsonResult = remoteSaasOrderService.getRenewalSaleArchiveList(beginOfMonth, endOfDate);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
