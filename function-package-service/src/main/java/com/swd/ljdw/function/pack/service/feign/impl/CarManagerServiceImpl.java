package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteCarManagerService;
import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchReqDto;
import com.swd.ljdw.api.pojo.device.RemoteClientResetDeviceDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.pojo.dto.ResetDeviceDto;
import com.swd.ljdw.function.pack.service.feign.CarManagerService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarManagerServiceImpl implements CarManagerService {

    @Autowired
    private RemoteCarManagerService remoteCarManagerService;

    @Override
    public List<MutiError> carAddBatch(RemoteCarAddBatchReqDto reqDto) {
        JsonResult<List<MutiError>> jsonResult = remoteCarManagerService.carAddBatch(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public void resetDevice(ResetDeviceDto resetDeviceDto) {
        remoteCarManagerService.resetDevice(BeanUtil.copyToEntity(resetDeviceDto, RemoteClientResetDeviceDto.class));
    }

}
