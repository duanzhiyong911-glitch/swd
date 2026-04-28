package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.function.pack.RemoteEntDeleteReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntUpdateReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderDetailResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;

import java.util.List;

/**
 * @author LSY
 * @since 2024/5/27
 */
public interface FuncPackService {
    void updateChildEntVersionConfig(Long parentEntId, Long targetEntId, Integer entLevel, List<Long> entIdList);

    void updateEnt(RemoteEntUpdateReqDto remoteEntUpdateReqDto);

    void deleteEnt(RemoteEntDeleteReqDto remoteEntDeleteReqDto);

    RemoteSaasOrderResDto getOrderByBusTradeNo(String busTradeNo);

    Long getCarBatchDeviceCount(Long carBatchId);

    List<RemoteSaasOrderDetailResDto> getListByBusTradeNoList(List<String> busTradeNoList);
}
