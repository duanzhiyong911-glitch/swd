package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarDao;
import com.swd.ljdw.device.mapper.core.ToClientUserCarBoundDao;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("authService")
public class AuthServiceImpl implements AuthService {
    @Autowired
    private TreeRestructionService treeService;
    @Autowired
    private UserService userService;

    @Override
    public void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            return;
        }
        if (userType.equals(UserConstant.ACCOUNT_CAR)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        } else {
            if (targetUserType.equals(UserConstant.ACCOUNT_CAR)) {
                treeService.nodeAuthCheck(userId, targetUserId);
            } else {
                treeService.groupAuthCheck(userId, targetUserId);
            }
        }
    }

    @Override
    public Boolean AuthUserOperaCar(Integer userType,Long userId,Integer targetUserType,Long targetUserId) {
        if (userId.equals(targetUserId)) {
            return Boolean.TRUE;
        }
        if(userType.equals(UserConstant.ACCOUNT_CAR)){
            if(!userId.equals(targetUserId)){
                return Boolean.FALSE;
            }
        }else{
            if(targetUserType.equals(UserConstant.ACCOUNT_CAR)){
                return treeService.NodeAuthCheck(userId, targetUserId);
            }else{
                return treeService.GroupAuthCheck(userId, targetUserId);
            }
        }
        return Boolean.FALSE;
    }

    @Override
    public void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId) {
        if (UserConstant.ADMIN_PARENT_ID.equals(parentId)) {
            return;
        }

        if (UserConstant.ACCOUNT_CAR.equals(userType)) {
            if (!userId.equals(targetUserId)) {
                throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
            }
            return;
        }
        //校验对车辆的权限
        if (UserConstant.ACCOUNT_CAR.equals(targetUserType)) {
            treeService.nodeAuthCheck(userId, targetUserId);
            return;
        }
        //校验对用户的权限
        if (!userId.equals(targetUserId)) {
            treeService.groupAuthCheck(userId, targetUserId);
        }
    }

    @Override
    public void checkDeviceAuth(TokenUser tokenUser, Long carId) {
        if (!userService.checkDeviceAuth(tokenUser, carId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
    }

    @Override
    public Boolean checkDeviceAuth(Long entId, Long carId) {
        return userService.checkDeviceAuth(entId, carId);
    }

    @Override
    public void checkEntAuth(TokenUser tokenUser, Long entId) {
        if (!userService.checkEntAuth(tokenUser, entId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
    }

    @Override
    public Boolean checkEntAuth(Long entId, Long targetEntId) {
        return userService.checkEntAuth(entId, targetEntId);
    }
}
