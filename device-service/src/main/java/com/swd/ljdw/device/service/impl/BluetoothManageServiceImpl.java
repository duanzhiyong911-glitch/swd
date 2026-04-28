package com.swd.ljdw.device.service.impl;

import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.BluetoothType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.constant.ControlTypeConstant;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.entity.dto.MacInfoConvertDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.dto.RemoteControlResDto;
import com.swd.ljdw.device.entity.dto.req.BluetoothPairReq;
import com.swd.ljdw.device.entity.dto.res.BluetoothPairRes;
import com.swd.ljdw.device.service.BluetoothManageService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RemoteControlService;
import com.swd.ljdw.device.service.mq.MQProducer;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lrk
 * @date 2025/11/20
 */
@Service
public class BluetoothManageServiceImpl implements BluetoothManageService {

    /**
     * 绑定指令
     */
    private static final String PAIR_CMD = "BTADDMAC,{0},{1},{2}#";

    /**
     * 解绑指令
     */
    private static final String UNPAIR_CMD = "BTDELMAC,{0},{1},{2}#";

    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private CarService carService;
    @Autowired
    private CarBluetoothService carBluetoothService;
    @Autowired
    private RemoteControlService remoteControlService;

    @Override
    public BluetoothPairRes pairBluetooth(BluetoothPairReq bluetoothPairReq, TokenUser tokenUser) {
        validatePair(bluetoothPairReq);

        List<MacInfoConvertDto> filterMacInfos = filterMacInfo(bluetoothPairReq);
        if (CollectionUtils.isEmpty(filterMacInfos)) {
            return new BluetoothPairRes();
        }

        String paramName = buildCmd(PAIR_CMD, bluetoothPairReq.getBluetoothType(), filterMacInfos);
        RemoteControlResDto controlResDto = control(paramName, bluetoothPairReq, tokenUser);

        // 更新配置
        String imei = carService.getImei(bluetoothPairReq.getCarId());
        filterMacInfos.forEach(v -> {
                    if (BooleanUtils.isTrue(v.getNeedUpdate())) {
                        carBluetoothService.enableByCarAndBizTypeAndMac(bluetoothPairReq.getCarId(), imei,
                                v.getBluetoothBizType(), v.getMac(), controlResDto.getSerNO(), v.getDoorName());
                    }
                }
        );

        // MQ通知其他服务更新
        filterMacInfos.forEach(v -> {
            BluetoothEnableStatusDto bluetoothEnableStatusDto = new BluetoothEnableStatusDto(true, imei, v.getBluetoothBizType());
            mqProducer.sendUpdateBluetoothEnableStatusMsg(bluetoothEnableStatusDto);
        });

        return new BluetoothPairRes(controlResDto.getOnline());
    }

    @Override
    public BluetoothPairRes unpairBluetooth(BluetoothPairReq bluetoothPairReq, TokenUser tokenUser) {
        validateUnpair(bluetoothPairReq);

        List<MacInfoConvertDto> macInfoConvertDtos = getMacInfoConvertDtos(bluetoothPairReq);
        if (CollectionUtils.isEmpty(macInfoConvertDtos)) {
            return new BluetoothPairRes();
        }

        String paramName = buildCmd(UNPAIR_CMD, bluetoothPairReq.getBluetoothType(), macInfoConvertDtos);
        RemoteControlResDto controlResDto = control(paramName, bluetoothPairReq, tokenUser);

        // 解除配对保留名称等信息，去除mac、去除启用状态
        String imei = carService.getImei(bluetoothPairReq.getCarId());
        macInfoConvertDtos.forEach(v -> carBluetoothService.disableByCarAndBizType(bluetoothPairReq.getCarId(),
                imei, v.getBluetoothBizType(), v.getMac()));

        // MQ通知其他服务更新
        macInfoConvertDtos.forEach(v -> {
            BluetoothEnableStatusDto bluetoothEnableStatusDto = new BluetoothEnableStatusDto(false, imei, v.getBluetoothBizType());
            mqProducer.sendUpdateBluetoothEnableStatusMsg(bluetoothEnableStatusDto);
        });

        return new BluetoothPairRes(controlResDto.getOnline());
    }

    private List<MacInfoConvertDto> getMacInfoConvertDtos(BluetoothPairReq bluetoothPairReq) {
        // 校验carId、mac，并填充需要的参数
        List<CarBluetooth> enableBluetoothList = carBluetoothService.getEnableBluetoothListByCarId(bluetoothPairReq.getCarId());
        if (CollectionUtils.isEmpty(enableBluetoothList)) {
            return Collections.emptyList();
        }
        Map<String, Integer> mac2BizType = enableBluetoothList.stream().collect(Collectors.toMap(CarBluetooth::getMac, CarBluetooth::getBizType));
        return bluetoothPairReq.getMacInfoList().stream()
                .map(v -> MacInfoConvertDto.builder()
                        .mac(v.getMac())
                        .bluetoothBizType((mac2BizType.get(v.getMac())))
                        .build())
                .filter(v -> Objects.nonNull(v.getBluetoothBizType()))
                .collect(Collectors.toList());
    }

    /**
     * 参数校验
     */
    private void validateUnpair(BluetoothPairReq bluetoothPairReq) {
        if (!BluetoothType.isSupport(bluetoothPairReq.getBluetoothType())) {
            throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
        }
        if (bluetoothPairReq.getMacInfoList().stream()
                .anyMatch(v -> StringUtils.isBlank(v.getMac()))) {
            throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
        }
    }

    private RemoteControlResDto control(String paramName, BluetoothPairReq bluetoothPairReq, TokenUser tokenUser) {
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setCarId(bluetoothPairReq.getCarId());
        remoteControl.setControlType(ControlTypeConstant.CONTROL_TYPE_SET);
        remoteControl.setParamName(paramName);
        remoteControl.setFkId(tokenUser.getUserId());
        remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        return remoteControlService.control(remoteControl);
    }

    private String buildCmd(String cmdTemplate, Integer bluetoothType, List<MacInfoConvertDto> filterMacInfos) {
        String macJoin = filterMacInfos.stream().map(MacInfoConvertDto::getMac).collect(Collectors.joining(","));
        return MessageFormat.format(cmdTemplate, bluetoothType, filterMacInfos.size(), macJoin);
    }

    /**
     * 筛选出需要重新下发指令的蓝牙设备（绑定指令会覆盖，因此同类型的设备需要一起再次下发指令）
     */
    private List<MacInfoConvertDto> filterMacInfo(BluetoothPairReq bluetoothPairReq) {
        if (Objects.equals(bluetoothPairReq.getBluetoothType(), BluetoothType.DOOR_CONTACT.getType())) {
            return filterDoorContactMacInfo(bluetoothPairReq);
        }
        return Collections.emptyList();
    }

    private List<MacInfoConvertDto> filterDoorContactMacInfo(BluetoothPairReq bluetoothPairReq) {
        Map<Integer, CarBluetooth> bizType2CarBluetooth = carBluetoothService.listEnableBluetooth(bluetoothPairReq.getCarId()).stream()
                .collect(Collectors.toMap(CarBluetooth::getBizType, Function.identity()));
        return bluetoothPairReq.getMacInfoList().stream()
                .flatMap(v -> {
                    if (Objects.equals(1, v.getDoorContactNumber())) {
                        return innerFilterDoorContactMacInfo(v, BluetoothBizType.DOOR_CONTACT_1, bizType2CarBluetooth.get(BluetoothBizType.DOOR_CONTACT_2.getType())).stream();
                    }
                    if (Objects.equals(2, v.getDoorContactNumber())) {
                        return innerFilterDoorContactMacInfo(v, BluetoothBizType.DOOR_CONTACT_2, bizType2CarBluetooth.get(BluetoothBizType.DOOR_CONTACT_1.getType())).stream();
                    }
                    return Stream.empty();
                })
                .collect(Collectors.toList())
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<MacInfoConvertDto> innerFilterDoorContactMacInfo(BluetoothPairReq.MacInfo macInfo, BluetoothBizType bluetoothType, CarBluetooth dbCarBluetooth) {
        // 此次请求更新的mac
        MacInfoConvertDto reqMacInfo = MacInfoConvertDto.builder()
                .bluetoothBizType(bluetoothType.getType())
                .doorName(macInfo.getDoorName())
                .mac(macInfo.getMac())
                .doorContactNumber(macInfo.getDoorContactNumber())
                .needUpdate(true)
                .build();
        // 数据库里有的
        MacInfoConvertDto dbMacInfo = null;
        if (Objects.nonNull(dbCarBluetooth)) {
            dbMacInfo = MacInfoConvertDto.builder()
                    .bluetoothBizType(dbCarBluetooth.getBizType())
                    .mac(dbCarBluetooth.getMac())
                    .needUpdate(false)
                    .build();
        }
        return Lists.newArrayList(reqMacInfo, dbMacInfo);
    }

    /**
     * 参数校验、唯一性校验
     */
    private void validatePair(BluetoothPairReq bluetoothPairReq) {
        if (!BluetoothType.isSupport(bluetoothPairReq.getBluetoothType())) {
            throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
        }
        if (bluetoothPairReq.getMacInfoList().stream()
                .anyMatch(v -> StringUtils.isBlank(v.getMac()))) {
            throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
        }

        if (Objects.equals(BluetoothType.DOOR_CONTACT.getType(), bluetoothPairReq.getBluetoothType())) {
            for (BluetoothPairReq.MacInfo macInfo : bluetoothPairReq.getMacInfoList()) {
                if (Objects.isNull(macInfo.getDoorContactNumber()) || StringUtils.isBlank(macInfo.getDoorName())) {
                    throw new BaseException(ErrorTranslateCode.PARAMETER_ERROR);
                }
                if (Objects.equals(1, macInfo.getDoorContactNumber())) {
                    carBluetoothService.checkIfExist(macInfo.getMac(), BluetoothBizType.DOOR_CONTACT_1, bluetoothPairReq.getCarId());
                }
                if (Objects.equals(2, macInfo.getDoorContactNumber())) {
                    carBluetoothService.checkIfExist(macInfo.getMac(), BluetoothBizType.DOOR_CONTACT_2, bluetoothPairReq.getCarId());
                }
            }
        }
    }
}
