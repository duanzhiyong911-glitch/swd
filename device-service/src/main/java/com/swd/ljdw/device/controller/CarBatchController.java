package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarBatchService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.service.CarManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@RestController
@RequestMapping(RemoteCarBatchService.PATH)
public class CarBatchController implements RemoteCarBatchService {

    @Autowired
    private CarManagerService carManagerService;

    @Override
    public JsonResult<Void> deleteCarPrefillBatch(Long carBatchId) {
        carManagerService.deleteCarPrefillBatch(carBatchId);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> deleteCarPreUpgradeBatch(Long carBatchId) {
        carManagerService.deleteCarPreUpgradeBatch(carBatchId);
        return JsonResponseUtil.succ();
    }


}
