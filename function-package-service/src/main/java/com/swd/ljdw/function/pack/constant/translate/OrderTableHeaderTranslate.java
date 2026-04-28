package com.swd.ljdw.function.pack.constant.translate;

import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.*;

/**
 * @author zcone
 */
@Getter
public enum OrderTableHeaderTranslate {

    SERIAL_NUMBER("序号", 14),
    RECHARGE_NUMBER("充值单号",555),
    RECHARGER("充值者",556),
    PACKAGE_TYPE("套餐类型", 557),
    PACKAGE_NAME("套餐名称",558),
    ORDER_AMOUNT("订单金额",559),
    PAYMENT_METHODS("付款方式", 560),
    PAYMENT_TIME("付款时间",561),
    ORDER_STATUS("订单状态", 562),
    ORDER_CREATION_TIME("订单创建时间", 563),
    ;
    public static final Map<String,Integer> TRANS_CODE_MAP;
    public static final List<Integer> TRANS_CODE_LIST;
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.OTHER;

    static {
        Map<String,Integer> temp = new HashMap<>();
        ArrayList<Integer> list = new ArrayList<>();
        for (OrderTableHeaderTranslate value : OrderTableHeaderTranslate.values()) {
            temp.put(value.getVersionName(), value.getTransCode());
            list.add(value.getTransCode());
        }
        TRANS_CODE_MAP = Collections.unmodifiableMap(temp);
        TRANS_CODE_LIST = Collections.unmodifiableList(list);
    }

    private final String versionName;
    private final Integer transCode;

    OrderTableHeaderTranslate(String versionName, Integer transCode) {
        this.versionName = versionName;
        this.transCode = transCode;
    }
}
