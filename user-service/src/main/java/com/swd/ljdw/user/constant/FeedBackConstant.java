package com.swd.ljdw.user.constant;

/**
 *意见反馈
 * @author: saiuna
 * @Date: 2020/12/17  15:02
 */
public class FeedBackConstant {


    public enum StateEnum {
        /**
         * 未处理 0
         */
        UN_SOLVED(0, "未处理"),
        /**
         * 处理中 1
         */
        SOLVING(1, "处理中"),
        /**
         * 已处理 2
         */
        SOLVED(2, "已处理"),
        /**
         * 感谢反馈 3
         */
        THANKS(3, "感谢反馈"),
        /**
         * 不予处理 4
         */
        IGNORE(4, "不予处理");

        private int code;
        private String msg;

        StateEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }

}
