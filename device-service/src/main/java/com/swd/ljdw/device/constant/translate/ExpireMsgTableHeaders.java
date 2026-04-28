package com.swd.ljdw.device.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author lrk
 * @date 2025/10/22
 */
@Getter
public enum ExpireMsgTableHeaders {

    /**
     * 序号
     */
    NUMBER(91003),

    /**
     * 设备名称
     */
    DEVICE_NAME(TabelHeadersTranscodeConstant.DEVICE_NAME),

    /**
     * 所属客户
     */
    ENT_NAME(TabelHeadersTranscodeConstant.ENT_NAME),

    /**
     * 到期类型
     */
    EXPIRE_TYPE(TabelHeadersTranscodeConstant.EXPIRE_TYPE),

    /**
     * 平台到期
     */
    PLATFORM_EXPIRATION_TIME(TabelHeadersTranscodeConstant.EXPIRE_TIME),

    /**
     * 用户到期
     */
    USER_EXPIRATION_TIME(4750),

    /**
     * 状态
     */
    STATUS(61);

    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (ExpireMsgTableHeaders value : ExpireMsgTableHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    private final Integer transCode;

    ExpireMsgTableHeaders(Integer transCode) {
        this.transCode = transCode;
    }

}
