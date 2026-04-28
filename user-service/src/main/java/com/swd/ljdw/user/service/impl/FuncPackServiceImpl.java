package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteSaasOrderService;
import com.swd.ljdw.api.feign.function.pack.RemoteSaasVersionAgentConfigService;
import com.swd.ljdw.api.pojo.function.pack.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.FuncPackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author LSY
 * @since 2024/5/27
 */
@Service
public class FuncPackServiceImpl implements FuncPackService {
    @Autowired
    private RemoteSaasVersionAgentConfigService remoteSaasVersionAgentConfigService;
    @Autowired
    private RemoteSaasOrderService remoteSaasOrderService;

    @Override
    public void updateChildEntVersionConfig(Long parentEntId, Long targetEntId, Integer entLevel, List<Long> entIdList) {
        UpdateChildEntVersionReqDto updateChildEntVersionReqDto = new UpdateChildEntVersionReqDto();
        updateChildEntVersionReqDto.setParentEntId(parentEntId);
        updateChildEntVersionReqDto.setTargetEntId(targetEntId);
        updateChildEntVersionReqDto.setEntLevel(entLevel);
        updateChildEntVersionReqDto.setChildEntIdList(entIdList);
        JsonResult<Void> result = remoteSaasVersionAgentConfigService.updateChildEntVersionConfig(updateChildEntVersionReqDto);
        if (JsonResponseUtil.isFail(result.getRet())) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    @Override
    public void updateEnt(RemoteEntUpdateReqDto remoteEntUpdateReqDto) {
        JsonResult<Void> result = remoteSaasVersionAgentConfigService.updateEnt(remoteEntUpdateReqDto);
        if (JsonResponseUtil.isFail(result.getRet())) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    @Override
    public void deleteEnt(RemoteEntDeleteReqDto remoteEntDeleteReqDto) {
        JsonResult<Void> result = remoteSaasVersionAgentConfigService.deleteEnt(remoteEntDeleteReqDto);
        if (JsonResponseUtil.isFail(result.getRet())) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
    }

    @Override
    public RemoteSaasOrderResDto getOrderByBusTradeNo(String busTradeNo) {
        JsonResult<RemoteSaasOrderResDto> jsonResult = remoteSaasOrderService.getOrderByBusTradeNo(busTradeNo);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Long getCarBatchDeviceCount(Long carBatchId) {
        JsonResult<Long> jsonResult = remoteSaasOrderService.getCarBatchDeviceCount(carBatchId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<RemoteSaasOrderDetailResDto> getListByBusTradeNoList(List<String> busTradeNoList) {
        JsonResult<List<RemoteSaasOrderDetailResDto>> jsonResult = remoteSaasOrderService.getListByBusTradeNoList(busTradeNoList);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
