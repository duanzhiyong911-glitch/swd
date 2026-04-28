package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.api.pojo.device.MutiError;
import com.swd.ljdw.api.pojo.device.RemoteCarAddBatchReqDto;
import com.swd.ljdw.function.pack.entity.pojo.dto.ResetDeviceDto;

import java.util.List;

/**
 * @author zcone
 */
public interface CarManagerService {

    List<MutiError> carAddBatch(RemoteCarAddBatchReqDto reqDto);

    void resetDevice(ResetDeviceDto resetDeviceDto);

}
