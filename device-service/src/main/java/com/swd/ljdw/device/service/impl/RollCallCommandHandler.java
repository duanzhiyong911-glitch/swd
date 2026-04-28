package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.ControlTypeConstant;
import com.swd.ljdw.device.constant.RemoteControlConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.dto.RemoteControlResDto;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 点名指令处理器
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RollCallCommandHandler {

    private final CarService carService;

    private final RedisService redisService;

    private final RemoteControlService remoteControlService;

    private final MachineFunctionService machineFunctionService;

    private final OrderLogService orderLogService;

    private static final String HASH_FIELD_SER_NO_KEY = "serNo";
    private static final String HASH_FIELD_SEND_TIME_KEY = "sendTime";
    private static final String HASH_FIELD_POINT_NAME_FAILED_COUNT_KEY = "pointNameFailedCount";
    // 最大允许失败次数
    private static final Integer MAX_FAILED_COUNT = 3;
    // 点名功能ID
    private static final Integer POINT_NAME_FUNCTION_ID = 45;
    // 点名指令发送间隔时间阈值
    private static final Integer INTERVAL_TIME_THRESHOLD = 60;
    // 点名指令缓存过期时间
    private static final int COMMAND_CACHE_EXPIRE_MINUTES = 60;

    public void rollCallProcessing(CarDto car, TokenUser tokenUser, Boolean isFirstRequest) {
        String imei = car.getImei();
        try {
            Boolean isSupport = preCheck(car);
            if (!isSupport) {
                log.info("设备：{} 不支持点名功能", imei);
                return;
            }

            boolean isOnline = carService.getCarOnlineStatus(imei);
            if (!isOnline) {
                log.info("设备：{} 未在线，不发送点名指令", imei);
                return;
            }

            if (isFirstRequest) {
                RemoteControlResDto remoteControlResDto = sendPointNameInstruction(car, tokenUser);
                Date commandSendTime = DateTimeUtil.parseDate(remoteControlResDto.getSendTime(), "yyyy-MM-dd HH:mm:ss");
                setCommandCache(imei, remoteControlResDto.getSerNO(), String.valueOf(commandSendTime.getTime()), 0);
                log.info("设备：{} 发送点名指令成功", imei);
                return;
            }

            // 查询缓存中的发送时间
            Map<String, String> rollCallCommandCache = redisService.getAll(RedisUtil.getRollCallCommandHashId(imei));

            if (CollectionUtils.isEmpty(rollCallCommandCache)) {
                log.info("设备：{} 点名指令缓存为空，不发送点名指令", imei);
                return;
            }

            // 如果上一次指令执行成功，发送点名指令
            String lastSerNo = rollCallCommandCache.get(HASH_FIELD_SER_NO_KEY);
            String lastSendTimeStr = rollCallCommandCache.get(HASH_FIELD_SEND_TIME_KEY);
            String lastPointNameFailedCount = rollCallCommandCache.get(HASH_FIELD_POINT_NAME_FAILED_COUNT_KEY);

            if (Long.valueOf(lastPointNameFailedCount) >= MAX_FAILED_COUNT) {
                log.info("设备：{},失败指令总数已达3次，不发送点名指令", imei);
                return;
            }

            if (Objects.isNull(rollCallCommandCache) || rollCallCommandCache.size() < 3) {
                log.info("设备：{} 点名指令缓存为空，不发送点名指令", imei);
                return;
            }

            long lastSendTime = Long.parseLong(lastSendTimeStr);
            long currentTime = DateTimeUtil.getUTCNowTimeDate().getTime();
            if (TimeUnit.MILLISECONDS.toSeconds(currentTime - lastSendTime) < INTERVAL_TIME_THRESHOLD) {
                log.info("设备：{} 发送点名指令间隔小于60秒，不发送点名指令", imei);
                return;
            }

            boolean lastCommandIsSuccess = queryLastInstructionResult(lastSerNo);
            log.info("设备：{},上一条指令:{} 发送状态：{}", imei, lastSerNo, lastCommandIsSuccess);
            if (lastCommandIsSuccess) {
                RemoteControlResDto remoteControlResDto = sendPointNameInstruction(car, tokenUser);
                Date commandSendTime = DateTimeUtil.parseDate(remoteControlResDto.getSendTime(), "yyyy-MM-dd HH:mm:ss");
                setCommandCache(imei, remoteControlResDto.getSerNO(), String.valueOf(commandSendTime.getTime()), 0);
                log.info("设备：{},上一条指令发送【成功】，重置缓存，继续发送点名指令", imei, lastSerNo);
                return;
            }

            Long failedCount = redisService.hIncrBy(RedisUtil.getRollCallCommandHashId(imei), HASH_FIELD_POINT_NAME_FAILED_COUNT_KEY, 1);
            // 如果失败次数小于阈值，重发指令
            if (failedCount < MAX_FAILED_COUNT) {
                RemoteControlResDto remoteControlResDto = sendPointNameInstruction(car, tokenUser);
                Date commandSendTime = DateTimeUtil.parseDate(remoteControlResDto.getSendTime(), "yyyy-MM-dd HH:mm:ss");
                setCommandCache(imei, remoteControlResDto.getSerNO(), String.valueOf(commandSendTime.getTime()), null);
                log.info("设备：{},上一条指令发送【失败】，失败次数：{}，继续发送点名指令", imei, failedCount);
            } else {
                log.info("设备：{},失败指令已达3次，不发送点名指令", imei);
            }
        } catch (Exception e) {
            log.error("设备：{} 发送点名指令失败", car.getImei(), e);
        }
    }

    private Boolean preCheck(CarDto car) {
        Integer machineType = car.getMachineType();
        final List<Integer> allMachineTypeByFunctionId = machineFunctionService.getAllMachineTypeByFunctionId(POINT_NAME_FUNCTION_ID);
        // 判断是否支持点名功能
        return allMachineTypeByFunctionId.contains(machineType);
    }

    /**
     * 查询最后一次点名指令是否执行成功
     *
     * @param serNo
     * @return
     */
    private boolean queryLastInstructionResult(String serNo) {
        OrderLogDto orderLogDto = orderLogService.getBySerNO(serNo);
        if (Objects.isNull(orderLogDto)) {
            return false;
        }
        return orderLogDto.getState().equals(RemoteControlConstant.STATE_CONTROL_RESP_SUCC);
    }


    /**
     * 设置点名指令缓存
     *
     * @param imei
     * @param serNo
     * @param sendTime
     * @param pointNameFailedCount
     */
    private void setCommandCache(String imei, String serNo, String sendTime, Integer pointNameFailedCount) {
        Map<String, String> commandCacheMap = new HashMap<>();
        commandCacheMap.put(HASH_FIELD_SER_NO_KEY, serNo);
        commandCacheMap.put(HASH_FIELD_SEND_TIME_KEY, sendTime);
        if (pointNameFailedCount != null) {
            commandCacheMap.put(HASH_FIELD_POINT_NAME_FAILED_COUNT_KEY, String.valueOf(pointNameFailedCount));
        }
        redisService.setAll(RedisUtil.getRollCallCommandHashId(imei), commandCacheMap);
        redisService.expire(RedisUtil.getRollCallCommandHashId(imei), COMMAND_CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
    }


    /**
     * 发送点名指令
     *
     * @param car
     * @param tokenUser
     * @return
     */

    public RemoteControlResDto sendPointNameInstruction(CarDto car, TokenUser tokenUser) {
        String formatParamName = "Locating";
        //封装指令
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setCarId(car.getCarId());
        remoteControl.setControlType(ControlTypeConstant.CONTROL_TYPE_SET);
        remoteControl.setParamName(formatParamName);
        String serNO = StringUtil.getUUID();
        remoteControl.setSerNO(serNO);
        remoteControl.setReissueInstructions(true);
        // 设置发送指令用户信息
        remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        remoteControl.setFkId(tokenUser.getUserId());
        remoteControl.setLang(tokenUser.getLang());
        return remoteControlService.control(remoteControl);
    }

    public List<Integer> getAllSupportRollCallMachineType() {
        return machineFunctionService.getAllMachineTypeByFunctionId(POINT_NAME_FUNCTION_ID);
    }
}
