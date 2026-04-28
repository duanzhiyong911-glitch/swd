package com.swd.ljdw.user.constant;

import lombok.Getter;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Getter
public enum EntStatus {
    /** 可用 */
    ENABLE(0),
    /** 停用 */
    UNABLE(1);

    private final Integer code;

    EntStatus(Integer code) {
        this.code = code;
    }
}
