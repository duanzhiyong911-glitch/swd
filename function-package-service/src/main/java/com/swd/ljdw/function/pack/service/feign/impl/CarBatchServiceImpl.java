package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteCarBatchService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.CarConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;
import com.swd.ljdw.function.pack.service.feign.CarBatchService;
import com.swd.ljdw.function.pack.service.feign.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class CarBatchServiceImpl implements CarBatchService {

    @Autowired
    private RemoteCarBatchService remoteCarBatchService;

    @Override
    public void deleteCarPrefillBatch(Long carBatchId) {
        remoteCarBatchService.deleteCarPrefillBatch(carBatchId);
    }

    @Override
    public void deleteCarPreUpgradeBatch(Long carBatchId) {
        remoteCarBatchService.deleteCarPreUpgradeBatch(carBatchId);
    }


}
