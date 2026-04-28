package com.swd.ljdw.function.pack.controller.pack;

import com.swd.ljdw.api.feign.function.pack.RemoteClientOrderPackFuncRuleLogService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderPackFuncRuleLogVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;
import com.swd.ljdw.function.pack.service.ClientOrderPackageFunctionRuleLogService;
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
@Api(tags = "C端APP-功能规则日志")
@RestController
@RequestMapping(RemoteClientOrderPackFuncRuleLogService.PATH)
public class ClientOrderPackFuncRuleLogController implements RemoteClientOrderPackFuncRuleLogService {

    @Autowired
    private ClientOrderPackageFunctionRuleLogService clientOrderPackageFunctionRuleLogService;

    @Override
    @GetMapping("/selectByPackIdAndFuncId")
    public JsonResult<RemoteClientOrderPackFuncRuleLogVo> selectByPackIdAndFuncId(@RequestParam("packLogId") Long packLogId,
                                                                                  @RequestParam("funcId") Long funcId) {
        ClientOrderPackageFunctionRuleLog clientOrderPackageFunctionRuleLog = clientOrderPackageFunctionRuleLogService.selectByPackIdAndFuncId(packLogId, funcId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientOrderPackageFunctionRuleLog, RemoteClientOrderPackFuncRuleLogVo.class));
    }

}
