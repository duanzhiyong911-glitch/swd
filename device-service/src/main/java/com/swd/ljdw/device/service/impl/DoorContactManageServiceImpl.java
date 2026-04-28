package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.BluetoothStatusType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.dto.req.DoorContactConfigReq;
import com.swd.ljdw.device.entity.dto.res.DoorContactConfigRes;
import com.swd.ljdw.device.feign.CarAlarmSwitchService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.DoorContactManageService;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.RedisService;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 门磁管理
 *
 * @author lrk
 * @date 2025/11/26
 */
@Service
public class DoorContactManageServiceImpl implements DoorContactManageService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private CarBluetoothService carBluetoothService;
    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;

    @Override
    public DoorContactConfigRes getDoorContactConfig(DoorContactConfigReq doorContactConfigReq) {
        List<CarBluetooth> carBluetooths = carBluetoothService.listBluetoothByCarId(doorContactConfigReq.getCarId());
        List<DoorContactConfigRes.DoorContactInfo> doorContactInfos = buildDoorContactInfoList(carBluetooths);
        List<CarAlarmSwitchDto> carAlarmSwitchDtos = carAlarmSwitchService.getByCarIdV2(doorContactConfigReq.getCarId());
        return buildDoorContactConfigRes(doorContactInfos, carAlarmSwitchDtos);
    }

    private DoorContactConfigRes buildDoorContactConfigRes(List<DoorContactConfigRes.DoorContactInfo> doorContactInfos, List<CarAlarmSwitchDto> carAlarmSwitchDtos) {
        DoorContactConfigRes doorContactConfigRes = new DoorContactConfigRes();
        doorContactConfigRes.setDoorContactInfoList(doorContactInfos);
        carAlarmSwitchDtos.forEach(v -> {
            if (Objects.equals(AlarmTypeConstant.DOOR_OPEN_TIMEOUT_ALARM, v.getType())) {
                doorContactConfigRes.setEnableDoorOpenTimeoutAlarm(v.getIsOpen());
                if (StringUtils.isNotBlank(v.getValue())) {
                    doorContactConfigRes.setOpenTimeoutThreshold(Integer.valueOf(v.getValue()));
                }
            }
            if (Objects.equals(AlarmTypeConstant.ILLEGAL_DOOR_OPEN_ALARM, v.getType())) {
                doorContactConfigRes.setEnableIllegalDoorOpenAlarm(v.getIsOpen());
                doorContactConfigRes.setIllegalDoorOpenTimePeriod(v.getValue());
            }
        });
        return doorContactConfigRes;
    }

    private List<DoorContactConfigRes.DoorContactInfo> buildDoorContactInfoList(List<CarBluetooth> carBluetooths) {
        return carBluetooths.stream()
                .filter(v -> BluetoothBizType.DOOR_CONTACT_1.getType().equals(v.getBizType())
                        || BluetoothBizType.DOOR_CONTACT_2.getType().equals(v.getBizType()))
                .map(v -> {
                    DoorContactConfigRes.DoorContactInfo doorContactInfo = new DoorContactConfigRes.DoorContactInfo();
                    doorContactInfo.setMac(v.getMac());
                    doorContactInfo.setDoorName(v.getName());
                    doorContactInfo.setDoorContactNumber(BluetoothBizType.DOOR_CONTACT_1.getType().equals(v.getBizType()) ? 1 : 2);
                    // 启用时
                    if (BooleanUtils.isTrue(v.getEnable())) {
                        OrderLogDto orderLogDto = orderLogService.getBySerNO(v.getPairSerNO());
                        if (Objects.nonNull(orderLogDto)) {
                            doorContactInfo.setRemoteControlState(orderLogDto.getState());
                        }
                        String lastPos = redisService.get(RedisConstant.getBluetoothTerKey(v.getImei()),
                                RedisConstant.getRedisTerBluetoothLastPos(v.getMac(), v.getBizType().toString()));
                        if (StringUtils.isNotBlank(lastPos)) {
                            PositionDto position = JSONObject.parseObject(lastPos, PositionDto.class);
                            if (position.getExDataMap().containsKey("v")) {
                                Date dbTime = Objects.nonNull(v.getUpdateTime()) ? v.getUpdateTime() : v.getCreateTime();
                                String dbTimeStr = DateTimeUtil.dateTimeToString(dbTime);
                                String pointTime = DateTimeUtil.convertTimeStampToString(Long.parseLong(position.getPointDt()));
                                if (DateTimeUtil.compare_date( dbTimeStr, pointTime)) {
                                    doorContactInfo.setPower(Integer.valueOf(position.getExDataMap().get("v")));
                                }
                            }
                        }
                    }
                    return doorContactInfo;
                }).collect(Collectors.toList());
    }
}
