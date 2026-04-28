package com.swd.ljdw.function.pack.controller.function;

import com.swd.ljdw.api.feign.function.pack.RemoteClientFunctionAddService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionAddVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.ClientFunctionAdd;
import com.swd.ljdw.function.pack.service.ClientFunctionAddService;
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
@Api(tags = "C端APP-功能叠加")
@RestController
@RequestMapping(RemoteClientFunctionAddService.PATH)
public class ClientFunctionAddController implements RemoteClientFunctionAddService {

    @Autowired
    private ClientFunctionAddService clientFunctionAddService;

    @Override
    @GetMapping("/selectFuncList")
    public JsonResult<List<RemoteClientFunctionAddVo>> selectFuncList(@RequestParam("carId") Long carId,
                                                                      @RequestParam("funcId") Long funcId) {
        List<ClientFunctionAdd> clientFunctionAdds = clientFunctionAddService.selectFuncList(carId, funcId);
        return JsonResponseUtil.succ(BeanUtil.copyToList(clientFunctionAdds, RemoteClientFunctionAddVo.class));
    }

}
