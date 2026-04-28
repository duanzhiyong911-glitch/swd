package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.CarAlarmConvertor;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;
import com.swd.ljdw.user.entity.dto.mid.AlarmCountDto;
import com.swd.ljdw.user.service.CarAlarmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;


@Service("carAlarmService")
public class CarAlarmServiceImpl implements CarAlarmService {

    @Autowired
    private RemoteCarAlarmService remoteCarAlarmService;

    @Override
    public List<AlarmCountDto> staByAlarmType(Integer userType, Long userId) {
        CarAlarmStaByAlarmTypeDto dto = new CarAlarmStaByAlarmTypeDto();
        dto.setUserType(userType);
        dto.setUserId(userId);
        JsonResult<List<AlarmCountVo>> jsonResult = remoteCarAlarmService.staByAlarmTypeApi(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarAlarmConvertor.INSTANCE::remoteVoListToDtoList)
                .orElse(null);
    }

    @Override
    public Integer pageCount(Long userId, Integer fkIdType, Boolean isNew) {
        CarAlarmPageCountDto dto = new CarAlarmPageCountDto();
        dto.setUserId(userId);
        dto.setUserType(fkIdType);
        dto.setIsNew(isNew);
        JsonResult<Integer> jsonResult = remoteCarAlarmService.pageCount(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public Integer pageCountOne(Long userId, Integer fkIdType, Boolean isNew) {
        CarAlarmPageCountDto dto = new CarAlarmPageCountDto();
        dto.setUserId(userId);
        dto.setUserType(fkIdType);
        dto.setIsNew(isNew);
        JsonResult<Integer> jsonResult = remoteCarAlarmService.pageCountOne(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<ActivityUserMsgDigestDto> getUnReadAlarm(Long userId, Integer userType) {
        GetUnReadAlarmDto dto = new GetUnReadAlarmDto();
        dto.setUserId(userId);
        dto.setUserType(userType);
        JsonResult<List<ActivityUserMsgDigestVo>> jsonResult = remoteCarAlarmService.getUnReadAlarm(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarAlarmConvertor.INSTANCE::remoteDigestVoListToDigestDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType) {
        UpdateReadByIdsBatchDto dto = new UpdateReadByIdsBatchDto();
        dto.setIds(ids);
        dto.setUserId(userId);
        dto.setUserType(userType);
        remoteCarAlarmService.updateReadByIdsBatch(dto);
    }

    @Override
    public void updateAllReadByUser(Long userId, Integer userType, Integer alarmType) {
        UpdateAllReadByUserDto dto = new UpdateAllReadByUserDto();
        dto.setUserId(userId);
        dto.setUserType(userType);
        dto.setAlarmType(alarmType);
        remoteCarAlarmService.updateAllReadByUser(dto);
    }

    @Override
    public void deleteByIdsBatch(String ids, Long userId, Integer userType) {
        DeleteByIdsBatchDto dto = new DeleteByIdsBatchDto();
        List<String> list = new ArrayList<>();
        list.add(ids);
        dto.setKindAndIds(list);
        dto.setUserId(userId);
        dto.setUserType(userType);
        remoteCarAlarmService.deleteByIdsBatch(dto);
    }

    @Override
    public void deleteAllByUser(Long userId, Integer userType, Boolean readFlag, Integer alarmType) {
        DeleteAllByUserDto dto = new DeleteAllByUserDto();
        dto.setObjectId(userId);
        dto.setObjectType(userType);
        dto.setReadFlag(readFlag);
        dto.setAlarmType(alarmType);
        remoteCarAlarmService.deleteAllByUser(dto);
    }

}