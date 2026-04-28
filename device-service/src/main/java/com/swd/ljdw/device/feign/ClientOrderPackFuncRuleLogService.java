package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.ClientOrderPackFuncRuleLog;

/**
 * @author zcone
 */
public interface ClientOrderPackFuncRuleLogService {

    ClientOrderPackFuncRuleLog selectByPackIdAndFuncId(Long packLogId, Long funcId);

}
