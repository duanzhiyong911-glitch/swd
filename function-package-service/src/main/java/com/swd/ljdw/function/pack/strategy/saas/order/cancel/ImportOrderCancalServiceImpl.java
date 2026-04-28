package com.swd.ljdw.function.pack.strategy.saas.order.cancel;

import com.swd.ljdw.function.pack.entity.po.SaasOrder;
import com.swd.ljdw.function.pack.strategy.saas.order.SassOrderCancalService;
import com.swd.ljdw.function.pack.strategy.saas.order.common.SaasOrderCommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 导入订单取消
 */
@Slf4j
@Service
public class ImportOrderCancalServiceImpl implements SassOrderCancalService {

    @Autowired
    private SaasOrderCommonService saasOrderCommonService;

    @Override
    public void cancelOrder(SaasOrder saasOrder) {
         saasOrderCommonService.cancelOrder(saasOrder);
    }
}
