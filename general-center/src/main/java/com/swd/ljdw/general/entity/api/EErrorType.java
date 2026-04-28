package com.swd.ljdw.general.entity.api;


/**
 * 错误码及含义定义<br/>
 * <b>仅用于旧B端openApi或者旧B端定制Api。SAAS新增的接口不应使用此类</b>
 * @author qiuqh
 * @modified  统一用英文
 * 2020年8月26日 下午17:17:17
 * @see ResponseVo
 * @see BusinessCodeEnum
 */
@Deprecated
public enum EErrorType implements BusinessCodeEnum {

    /**
     * 错误码和错误信息
     */
    INSUFFICIENT_PERMISSIONS("-3", "31002","权限不足"),

    CARID_OR_IMEI_IS_NOT_NULL("-18", "31017","车辆ID或IMEI不能为空"),
    /**
     * 未知异常
     */
    UNKNOWN_ERROR("-99999", "99999", "未知异常"),

    ;

    /**
     * 错误码
     */
    private final String value;

    /**
     * 新的编码
     */
    private final String code;
    /**
     * 描述
     */
    private final String name;

    /**
     * Value to e error type.
     *
     * @param value the value
     * @return the e error type
     */
    public static EErrorType valueTo(String value) {

        for (EErrorType item : EErrorType.values()) {
            if (item.value.equals(value)) {
                return item;
            }
        }
        return UNKNOWN_ERROR;
    }

    public static EErrorType getEnumByCode(String value) {
        for (EErrorType item : EErrorType.values()) {
            if (item.value.equals(value) || item.code.equals(value)) {
                return item;
            }
        }
        return UNKNOWN_ERROR;
    }

    /**
     * Gets value.
     *
     * @return the value
     */
    @Override
    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    /**
     * Gets enum name.
     *
     * @return the enum name
     */
    public String getEnumName() {
        return name;
    }

    private EErrorType(String value, String code, String name) {
        this.value = value;
        this.code = code;
        this.name = name;
    }


}