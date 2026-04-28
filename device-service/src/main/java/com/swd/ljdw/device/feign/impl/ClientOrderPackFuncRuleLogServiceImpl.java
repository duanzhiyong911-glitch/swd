package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.function.pack.RemoteClientOrderPackFuncRuleLogService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderPackFuncRuleLogVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientOrderPackFuncRuleLogConvertor;
import com.swd.ljdw.device.entity.pojo.ClientOrderPackFuncRuleLog;
import com.swd.ljdw.device.feign.ClientOrderPackFuncRuleLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientOrderPackFuncRuleLogServiceImpl implements ClientOrderPackFuncRuleLogService {

    @Autowired
    private RemoteClientOrderPackFuncRuleLogService remoteClientOrderPackFuncRuleLogService;

    @Override
    public ClientOrderPackFuncRuleLog selectByPackIdAndFuncId(Long packLogId, Long funcId) {
        JsonResult<RemoteClientOrderPackFuncRuleLogVo> jsonResult = remoteClientOrderPackFuncRuleLogService.selectByPackIdAndFuncId(packLogId, funcId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientOrderPackFuncRuleLogConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
