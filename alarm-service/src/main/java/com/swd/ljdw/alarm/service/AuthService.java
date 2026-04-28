package com.swd.ljdw.alarm.service;

import com.swd.ljdw.commons.pojo.TokenUser;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface AuthService {
    @Deprecated
    void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId);

    @Deprecated
    void authUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId, Long parentId);

    @Deprecated
    Boolean AuthUserOperaCar(Integer userType, Long userId, Integer targetUserType, Long targetUserId);

    void checkDeviceAuth(TokenUser user, Long carId);

    void checkEntAuth(TokenUser user, Long entId);
}
