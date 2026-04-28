package com.swd.ljdw.function.pack.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.*;

/**
 * @author zcone
 */
@Getter
public enum SaasOrderTableHeaderTranslate {
    SERIAL_NUMBER("序号", 14),
    ORDER_NUMBER("订单号",113),
    OPERATOR("操作者",89),
    TYPE_OF_ACTION("操作类型", 88),
    ORDER_AMOUNT("订单金额",559),
    PAYMENT_METHODS("支付方式",564),
    TIME("时间",326),
    STATUS("状态", 61),
    FLOWING_WATER_NUMBER("流水号",565),
    ;
    public static final Map<String,Integer> TRANS_CODE_MAP;
    public static final List<Integer> TRANS_CODE_LIST;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;

    static {
        Map<String,Integer> temp = new HashMap<>();
        ArrayList<Integer> list = new ArrayList<>();
        for (SaasOrderTableHeaderTranslate value : SaasOrderTableHeaderTranslate.values()) {
            temp.put(value.getVersionName(), value.getTransCode());
            list.add(value.getTransCode());
        }
        TRANS_CODE_MAP = Collections.unmodifiableMap(temp);
        TRANS_CODE_LIST = Collections.unmodifiableList(list);
    }

    private final String versionName;
    private final Integer transCode;

    SaasOrderTableHeaderTranslate(String versionName, Integer transCode) {
        this.versionName = versionName;
        this.transCode = transCode;
    }
}
