package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.TreeService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private TreeService treeService;
    @Autowired
    private UserService userService;

    @Override
    public void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId){
        if (userId.equals(targetUserId)) {
            return;
        }
        if(Objects.equals(userType, UserConstant.ACCOUNT_CAR)){
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }else{
            if(Objects.equals(targetUserType, UserConstant.ACCOUNT_CAR)){
                treeService.nodeAuthCheck(userId, targetUserId);
            }else{
                treeService.groupAuthCheck(userId, targetUserId);
            }
        }
    }

    @Override
    public void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId) {
        if (UserConstant.ADMIN_PARENT_ID.equals(parentId)) {
            return;
        }

        if(UserConstant.ACCOUNT_CAR.equals(userType)){
            if(!userId.equals(targetUserId)){
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
            return;
        }
        //校验对车辆的权限
        if(UserConstant.ACCOUNT_CAR.equals(targetUserType)){
            treeService.nodeAuthCheck(userId, targetUserId);
            return;
        }
        //校验对用户的权限
        if(!userId.equals(targetUserId)) {
            treeService.groupAuthCheck(userId, targetUserId);
        }
    }

    @Override
    public Boolean AuthUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId) {
        if (userId.equals(targetUserId)) {
            return Boolean.TRUE;
        }
        if(userType==UserConstant.ACCOUNT_CAR){
            if(!userId.equals(targetUserId)){
                return Boolean.FALSE;
            }
        }else{
            if(targetUserType==UserConstant.ACCOUNT_CAR){
                return treeService.NodeAuthCheck(userId, targetUserId);
            }else{
                return treeService.GroupAuthCheck(userId, targetUserId);
            }
        }
        return Boolean.FALSE;
    }

    @Override
    public void checkDeviceAuth(TokenUser tokenUser, Long carId) {
        if (!userService.checkDeviceAuth(tokenUser, carId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
    }

    @Override
    public void checkEntAuth(TokenUser user, Long entId) {
        if (!userService.checkEntAuth(user, entId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
    }
}
