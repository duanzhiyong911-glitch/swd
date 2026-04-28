package com.swd.ljdw.function.pack.service.impl;

import com.swd.ljdw.function.pack.constant.translate.SaasOrderTableHeaderTranslate;
import com.swd.ljdw.function.pack.service.ExcelHeaderBuilderService;
import com.swd.ljdw.function.pack.service.LanguageTransService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 设置excel的表头
 */
@Service
public class ExcelHeaderBuilderServiceImpl implements ExcelHeaderBuilderService {

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public String getSaasOrderListHeaders(String lang) {
        // 设置表头
        StringBuilder tableHeaders = new StringBuilder();
        Map<Integer, String> translateMap = languageTransService.translate(SaasOrderTableHeaderTranslate.TRANS_TYPE.getType(), SaasOrderTableHeaderTranslate.TRANS_CODE_LIST, lang);
        tableHeaders.append(translateMap.get(SaasOrderTableHeaderTranslate.SERIAL_NUMBER.getTransCode())).append("|0,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.ORDER_NUMBER.getTransCode())).append("|1,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.OPERATOR.getTransCode())).append("|2,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.TYPE_OF_ACTION.getTransCode())).append("|3,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.ORDER_AMOUNT.getTransCode())).append("|4,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.PAYMENT_METHODS.getTransCode())).append("|5,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.TIME.getTransCode())).append("|6,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.STATUS.getTransCode())).append("|7,0#")
                .append(translateMap.get(SaasOrderTableHeaderTranslate.FLOWING_WATER_NUMBER.getTransCode())).append("|8,0#");
        return tableHeaders.toString();
    }

}
