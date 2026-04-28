package com.swd.ljdw.commons.constant;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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

    // 所有国外环境
    private static final List<String> APP_CLIENT_TYPE = Collections.unmodifiableList(Arrays.asList(
            ANDROID, IOS
    ));

    public static String getClientTypeStr(HttpServletRequest request) {
        return request.getHeader("clientType");
    }

    public static Integer getClientType(HttpServletRequest request) {
        return getClientType(getClientTypeStr(request));
    }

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

    public static List<String> getAppClientType() {
        return APP_CLIENT_TYPE;
    }

}
