package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author zcone
 */
@Getter
public enum UserTableHeaders {
    /** 直属上级 */
    IMMEDIATE_SUPERIOR(97),
    /** 客户 */
    CUSTOMER(30),
    /** 账号 */
    ACCOUNT(98),
    /** 联系人 */
    CONTACT_PERSON(99),
    /** 电话 */
    TELEPHONE(100),
    /** 设备数量 */
    DEVICE_QUANTITY(TabelHeadersTranscodeConstant.DEVICE_COUNT),

    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (UserTableHeaders value : UserTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    UserTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
