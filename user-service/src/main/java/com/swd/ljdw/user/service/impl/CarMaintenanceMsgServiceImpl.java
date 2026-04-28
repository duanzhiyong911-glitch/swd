package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarMaintenanceMsgService;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceMsgResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceRemoveReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceUpdateReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.service.CarMaintenanceMsgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


/**
 * 里程保养消息
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
@Service("carMaintenanceMsgService")
public class CarMaintenanceMsgServiceImpl implements CarMaintenanceMsgService {

    @Autowired
    private RemoteCarMaintenanceMsgService remoteCarMaintenanceMsgService;

    @Override
    public Integer getListCount(Long userId, Integer userType, Boolean readFlag) {
        RemoteCarMaintenanceMsgReqDto dto = new RemoteCarMaintenanceMsgReqDto();
        dto.setUserId(userId);
        dto.setUserType(userType);
        dto.setReadFlag(readFlag);
        JsonResult<RemoteCarMaintenanceMsgResDto> jsonResult = remoteCarMaintenanceMsgService.getListCount(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteCarMaintenanceMsgResDto::getCarMaintenanceMsgCount)
                .orElse(0);
    }

    @Override
    public void removeByIds(List<String> maintainMsgIds, Long userId, Integer userType) {
        RemoteCarMaintenanceRemoveReqDto reqDto = new RemoteCarMaintenanceRemoveReqDto();
        reqDto.setMaintainMsgIds(maintainMsgIds);
        reqDto.setUserId(userId);
        reqDto.setUserType(userType);
        remoteCarMaintenanceMsgService.removeByIds(reqDto);
    }

    @Override
    public void deleteAll(Long userId, Integer userType, Boolean readFlag) {
        RemoteCarMaintenanceMsgReqDto dto = new RemoteCarMaintenanceMsgReqDto();
        dto.setUserId(userId);
        dto.setUserType(userType);
        dto.setReadFlag(readFlag);
        remoteCarMaintenanceMsgService.deleteAll(dto);
    }

    @Override
    public void updateAllReadByUser(Long userId, Integer userType) {
        remoteCarMaintenanceMsgService.updateAllReadByUser(userId, userType);
    }

    @Override
    public void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType) {
        RemoteCarMaintenanceUpdateReqDto dto = new RemoteCarMaintenanceUpdateReqDto();
        dto.setIds(ids);
        dto.setUserId(userId);
        dto.setUserType(userType);
        remoteCarMaintenanceMsgService.updateReadByIdsBatch(dto);
    }

}