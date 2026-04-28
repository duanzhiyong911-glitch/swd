package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.service.AuthService;
import com.swd.ljdw.multimedia.service.feign.UserService;
import com.swd.ljdw.multimedia.service.tree.TreeRestructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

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
    public void checkDeviceAuth(TokenUser tokenUser, Long carId) {
        if (!userService.checkDeviceAuth(tokenUser, carId)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        
    }
    
    @Override
    public void checkDeviceAuth(TokenUser tokenUser, List<Long> carIds) {
        if (!userService.checkDeviceAuth(tokenUser, carIds)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        
    }
    
    @Override
    public List<Long> filterUserAuth(TokenUser user, List<Long> carIds) {
        return userService.filterUserAuth(user, carIds);
    }
}  
