package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteClientCarServiceService;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceUpdateDto;
import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarServiceVo;
import com.swd.ljdw.device.service.ToClientCarService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "C端APP-车辆服务")
@RestController
@RequestMapping(RemoteClientCarServiceService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ClientCarServiceController extends AbstractController implements RemoteClientCarServiceService {

    @Autowired
    private ToClientCarService toClientCarService;

    @Override
    public JsonResult<RemoteClientCarServiceVo> getByCarId(Long carId) {
        ToClientCarServiceVo carServiceVo = toClientCarService.getByCarId(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carServiceVo, RemoteClientCarServiceVo.class));
    }

    @Override
    @PostMapping("/updateExpTime")
    public JsonResult<Void> updateExpTime(@RequestBody RemoteClientCarServiceUpdateDto updateDto) {
        toClientCarService.updateExpTime(updateDto.getCarId(), updateDto.getExpTime());
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/updateCarServiceInfo")
    public JsonResult<Void> updateCarServiceInfo(@RequestBody RemoteClientCarServiceUpdateDto updateDto) {
        toClientCarService.updateCarServiceInfo(updateDto.getCarId());
        return JsonResponseUtil.succ();
    }

}
