package com.swd.ljdw.general.feign.impl;

import com.swd.ljdw.api.feign.device.RemoteSpeedDetailsRecordService;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.convertor.SpeedDetailsRecordConvertor;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsExportDto;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsReqDto;
import com.swd.ljdw.general.feign.SpeedDetailsRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    @Override
    public List<SpeedingDetailsRecord> getExportTaskOverSpeedList(SpeedingDetailsExportDto speedingDetailsExportDto) {
        JsonResult<List<SpeedingDetailsRecord>> jsonResult = speedDetailsRecordService.getExportTaskOverSpeedList(SpeedDetailsRecordConvertor.INSTANCE.expDtoToRemoteResDto(speedingDetailsExportDto));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

}
