package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteUserImageService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.feign.UserImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class UserImageServiceImpl implements UserImageService {

    @Autowired
    private RemoteUserImageService remoteUserImageService;

    @Override
    public String getUserImageId(Integer userType, Long userId) {
        JsonResult<String> jsonResult = remoteUserImageService.getUserImageId(userType, userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
