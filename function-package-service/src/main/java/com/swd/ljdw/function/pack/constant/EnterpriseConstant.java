package com.swd.ljdw.function.pack.constant;

import lombok.Getter;

/**
 * @author zcone
 */
public class EnterpriseConstant {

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
}
