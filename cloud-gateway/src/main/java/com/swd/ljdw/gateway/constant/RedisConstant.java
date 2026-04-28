package com.swd.ljdw.gateway.constant;

/**
 * @author LSY
 * @since 2023/12/15
 */
public interface RedisConstant {

    String FUNC_CODE = "funcCode";

    String CAR_FUNC = "car:%s";

    static String getCarFuncKey(String carId) {
        return String.format(CAR_FUNC, carId);
    }

    String MENU_PERMS = "menuPerms";

    String ROLE_MENU = "role:%s:%s";

    String FUNCTION_ALL_KEY = "saas_urls_function_all";
    String DEVICE_VERSION_KEY = "saas_versionId_deviceId_";
    String VERSION_FUNS_KEY = "saas_funcIds_versionId_";
    String DEPT_VERSION_KEY = "saas_versionIds_deptId_";
    String ENT_DEPTIDS_KEY="saas_deptIds_enterpriseId_";
    String DEPT_SUB_DEPT_KEY=" saas_subdeptIds_deptId_";
    String ROLE_MENUS_KEY = "saas_menuIds_roleId_";
    String MENU_ALL_KEY = "saas_menu_all";

    static String getRoleMenuKey(String roleId, Integer menuBusiness) {
        return String.format(ROLE_MENU, roleId, menuBusiness);
    }

}
