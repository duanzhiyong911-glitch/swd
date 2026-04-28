package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.feign.device.RemoteSaasCarBatchProcessService;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarBatchProcessDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.req.DeleteCarRefillReqDto;
import com.swd.ljdw.device.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zcone
 */
@RestController
@RequestMapping(RemoteSaasCarBatchProcessService.PATH)
public class SaasCarBatchProcessController implements RemoteSaasCarBatchProcessService {

    @Autowired
    private CarService carService;

    @Override
    @GetMapping(value = "/getByCarBatchId")
    public JsonResult<List<RemoteSaasCarBatchProcessDto>> getByCarBatchId(Long carBatchId, Integer operateType) {
        List<RemoteSaasCarBatchProcessDto> list = carService.getByCarBatchId(carBatchId, operateType);
        return JsonResponseUtil.succ(list);
    }

    @Override
    public JsonResult<Boolean> deleteByCarBatchId(Long carBatchId, Integer operateType) {
        return JsonResponseUtil.succ(carService.deleteByCarBatchId(carBatchId, operateType));
    }


}
