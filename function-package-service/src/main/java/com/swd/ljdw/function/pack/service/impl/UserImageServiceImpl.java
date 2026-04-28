package com.swd.ljdw.function.pack.service.impl;

import com.swd.ljdw.api.feign.user.RemoteUserImageService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.UserImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class UserImageServiceImpl implements UserImageService {

    @Autowired
    private RemoteUserImageService remoteUserImageService;

    @Override
    public List<String> getUserImageIdRandom(Integer limitSize) {
        JsonResult<List<String>> jsonResult = remoteUserImageService.getUserImageIdRandom(limitSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }


}
