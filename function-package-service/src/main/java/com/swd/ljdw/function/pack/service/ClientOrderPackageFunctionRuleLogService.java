package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.function.ClientOrderPackageFunctionRuleLog;

import java.util.List;

/**
 * @ClassName ClientFunctionRuleLogService
 * @Author wuyz
 * @Date 2023/4/6 13:54
 **/
public interface ClientOrderPackageFunctionRuleLogService {

    /**
     * 保存功能规则日志
     * @param packId
     * @param customPackageLog
     */
    void saveFunctionRuleLog(Long packId, ClientOrderPackageLog clientOrderPackageLog);

    ClientOrderPackageFunctionRuleLog selectByPackIdAndFuncId(Long packLogId, Long funcPackageActiveLong);

    List<ClientOrderPackageFunctionRuleLog> selectByPackLogId(Long packLogId);
}
