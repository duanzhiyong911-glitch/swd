package com.swd.ljdw.commons.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

/**
 * @author zcone
 */
public class RoleConstant {

    public static final Long ADMIN_ROLE_ID = 1L;


    @Getter
    @AllArgsConstructor
    public enum Role {
        /** B端-swd-超级管理员 */
        TOB_SWD_SUPER_ADMIN(1L),
        /** B端-经销商-超级管理员 */
        TOB_AGENT_SUPER_ADMIN(2L),
        /** B端-政企-超级管理员 */
        TOB_GOVT_SUPER_ADMIN(3L),
        /** B端-普通用户-超级管理员 */
        TOB_COMMON_USER_SUPER_ADMIN(4L),
        /**
         * 体验账号
         */
        TOB_EXPERIENCE_ACCOUNT(5L),
        /**
         * 单设备
         */
        TOB_SINGLE_DEVICE_LOGIN_USERS(6L),
        /**
         * 监管员
         */
        TOB_SUPERVISOR(7L),
        /**
         * 邮件注册用户
         */
        TOB_EMAIL_LOGIN_USERS(8L),
        ;
        /** 角色id */
        private final Long roleId;
    }

    @Getter
    @AllArgsConstructor
    public enum RoleStatus {
        /** 启用 */
        ENABLE(1),
        /** 禁用 */
        DISABLE(2),
        ;
        private final Integer status;
    }

    @Getter
    @AllArgsConstructor
    public enum RoleType {
        SUPER_ADMIN(1),
        ADMIN(2),
        SALESMAN(3),
        MEMBER(4);
        private final Integer type;

        public boolean isMatch(Integer type) {
            return Objects.equals(getType(), type);
        }
    }


    /** 超级管理员类型数据权限 */
    public static final List<Long> ROLE_TYPE_SUPER_ADMIN = Collections.unmodifiableList(Arrays.asList(
            Role.TOB_SWD_SUPER_ADMIN.getRoleId(),
            Role.TOB_AGENT_SUPER_ADMIN.getRoleId(),
            Role.TOB_GOVT_SUPER_ADMIN.getRoleId(),
            Role.TOB_SINGLE_DEVICE_LOGIN_USERS.getRoleId(),
            Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(),
            Role.TOB_COMMON_USER_SUPER_ADMIN.getRoleId(),
            Role.TOB_SUPERVISOR.getRoleId()
    ));

    /** 管理员类型数据权限 */
    public static final List<Long> ROLE_TYPE_ADMIN = Collections.unmodifiableList(Arrays.asList(
            Role.TOB_SWD_SUPER_ADMIN.getRoleId(),
            Role.TOB_AGENT_SUPER_ADMIN.getRoleId(),
            Role.TOB_GOVT_SUPER_ADMIN.getRoleId(),
            Role.TOB_COMMON_USER_SUPER_ADMIN.getRoleId()
    ));

    /** 成员类型数据权限 */
    public static final List<Long> ROLE_TYPE_MEMBER = Collections.unmodifiableList(Arrays.asList(
//            Role.TOB_GOVT_MEMBER.getRoleId()
    ));

    /** 业务员类型数据权限 */
    public static final List<Long> ROLE_TYPE_SALESMAN = Collections.unmodifiableList(Arrays.asList(
//            Role.TOB_SWD_BUSINESS.getRoleId(),
//            Role.TOC_SWD_BUSINESS.getRoleId()
    ));

    /* 各企业类型对应的超管角色 */
    public static final Map<Integer/* entType*/, Role> ENT_TYPE_SUPER_ROLE_MAP;

    static {
        Map<Integer, Role> temp = new HashMap<>();
        temp.put(EntType.DISTRIBUTOR.getValue(), Role.TOB_AGENT_SUPER_ADMIN);
        temp.put(EntType.GOVERNMENT_ENTERPRISE.getValue(), Role.TOB_GOVT_SUPER_ADMIN);
        temp.put(EntType.COMMON_USER.getValue(), Role.TOB_COMMON_USER_SUPER_ADMIN);
        ENT_TYPE_SUPER_ROLE_MAP = Collections.unmodifiableMap(temp);
    }
}
