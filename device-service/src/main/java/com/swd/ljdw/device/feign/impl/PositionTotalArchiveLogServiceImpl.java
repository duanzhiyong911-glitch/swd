package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.location.RemotePositionTotalArchiveLogService;
import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveLogDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.PositionTotalArchiveLogConvertor;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchiveLog;
import com.swd.ljdw.device.feign.PositionTotalArchiveLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @Description 总里程修改日志
 * @Author ZCone
 * @Since 2022/10/22 14:52
 */
@Service
public class PositionTotalArchiveLogServiceImpl implements PositionTotalArchiveLogService {

    @Autowired
    private RemotePositionTotalArchiveLogService remotePositionTotalArchiveLogService;

    @Override
    public void insert(PositionTotalArchiveLog positionTotalArchiveLog) {
        remotePositionTotalArchiveLogService.insert(PositionTotalArchiveLogConvertor.INSTANCE.dtoToRemoteDto(positionTotalArchiveLog));
    }

    @Override
    public Integer getCount(String imei) {
        JsonResult<Integer> jsonResult = remotePositionTotalArchiveLogService.getCount(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<PositionTotalArchiveLog> getList(String imei, Integer pageIndex, Integer pageSize) {
        JsonResult<List<PositionTotalArchiveLogDto>> jsonResult = remotePositionTotalArchiveLogService.getList(imei, pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(PositionTotalArchiveLogConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

}
