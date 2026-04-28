package com.swd.ljdw.device.service;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/2/2
 */
public interface CarInfoHandler {
    String handleInfo();
    void handle(String imei, String value, LocalDateTime changeTime);

    CarInfoHandler DEFAULT = new DefaultCarInfoHandler();

    class DefaultCarInfoHandler implements CarInfoHandler {
        public static final String HANDLE_INFO = "DEFAULT";

        private DefaultCarInfoHandler(){}

        @Override
        public String handleInfo() {
            return HANDLE_INFO;
        }

        @Override
        public void handle(String imei, String value, LocalDateTime changeTime) {
            // do nothing
        }
    }
}
