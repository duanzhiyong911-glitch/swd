package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteAccHistoryService;
import com.swd.ljdw.api.pojo.device.RemoteAccHistoryDto;
import com.swd.ljdw.api.pojo.device.RemoteAccHistoryVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.AccHistory;
import com.swd.ljdw.general.feign.AccHistoryService;
import com.swd.ljdw.general.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class AccHistoryServiceImpl implements AccHistoryService {

    @Autowired
    private RemoteAccHistoryService remoteAccHistoryService;

    @Override
    public List<AccHistory> query(Long carId, Integer accState, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        RemoteAccHistoryDto dto = new RemoteAccHistoryDto();
        dto.setCarId(carId);
        dto.setAccState(accState);
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        dto.setRowCount(rowCount);
        dto.setPageNO(pageNO);
        JsonResult<List<RemoteAccHistoryVo>> jsonResult = remoteAccHistoryService.query(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(val -> BeanUtil.copyToList(val, AccHistory.class))
                .orElse(null);
    }

    @Override
    public Integer queryCount(Long carId, Integer accState, String startTime, String endTime) {
        RemoteAccHistoryDto dto = new RemoteAccHistoryDto();
        dto.setCarId(carId);
        dto.setAccState(accState);
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        JsonResult<Integer> jsonResult = remoteAccHistoryService.queryCount(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
