package com.swd.ljdw.function.pack.controller.function;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionServerTimeService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionServerTimeVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientFunctionServerTime;
import com.swd.ljdw.function.pack.service.ClientFunctionServerTimeService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "C端APP-功能时长")
@RestController
@RequestMapping(RemoteClientFunctionServerTimeService.PATH)
public class ClientFunctionServerTimeController extends AbstractController implements RemoteClientFunctionServerTimeService {

    @Autowired
    private ClientFunctionServerTimeService clientFunctionServerTimeService;

    @Override
    @GetMapping("/selectByDeviceId")
    public JsonResult<List<RemoteClientFunctionServerTimeVo>> selectByDeviceId(@RequestParam("deviceId") Long deviceId, @RequestParam("funcId") Long funcId) {
        List<ClientFunctionServerTime> list = clientFunctionServerTimeService.selectByDeviceId(deviceId, funcId);
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteClientFunctionServerTimeVo.class));
    }
}
