package com.swd.ljdw.base.core.util;

import com.swd.ljdw.commons.constant.EnterpriseEnum;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.Objects;

@Slf4j
public class RoleUtils {

    private static final String APP_BASIC_NAME = "基础版";
    private static final String APP_TEAM_NAME = "车队版";

    /**
     * 是否是超管，不包含普管
     * @param roleId
     * @return
     */
    public static boolean isSuperAdmin(Long roleId){
        return RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId);
    }


    /**
     * 是否是管理，包含普管
     * @param roleId
     * @return
     */
    public static boolean isAdmin(Long roleId){
        return RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId)
                || RoleConstant.ROLE_TYPE_ADMIN.contains(roleId);
    }

    public static boolean isSwdSuperAdmin(Long roleId){
        return RoleConstant.ADMIN_ROLE_ID.equals(roleId);
    }

    public static String getAppNameByEntType(Integer entType){
        return EnterpriseEnum.GOVERNMENT_OR_ENTERPRISE.getEntType().equals(entType)?APP_TEAM_NAME:APP_BASIC_NAME;
    }

    public static List<String> getRolePerms(TokenUser tokenUser){
        // SWD超管、经销商和政企固定返回监管员角色
        List<String> rolePerms = Lists.newArrayList();
        if (Objects.nonNull(tokenUser.getEntId()) && tokenUser.getEntId().equals(1L)){
            rolePerms.add("tob_swd_super_admin");
            rolePerms.add("tob_supervisor");
        }
        if (EnterpriseEnum.DISTRIBUTOR.getEntType().equals(tokenUser.getEntType())){
            rolePerms.add("tob_agent_super_admin");
            rolePerms.add("tob_supervisor");
        }
        if (EnterpriseEnum.GOVERNMENT_OR_ENTERPRISE.getEntType().equals(tokenUser.getEntType())){
            rolePerms.add("tob_govt_super_admin");
            rolePerms.add("tob_supervisor");
        }
        if (EnterpriseEnum.COMMON_USER.getEntType().equals(tokenUser.getEntType())){
            rolePerms.add("tob_common_user_super_admin");
        }
        if (Objects.nonNull(tokenUser.getRoleId()) && tokenUser.getRoleId().equals(5L)){
            rolePerms.add("tob_experience_account");
        }
        if (UserUtils.singleDevice(tokenUser)){
            rolePerms.add("toB_single_device_login_users");
        }
        return rolePerms;
    }

}
