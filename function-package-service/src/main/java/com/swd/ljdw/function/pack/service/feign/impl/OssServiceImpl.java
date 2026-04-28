package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.general.RemoteOssService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.OssService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class OssServiceImpl implements OssService {

    @Autowired
    private RemoteOssService remoteOssService;

    @Override
    public List<String> listFileUrl(String path) {
        JsonResult<List<String>> jsonResult = remoteOssService.listFileUrl(path);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
