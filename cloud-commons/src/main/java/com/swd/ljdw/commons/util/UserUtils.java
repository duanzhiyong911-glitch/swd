package com.swd.ljdw.commons.util;

import com.swd.ljdw.commons.constant.EnterpriseEnum;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.Objects;

/**
 * @author Jaffer
 */
public class UserUtils {

    /**
     * 根据当前登录用户的组织类型，返回对应的对象
     * 规则：
     * 1.属于经销商/服务商 返回组织
     * 2.属于政企 返回部门
     * 3.其他 返回用户id
     * @param tokenUser token
     * @return ObjectDto
     */
    public static ObjectDto getObjectDto(TokenUser tokenUser){
        ObjectDto objectDto = new ObjectDto();
        // 20241129 取消设备与部门的关联
        if (EnterpriseEnum.getEntTypeList().contains(tokenUser.getEntType())) {
            objectDto.setObjectId(tokenUser.getEntId());
            objectDto.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
        } else{
            objectDto.setObjectId(tokenUser.getUserId());
            objectDto.setObjectType(ObjectTypeEnum.PERSONAL.getType());
        }
        return objectDto;
    }

    /**
     * 是否是单设备用户
     * @param tokenUser
     * @return
     */
    public static boolean singleDevice(TokenUser tokenUser){
        return Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_CAR);
    }
    
    public static boolean isOrganization(TokenUser tokenUser) {
        return isOrganization(tokenUser.getEntType());
    }
    
    public static boolean isOrganization(Integer entType) {
        return EnterpriseEnum.getEntTypeList().contains(entType);
    }

    /**
     * 是否是体验账号
     */
    public static boolean isExperienceAccount(Long roleId) {
        return Objects.equals(RoleConstant.Role.TOB_EXPERIENCE_ACCOUNT.getRoleId(), roleId);
    }

    /**
     * 是否是SWD企业
     */
    public static boolean isSwdEnterprise(Long entId) {
        return Objects.equals(1L, entId);
    }

}
