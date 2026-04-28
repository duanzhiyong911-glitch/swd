package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.api.helper.MsgPushHelper;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import com.swd.ljdw.device.constant.MaintainConstant;
import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarMaintenanceMsgDto;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import com.swd.ljdw.device.entity.pojo.CarMaintenanceMsg;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarMaintenanceMsgService;
import com.swd.ljdw.device.service.CarMaintenanceService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.MachineTypeService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.ListUtils;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @Description 生成车辆保养提醒消息并发送MQ
 * @Author ZCone
 * @Since 2023/8/7 20:09
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 4 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class GenerateCarMaintenanceMsgJob extends BaseSimpleJob {

    @Autowired
    private RedisService redisService;
    @Autowired
    private CarMaintenanceService carMaintenanceService;
    @Autowired
    private CarMaintenanceMsgService carMaintenanceMsgService;
    @Autowired
    private UserMsgDigestService userMsgDigestService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarService carService;
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired(required = false)
    private MsgPushHelper msgPushHelper;

    /**100km*/
    private static final int REMIND_PRE_MILEAGE = 100;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        generateCarMaintenanceMsg();
        long end = System.currentTimeMillis();
        log.info("生成车辆保养提醒消息并发送MQ！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 里程保养提醒
     * @author saiuna
     * @Date: 2021/4/20  17:34
     */
    public void generateCarMaintenanceMsg () {
        //提醒机制：里程达到设置值前100KM/保养日期前3天，进行提醒通知
        TimeRangePageDto pageDto = new TimeRangePageDto(500, 1);
        int pageIndex = 1;
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CAR_MAINTAIN_STATE, "running," + startTime);
        int count = 0;
        log.info("里程保养开始检测");
        while (true) {
            pageDto.setPageIndex(pageIndex++);
            List<CarMaintenance> carMaintenances = carMaintenanceService.getEffectiveMiantenanc(pageDto);
            if (CollectionUtils.isEmpty(carMaintenances)) {
                break;
            }
            count += carMaintenances.size();
            handleCarMaintenanceMsg(carMaintenances);
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException e) {
                log.error("里程保养检测异常", e);
            }
        }
        log.info("里程保养检测完成，检测数量为 {}， 日期： {}", count, DateTimeUtil.getNowTime());
        redisService.add(RedisConstant.CAR_MAINTAIN_STATE, CharSequenceUtil.format("success", count, startTime, DateTimeUtil.getNowTime()));
    }

    private void handleCarMaintenanceMsg(List<CarMaintenance> maintenances) {
        if (CollectionUtils.isEmpty(maintenances)) {
            return;
        }

        List<CarMaintenance> notifyList = new ArrayList<>();
        for (CarMaintenance maintenance : maintenances) {
            Set<Integer> stateSet = new HashSet<>();
            String maintenanceState = maintenance.getState();
            if (StringUtil.isNotBlank(maintenanceState)) {
                List<Integer> stateList = StringUtil.getIntegerList(maintenanceState.trim());
                stateSet.addAll(stateList);
            }else {
                maintenanceState = "";
            }

            Boolean isOverMileage = Boolean.FALSE;
            Boolean isOverIime = Boolean.FALSE;

            if (Boolean.TRUE.equals(maintenance.getDisable()) && Boolean.FALSE.equals(maintenance.getNotice())){
                continue;
            }

            int isUpdateCount = 0;
            int inVaildCount = 0;
            if (Objects.nonNull(maintenance.getNextMileage()) && Objects.nonNull(maintenance.getMileages())) {
                BigDecimal nextMileage = maintenance.getNextMileage();
                long diffMileage = nextMileage.longValue()/1000 - (maintenance.getMileages().longValue()/1000);
                //前 100km 且未通知
                if (diffMileage > 0 && diffMileage <= REMIND_PRE_MILEAGE && !stateSet.contains(MaintainConstant.MileageMaintenanceEnum.PRE_100_KM.getCode())) {
                    //进行通知
                    maintenanceState += "," + MaintainConstant.MileageMaintenanceEnum.PRE_100_KM.getCode();
                    isUpdateCount++;

                    //加入通知列
                    CarMaintenance notify = new CarMaintenance();
                    BeanUtils.copyProperties(maintenance, notify);
                    notify.setRemindKind(MaintainConstant.MileageMaintenanceEnum.PRE_100_KM.getCode());
                    notify.setState(String.valueOf(MaintainConstant.MileageMaintenanceEnum.PRE_100_KM.getCode()));
                    notifyList.add(notify);
                }
                //超过指定里程 且 未通知
                if (diffMileage <= 0 && !stateSet.contains(MaintainConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode())) {
                    maintenanceState += "," + MaintainConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode();
                    isOverMileage = Boolean.TRUE;
                    isUpdateCount++;
                    maintenance.setPreMileage(nextMileage);

                    //加入通知列
                    CarMaintenance notify = new CarMaintenance();
                    BeanUtils.copyProperties(maintenance, notify);
                    notify.setRemindKind(MaintainConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode());
                    notify.setState(String.valueOf(MaintainConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode()));
                    notifyList.add(notify);
                }
            } else {
                isOverMileage = Boolean.TRUE;
                inVaildCount++;
            }

            //设定时间
            if (maintenance.getNextTime() != null) {
                //1.  前三天
                long diffDays = DateTimeUtil.diffDays(maintenance.getNextTime(), DateTimeUtil.getUTCNowTime());
                if (diffDays == 3 && !stateSet.contains(MaintainConstant.MileageMaintenanceEnum.PRE_3_DAY.getCode())) {
                    maintenanceState += "," + MaintainConstant.MileageMaintenanceEnum.PRE_3_DAY.getCode();
                    isUpdateCount++;

                    CarMaintenance notify = new CarMaintenance();
                    BeanUtils.copyProperties(maintenance, notify);
                    notify.setRemindKind(MaintainConstant.MileageMaintenanceEnum.PRE_3_DAY.getCode());
                    notify.setState(String.valueOf(MaintainConstant.MileageMaintenanceEnum.PRE_3_DAY.getCode()));
                    notifyList.add(notify);
                }
                //2. 当天
                if (diffDays == 0 && !stateSet.contains(MaintainConstant.MileageMaintenanceEnum.TIME_UP.getCode())) {
                    maintenanceState += "," + MaintainConstant.MileageMaintenanceEnum.TIME_UP.getCode();
                    isUpdateCount++;
                    maintenance.setPreTime(maintenance.getNextTime());

                    CarMaintenance notify = new CarMaintenance();
                    BeanUtils.copyProperties(maintenance, notify);
                    notify.setRemindKind(MaintainConstant.MileageMaintenanceEnum.TIME_UP.getCode());
                    notify.setState(String.valueOf(MaintainConstant.MileageMaintenanceEnum.TIME_UP.getCode()));
                    notifyList.add(notify);
                    isOverIime = Boolean.TRUE;
                }
            }else {
                isOverIime = Boolean.TRUE;
                inVaildCount++;
            }

            //都失效了 则失效
            if (isOverMileage && isOverIime) {
                isUpdateCount++;
                maintenance.setInvalid(Boolean.TRUE);
            }

            if (isUpdateCount > 0 || inVaildCount > 1) {
                maintenanceState = maintenanceState.trim();
                if (maintenanceState.startsWith(",")) {
                    maintenanceState = maintenanceState.replaceFirst(",", "");
                }
                if (maintenanceState.contains(MaintainConstant.MileageMaintenanceEnum.TIME_UP.getCode() + "") &&
                        maintenanceState.contains(MaintainConstant.MileageMaintenanceEnum.ARRIVAL_MILEAGE.getCode() + "")) {
                    maintenance.setInvalid(Boolean.TRUE);
                }

                maintenance.setState(maintenanceState.trim());
                carMaintenanceService.updateForJob(maintenance);
            }
        }

        log.info("里程保养通知提醒{}", JSON.toJSONString(notifyList));
        notifiedCarMaintainMsg(notifyList);
    }

    //按类型 通知
    private void notifiedCarMaintainMsg(List<CarMaintenance> maintenances) {
        if (CollectionUtils.isEmpty(maintenances)) {
            return;
        }
        //1. 入库站内信
        String utcNowTime = DateTimeUtil.getUTCNowTime();

        //设置用户消息摘要
        List<UserMsgDigestDto> userMsgDigestes = new ArrayList<>();
        //设置用户提醒消息
        List<CarMaintenanceMsgDto> carMaintenanceMsgDtos = new ArrayList<>();

        //终端用户消息摘要
        List<UserMsgDigestDto> directMsgDigestes = new ArrayList<>();
        //终端用户提醒消息
        List<CarMaintenanceMsgDto> directMaintenanceMsgs = new ArrayList<>();


        for (CarMaintenance maintenance : maintenances) {
            List<Pair<Integer, Long>> userList = getAllUserList(maintenance);
            for (Pair<Integer, Long> pair : userList) {
                String digestId = ShardingIdHandlerUtil.genUserMsgDigestId(maintenance.getFkId(), maintenance.getFkIdType(), UserMsgDigestKindConstant.MAINTENANCE);
                //消息摘要
                UserMsgDigestDto msgDigest = new UserMsgDigestDto(digestId, utcNowTime, maintenance);
                msgDigest.setFkIdType(pair.getFirst());
                msgDigest.setFkId(pair.getSecond());
                userMsgDigestes.add(msgDigest);

                //详情
                CarMaintenanceMsgDto carMaintenanceMsgDto = new CarMaintenanceMsgDto(digestId, utcNowTime, maintenance);
                carMaintenanceMsgDto.setFkIdType(pair.getFirst());
                carMaintenanceMsgDto.setFkId(pair.getSecond());
                carMaintenanceMsgDtos.add(carMaintenanceMsgDto);
            }

            //判断是否同步推送给终端用户
            if (Objects.equals(1, maintenance.getPushEndUser()) && !Objects.equals(maintenance.getCarId(), maintenance.getFkId())) {
                //推站内信给车辆终端用户
                String directDigestId = ShardingIdHandlerUtil.genUserMsgDigestId(maintenance.getCarId(), maintenance.getFkIdType(), UserMsgDigestKindConstant.MAINTENANCE);
                UserMsgDigestDto directMsgDigest = new UserMsgDigestDto(directDigestId, utcNowTime, maintenance);
                directMsgDigest.setFkId(maintenance.getCarId());
                directMsgDigest.setFkIdType(FkIdType.DEVICE);
                directMsgDigestes.add(directMsgDigest);

                CarMaintenanceMsgDto directMaintenanceMsg = new CarMaintenanceMsgDto(directDigestId, utcNowTime, maintenance);
                directMaintenanceMsg.setFkId(maintenance.getCarId());
                directMaintenanceMsg.setFkIdType(FkIdType.DEVICE);
                directMaintenanceMsgs.add(directMaintenanceMsg);
            }
        }

        //邮箱推送
        if (!CollectionUtils.isEmpty(carMaintenanceMsgDtos)) {
            carMaintenanceMsgDtos = carMaintenanceMsgDtos.stream().filter(CarMaintenanceMsgDto::getNotice).collect(toList());
//            MqMsg<List<CarMaintenanceMsgDto>> mqMsg = new MqMsg<>();
//            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_MAINTENANCE_EMAIL);
//            mqMsg.setData(carMaintenanceMsgDtos);
            List<CarMaintenanceMsg> carMaintenanceMsgs = BeanUtil.copyToList(carMaintenanceMsgDtos, CarMaintenanceMsg.class);
            carMaintenanceService.handlePushCarMaintenanceEmail(carMaintenanceMsgs);
//            mQProducer.sendDataToAppPushMsgQueue(RocketMQConstant.TOPIC_EMAIL_PUSH_CAR_MAINTENANCE, JSONArray.toJSONString(mqMsg));
        }

        carMaintenanceMsgDtos.addAll(directMaintenanceMsgs);
        //批量插入提醒消息
        if (!CollectionUtils.isEmpty(carMaintenanceMsgDtos)) {
            Map<Integer, MachineType> machineTypeMap = machineTypeService.getAllMap();
            List<List<CarMaintenanceMsgDto>> subList = ListUtils.subList(carMaintenanceMsgDtos, 100);
            for (List<CarMaintenanceMsgDto> sub : subList) {
                carMaintenanceMsgService.insertBatch(sub);
                push2App(sub, machineTypeMap);
            }
        }

        userMsgDigestes.addAll(directMsgDigestes);
        //批量插入消息摘要表
        if (!CollectionUtils.isEmpty(userMsgDigestes)) {
            List<List<UserMsgDigestDto>> subList = ListUtils.subList(userMsgDigestes, 100);
            for (List<UserMsgDigestDto> digests : subList) {
                userMsgDigestService.insertBatch(digests);
            }
        }
    }

    private void push2App(List<CarMaintenanceMsgDto> carmaMaintenanceMsgDtos, Map<Integer, MachineType> machineTypeMap) {
        Map<String, List<AppPush>> key2AppPushs = msgPushHelper.getKey2AppPush(carmaMaintenanceMsgDtos);
        if (MapUtils.isEmpty(key2AppPushs)) {
            return;
        }

        List<Long> carIds = carmaMaintenanceMsgDtos.stream().map(CarMaintenanceMsgDto::getCarId).collect(toList());
        Map<Long, Integer> carId2MachineType = carService.getBasebyCarIds(carIds).stream()
                .collect(Collectors.toMap(CarDto::getCarId, CarDto::getMachineType));
        Map<String, RemoteUserPushInfoVo> key2PushInfo = msgPushHelper.getKey2PushInfo(carmaMaintenanceMsgDtos);
        carmaMaintenanceMsgDtos.forEach(v -> {
            List<AppPush> appPushes = key2AppPushs.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            if (CollectionUtils.isEmpty(appPushes)) {
                return;
            }

            RemoteUserPushInfoVo userPushInfoVo = key2PushInfo.get(UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()));
            appPushes.forEach(appPush -> msgPushHelper.sendAppIfSiteMsgPushOpen(
                    userPushInfoVo,
                    () -> buildAppPushMsg(v, userPushInfoVo, machineTypeMap.get(carId2MachineType.get(v.getCarId())), appPush)
            ));
        });
    }

    private AppPushMsgDto buildAppPushMsg(CarMaintenanceMsgDto carMaintenanceMsgDto,
                                          RemoteUserPushInfoVo userPushInfoVo, MachineType machineType, AppPush appPush) {
        if (Objects.isNull(appPush)) {
            return null;
        }

        String trans = msgPushHelper.getTrans(appPush.getLang(), MsgPushTransConstant.CODE_101007);
        JSONObject param = new JSONObject();
        param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.CAR_MAINTENANCE_MESSAGE_PUSH);
        // 透传消息id
        param.put(MsgPushParamConstant.PARAM_A, carMaintenanceMsgDto.getMaintainMsgId());

        String content = machineType.getMachineTypeName() + trans;
        return AppPushMsgDto.builder()
                .clientType(appPush.getClientType())
                .registrationId(appPush.getClientId())
                .msgTitle(trans)
                .msgContent(content)
                .alertContent(content)
                .extrasParams(param.toJSONString())
                .extrasParamMap(param)
                .ring(userPushInfoVo.getRing())
                .disturb(userPushInfoVo.getDisturb())
                .pushType(appPush.getPushType())
                .build();
    }

    private List<Pair<Integer, Long>> getAllUserList(CarMaintenance maintenance) {
        Integer fkIdType = maintenance.getFkIdType();
        switch (fkIdType) {
            case FkIdType.ENT:
                return getAllUserListForEnt(maintenance);
            case FkIdType.DEPT:
                return getAllUserListForDept(maintenance);
            case FkIdType.EMPLOYEE:
            case FkIdType.DEVICE:
            case FkIdType.CLIENT_USER:
                return Collections.singletonList(Pair.of(fkIdType, maintenance.getFkId()));
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private List<Pair<Integer, Long>> getAllUserListForDept(CarMaintenance maintenance) {
        List<Long> employeeIdList = userService.getAllEmployeeIdByDept(maintenance.getFkId());
        return employeeIdList.stream()
                .map(id -> Pair.of(FkIdType.EMPLOYEE, id))
                .collect(toList());
    }

    private List<Pair<Integer, Long>> getAllUserListForEnt(CarMaintenance maintenance) {
        List<Long> employeeIdList = userService.getAllEmployeeIdByEnt(maintenance.getFkId());
        return employeeIdList.stream()
                .map(id -> Pair.of(FkIdType.EMPLOYEE, id))
                .collect(toList());
    }

}
