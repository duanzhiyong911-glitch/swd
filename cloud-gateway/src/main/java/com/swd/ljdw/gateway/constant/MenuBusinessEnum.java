package com.swd.ljdw.gateway.constant;

import lombok.Getter;

import java.util.*;

/**
 * @author LSY
 * @since 2024/6/12
 */
@Getter
public enum MenuBusinessEnum {
    PC_B(1, Arrays.asList(ClientTypeConstant.PC), UserConstant.USER_BUZ_TOB),
    PC_C(2, Arrays.asList(ClientTypeConstant.PC), UserConstant.USER_BUZ_TOC),
    APP_B(3, Arrays.asList(ClientTypeConstant.ANDROID, ClientTypeConstant.IOS), UserConstant.USER_BUZ_TOB),
    APP_C(4, Arrays.asList(ClientTypeConstant.ANDROID, ClientTypeConstant.IOS), UserConstant.USER_BUZ_TOC);

    final Integer menuBusiness;
    final List<String> clientTypeArr;
    final Integer buzType;

    static final Map<String, MenuBusinessEnum> MAP;

    static {
        Map<String, MenuBusinessEnum> temp = new HashMap<>();
        for (MenuBusinessEnum menuBusinessEnum : MenuBusinessEnum.values()) {
            Integer enumBuzType = menuBusinessEnum.getBuzType();
            for (String clientType : menuBusinessEnum.getClientTypeArr()) {
                temp.put(getKey(clientType, enumBuzType), menuBusinessEnum);
            }
        }
        MAP = Collections.unmodifiableMap(temp);
    }

    MenuBusinessEnum(Integer menuBusiness, List<String> clientTypeArr, Integer buzType) {
        this.menuBusiness = menuBusiness;
        this.clientTypeArr = clientTypeArr;
        this.buzType = buzType;
    }

    private static String getKey(String clientType, Integer buzType) {
        return clientType + "_" + buzType;
    }

    public static Integer getMenuBusiness(String clientType, Integer buzType) {
        MenuBusinessEnum menuBusinessEnum = MAP.get(getKey(clientType, buzType));
        return Objects.isNull(menuBusinessEnum) ? null : menuBusinessEnum.getMenuBusiness();
    }
}
