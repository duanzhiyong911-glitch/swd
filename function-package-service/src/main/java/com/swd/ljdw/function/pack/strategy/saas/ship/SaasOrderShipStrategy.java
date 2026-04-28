package com.swd.ljdw.function.pack.strategy.saas.ship;

import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionFunctionRuleLog;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;

import java.util.List;

/**
 * @author zcone
 */
public interface SaasOrderShipStrategy {

    Integer getOperateType();

    void ship(List<String> orderImeiList, SaasOrder saasOrder, SaasOrderVersionLog orderVersionLog, List<String> funcCodeList);

}
