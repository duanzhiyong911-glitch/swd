package com.swd.ljdw.user.constant.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2024/2/22
 */
@Getter
public enum DepartmentEmployeeHeaders {
    /** 姓名 */
    NICK_NAME(116),
    /** 角色 */
    ROLE(115),
    /** 账号 */
    USER_NAME(98),
    /** 创建时间 */
    CREATE_TIME(83)
    ;
    public static final List<Integer> TRANS_CODE_LIST;

    static {
        List<Integer> temp = new LinkedList<>();
        for (DepartmentEmployeeHeaders value : DepartmentEmployeeHeaders.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }

    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;

    DepartmentEmployeeHeaders(Integer transCode) {
        this.transCode = transCode;
    }
}
