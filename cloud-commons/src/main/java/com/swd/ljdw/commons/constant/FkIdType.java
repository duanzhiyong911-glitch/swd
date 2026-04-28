package com.swd.ljdw.commons.constant;

import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/22
 */
public interface FkIdType {
    /** 企业 */
    int ENT = 1;
    /** 部门 */
    int DEPT = 2;
    /** 成员 */
    int EMPLOYEE = 3;
    /** 设备 */
    int DEVICE = 4;
    /** C端用户 */
    int CLIENT_USER = 5;
    /** 邮箱注册用户 */
    int EMAIL = 10;

    static Integer fromUserType(Integer userType) {
        if (Objects.equals(userType, UserConstant.USER_TYPE_SAAS)) {
            return FkIdType.EMPLOYEE;
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CAR)) {
            return FkIdType.DEVICE;
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CLIENT)) {
            return FkIdType.CLIENT_USER;
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_EMAIL)) {
            return FkIdType.EMAIL;
        } else {
            return null;
        }
    }
}
