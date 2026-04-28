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
public enum DriverTableHeaders {
    /** 序号 */
    SERIAL_NUMBER(TabelHeadersTranscodeConstant.SERIAL_NUMBER),
    /** 司机名称 */
    DRIVER_NAME(TabelHeadersTranscodeConstant.DRIVER_NAME),
    /** 所属客户 */
    ENT_NAME(TabelHeadersTranscodeConstant.ENT_NAME),
    /** 司机卡号 */
    DRIVER_NUMBER(TabelHeadersTranscodeConstant.DRIVER_NUMBER),
    /** 联系方式 */
    CONTACT_INFORMATION(TabelHeadersTranscodeConstant.CONTACT_INFORMATION),
    /** 邮箱 */
    EMAIL(TabelHeadersTranscodeConstant.EMAIL),
    /** 身份证号 */
    IC_NUMBER(TabelHeadersTranscodeConstant.IC_NUMBER),
    /** 员工号 */
    STAFF_ID(TabelHeadersTranscodeConstant.STAFF_ID),
    /** 团队 */
    TEAM(TabelHeadersTranscodeConstant.TEAM),
    /** 地区 */
    REGION(TabelHeadersTranscodeConstant.REGION),
    /** 库存仓 */
    HUB(TabelHeadersTranscodeConstant.HUB),
    /** 备注 */
    REMARK(TabelHeadersTranscodeConstant.REMARKS)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DriverTableHeaders value : DriverTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DriverTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
