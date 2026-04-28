package com.swd.ljdw.device.constant;

public class CarBussinessConstant {


    public enum MileageMaintenanceEnum {
        /**
         * 首次达到100km
         */
        PRE_100_KM(1, "首次达到100km"),
        /**
         * 达到指定里程
         */
        ARRIVAL_MILEAGE(2, "达到指定里程"),
        /**
         * 邮箱设定前3天
         */
        PRE_3_DAY(3, "邮箱设定前3天"),
        /**
         * 到达邮箱指定日期
         */
        TIME_UP(4, "到达邮箱指定日期");


        private int code;
        private String msg;

        MileageMaintenanceEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }

        public static MileageMaintenanceEnum valueTo(int code) {
            for (MileageMaintenanceEnum item : MileageMaintenanceEnum.values()) {
                if (item.code == code) {
                    return item;
                }
            }
            return null;
        }

    }
}
