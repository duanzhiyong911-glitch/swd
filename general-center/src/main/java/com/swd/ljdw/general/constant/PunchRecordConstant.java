package com.swd.ljdw.general.constant;

public class PunchRecordConstant {

    public enum workTypeEnum {
        /**
         * 上班 1
         */
        ON_WORK(1, "上班"),
        /**
         * 下班 2
         */
        OFF_WORK(2, "下班");

        private int code;
        private String msg;

        workTypeEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        /**
         * 获取枚举含义
         * @author saiuna
         * @Date: 2021/4/7  14:24
         */
        public static String getMsgByCode(int code) {
            return code == ON_WORK.getCode() ? ON_WORK.getMsg() : OFF_WORK.getMsg();
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }

    public enum stateEnum {
        /**
         * 正常 0
         */
        NORMAL(0, "正常"),
        /**早退*/
        LEAVE_EARLY(1, "早退"),
        /**迟到*/
        LATE(2, "迟到");

        private int code;
        private String msg;

        stateEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        /**
         * 匹配获取枚举含义
         * @author saiuna
         * @Date: 2021/4/7  14:24
         */
        public static String getMsgByCode(int code) {
            stateEnum[] numEnums = stateEnum.values();
            for (stateEnum state : numEnums) {
                if (state.code == code) {
                    return state.msg;
                }
            }
            return "";
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }
}
