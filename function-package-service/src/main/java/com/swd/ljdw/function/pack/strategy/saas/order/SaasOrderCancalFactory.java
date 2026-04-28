package com.swd.ljdw.function.pack.strategy.saas.order;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.SaasOrderConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.function.pack.strategy.saas.order.cancel.ImportOrderCancalServiceImpl;
import com.swd.ljdw.function.pack.strategy.saas.order.cancel.ReFillOrderCancalServiceImpl;
import com.swd.ljdw.function.pack.strategy.saas.order.cancel.UpGradeOrderCancalServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SaasOrderCancalFactory {

    @Autowired
    private ImportOrderCancalServiceImpl importOrderCancalService;

    @Autowired
    private ReFillOrderCancalServiceImpl reFillOrderCancalService;

    @Autowired
    private UpGradeOrderCancalServiceImpl upGradeOrderCancalService;

    public SassOrderCancalService getOrderhandler(Integer operateType){
        if (SaasOrderConstant.OperateType.DEVICE_IMPORT.getOperateType().equals(operateType)){
            return importOrderCancalService;
        } else if (SaasOrderConstant.OperateType.VERSION_RENEW.getOperateType().equals(operateType)) {
            return reFillOrderCancalService;
        } else if (SaasOrderConstant.OperateType.VERSION_UPGRADE.getOperateType().equals(operateType)) {
            return upGradeOrderCancalService;
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }
}
