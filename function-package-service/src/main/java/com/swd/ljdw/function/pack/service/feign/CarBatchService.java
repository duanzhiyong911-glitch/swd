package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserAndIdReqDto;
import com.swd.ljdw.api.pojo.device.RemotePlatformUpdateReqDto;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;

import java.util.List;

/**
 * @author zcone
 */
public interface CarBatchService {


    void deleteCarPrefillBatch(Long carBatchId);

    void deleteCarPreUpgradeBatch(Long carBatchId);
}
