package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.device.RemoteSpeedDetailsRecordService;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.SpeedDetailsRecordConvertor;
import com.swd.ljdw.location.entity.dto.business.SpeedingDetailsReqDto;
import com.swd.ljdw.location.feign.service.SpeedDetailsRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author 20438
 */
@Service
public class SpeedDetailsRecordServiceImpl implements SpeedDetailsRecordService {

    @Autowired
    private RemoteSpeedDetailsRecordService speedDetailsRecordService;

    @Override
    public List<SpeedingDetailsRecord> getOverSpeed(SpeedingDetailsReqDto speedingDetailsReqDto) {
        JsonResult<List<SpeedingDetailsRecord>> jsonResult = speedDetailsRecordService.getOverSpeed(SpeedDetailsRecordConvertor.INSTANCE.dtoToRemoteResDto(speedingDetailsReqDto));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public Integer getOverSpeedCount(SpeedingDetailsReqDto speedingDetailsReqDto) {
        JsonResult<Integer> jsonResult = speedDetailsRecordService.getOverSpeedCount(SpeedDetailsRecordConvertor.INSTANCE.dtoToRemoteResDto(speedingDetailsReqDto));

        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

}
