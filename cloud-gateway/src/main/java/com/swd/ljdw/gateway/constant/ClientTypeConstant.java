package com.swd.ljdw.gateway.constant;

import java.util.Objects;

/**
 * @author zcone
 */
public class ClientTypeConstant {

    public static final Integer CLIENT_DEFAULT = 0;
    public static final Integer CLIENT_PC = 1;
    public static final Integer CLIENT_ANDROID = 2;
    public static final Integer CLIENT_IOS = 3;

    public static final String PC = "pc";
    public static final String ANDROID = "android";
    public static final String IOS = "ios";

    public static Integer getClientType(String  clientType){
        if (Objects.equals(clientType, ANDROID) ) {
            return CLIENT_ANDROID;
        }
        if (Objects.equals(clientType, IOS)) {
            return CLIENT_IOS;
        }
        if (Objects.equals(clientType, PC)) {
            return CLIENT_PC;
        }
        return CLIENT_DEFAULT;
    }

}
