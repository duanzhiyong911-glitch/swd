package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteCustomizeUserCarBoundService;
import com.swd.ljdw.api.pojo.user.cocr.RemoteCustomizeUserCarBoundVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.feign.CustomizeUserCarBoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


/**
 * @author 20438
 */
@Service
public class CustomizeUserCarBoundServiceImpl implements CustomizeUserCarBoundService {

    @Autowired
    private RemoteCustomizeUserCarBoundService remoteCustomizeUserCarBoundService;

    @Override
    public List<RemoteCustomizeUserCarBoundVo> selectListByUserId(Long userId) {
        JsonResult<List<RemoteCustomizeUserCarBoundVo>> jsonResult = remoteCustomizeUserCarBoundService.selectListByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }
}
