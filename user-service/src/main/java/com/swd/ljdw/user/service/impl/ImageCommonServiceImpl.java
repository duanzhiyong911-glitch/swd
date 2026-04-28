package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.general.RemoteOssService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.service.ImageCommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ImageCommonServiceImpl implements ImageCommonService {

    @Autowired
    private RemoteOssService remoteOssService;

    @Override
    public String getUrl(String imagePath) {
        JsonResult<String> jsonResult = remoteOssService.getUrl(imagePath);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
