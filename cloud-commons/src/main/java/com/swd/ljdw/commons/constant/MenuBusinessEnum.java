package com.swd.ljdw.commons.constant;

import lombok.Getter;

import java.util.*;

/**
 * @author LSY
 * @since 2024/6/12
 */
@Getter
public enum MenuBusinessEnum {
    PC_B(1, MenuBusinessTypeConstant.PC, Arrays.asList(ClientTypeConstant.PC), UserConstant.USER_BUZ_TOB),
    PC_C(2, MenuBusinessTypeConstant.PC, Arrays.asList(ClientTypeConstant.PC), UserConstant.USER_BUZ_TOC),
    APP_B(3, MenuBusinessTypeConstant.APP, Arrays.asList(ClientTypeConstant.ANDROID, ClientTypeConstant.IOS), UserConstant.USER_BUZ_TOB),
    APP_C(4, MenuBusinessTypeConstant.APP, Arrays.asList(ClientTypeConstant.ANDROID, ClientTypeConstant.IOS), UserConstant.USER_BUZ_TOC);

    final Integer menuBusiness;
    final String type;
    final List<String> clientTypeArr;
    final Integer buzType;

    static final Map<String, MenuBusinessEnum> CLIENT_TYPE_MAP;
    static final Map<String, MenuBusinessEnum> TYPE_MAP;

    static {
        Map<String, MenuBusinessEnum> keyTemp = new HashMap<>();
        Map<String, MenuBusinessEnum> typeTemp = new HashMap<>();
        for (MenuBusinessEnum menuBusinessEnum : MenuBusinessEnum.values()) {
            Integer enumBuzType = menuBusinessEnum.getBuzType();
            for (String clientType : menuBusinessEnum.getClientTypeArr()) {
                keyTemp.put(getKey(clientType, enumBuzType), menuBusinessEnum);
            }
            String menuBusinessType = menuBusinessEnum.getType();
            typeTemp.put(getKey(menuBusinessType, enumBuzType), menuBusinessEnum);
        }
        CLIENT_TYPE_MAP = Collections.unmodifiableMap(keyTemp);
        TYPE_MAP = Collections.unmodifiableMap(typeTemp);
    }

    MenuBusinessEnum(Integer menuBusiness, String type, List<String> clientTypeArr, Integer buzType) {
        this.menuBusiness = menuBusiness;
        this.type = type;
        this.clientTypeArr = clientTypeArr;
        this.buzType = buzType;
    }

    private static String getKey(String type, Integer buzType) {
        return type + "_" + buzType;
    }

    public static Integer getMenuBusinessByClientType(String clientType, Integer buzType) {
        MenuBusinessEnum menuBusinessEnum = CLIENT_TYPE_MAP.get(getKey(clientType, buzType));
        return Objects.isNull(menuBusinessEnum) ? null : menuBusinessEnum.getMenuBusiness();
    }

    public static Integer getMenuBusinessByMenuBusinessType(String menuBusinessType, Integer buzType) {
        MenuBusinessEnum menuBusinessEnum = TYPE_MAP.get(getKey(menuBusinessType, buzType));
        return Objects.isNull(menuBusinessEnum) ? null : menuBusinessEnum.getMenuBusiness();
    }
}
