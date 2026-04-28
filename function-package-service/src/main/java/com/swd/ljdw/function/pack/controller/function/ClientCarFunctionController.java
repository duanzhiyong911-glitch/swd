package com.swd.ljdw.function.pack.controller.function;

import com.swd.ljdw.api.feign.function.pack.RemoteClientCarFunctionService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientCarFunctionVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.ToClientCarFunction;
import com.swd.ljdw.function.pack.entity.pojo.function.CarFunction;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientCarFunctionDto;
import com.swd.ljdw.function.pack.service.CarFunctionService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zcone
 */
@Api(tags = "C端APP-车辆功能")
@RestController
@RequestMapping(RemoteClientCarFunctionService.PATH)
public class ClientCarFunctionController implements RemoteClientCarFunctionService {

    @Autowired
    private CarFunctionService carFunctionService;

    @Override
    @GetMapping("/selectUnionServerTime")
    public JsonResult<RemoteClientCarFunctionVo> selectUnionServerTime(@RequestParam("deviceId") Long deviceId, @RequestParam("funcId") Long funcId) {
        ClientCarFunctionDto clientCarFunctionDto = carFunctionService.selectUnionServerTime(deviceId, funcId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientCarFunctionDto, RemoteClientCarFunctionVo.class));
    }

    @Override
    @GetMapping("/getCarFunctionByCarIdAndFuncId")
    public JsonResult<RemoteClientCarFunctionVo> getCarFunctionByCarIdAndFuncId(@RequestParam("deviceId") Long deviceId, @RequestParam("funcId") Long funcId) {
        CarFunction carFunction = carFunctionService.getCarFunctionByCarIdAndFuncId(deviceId, funcId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(carFunction, RemoteClientCarFunctionVo.class));
    }

}
