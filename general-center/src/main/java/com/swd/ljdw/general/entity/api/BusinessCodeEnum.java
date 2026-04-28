package com.swd.ljdw.general.entity.api;

/**
 * <b>仅用于旧B端openApi或者旧B端定制Api。SAAS新增的接口不应使用此类</b>
 * @see EErrorType
 * @see ResponseVo
 */
@Deprecated
public interface BusinessCodeEnum {

    String getValue();

    String getEnumName();
}
