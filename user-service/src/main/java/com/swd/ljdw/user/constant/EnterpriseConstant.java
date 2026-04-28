package com.swd.ljdw.user.constant;

import lombok.Getter;

/**
 * @author zcone
 */
public class EnterpriseConstant {

    public static final Long ROOT_PARENT_ID = -1L;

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

    @Getter
    public enum EntDelete {
        /** 可用 */
        DELETE(true),
        /** 停用 */
        UNDELETE(false);

        private final Boolean code;

        EntDelete(Boolean code) {
            this.code = code;
        }
    }

    @Getter
    public enum EntTypeBit {
        /** 经销商 */
        DISTRIBUTOR(0),
        /** 服务商 */
        SERVICE_PROVIDER(1),
        /** 政企 */
        GOVERNMENT_ENTERPRISE(2);

        private final Integer bit;
        private final Integer mask;

        EntTypeBit(Integer bit) {
            this.bit = bit;
            this.mask = 1 << bit;
        }

        public boolean isMatch(Integer entType) {
            return (getMask() & entType) == getMask();
        }
    }

    @Getter
    public enum EntType {
        /** 经销商 */
        DISTRIBUTOR(0),
        /** 服务商 */
        SERVICE_PROVIDER(1),
        /** 经销商+服务商 */
        DISTRIBUTOR_AND_SERVICE_PROVIDER(3),
        /** 政企 */
        GOVERNMENT_ENTERPRISE(2);

        private final Integer type;

        EntType(Integer type) {
            this.type = type;
        }
    }




}
