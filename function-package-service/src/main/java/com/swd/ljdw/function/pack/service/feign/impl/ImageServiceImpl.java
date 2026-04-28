package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.general.RemoteImageService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ImageServiceImpl implements ImageService {

    @Autowired
    private RemoteImageService remoteImageService;

    @Override
    public List<String> selectUnionUserImageLatest(List<String> imageIds) {
        JsonResult<List<String>> jsonResult = remoteImageService.selectUnionUserImageLatest(imageIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
