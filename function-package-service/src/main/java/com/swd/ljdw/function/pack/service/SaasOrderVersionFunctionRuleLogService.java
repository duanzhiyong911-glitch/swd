package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionFunctionRuleLog;

/**
 * @author zcone
 */
public interface SaasOrderVersionFunctionRuleLogService extends IService<SaasOrderVersionFunctionRuleLog> {

    @Deprecated
    void saveVersionRuleLog(Long versionId, Long orderVersionLogId);

}
