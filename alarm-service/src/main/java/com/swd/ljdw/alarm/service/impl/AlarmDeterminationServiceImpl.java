package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.config.SnowFlakeComponent;
import com.swd.ljdw.alarm.constant.EhcacheConstant;
import com.swd.ljdw.alarm.constant.LocationEumDef;
import com.swd.ljdw.alarm.constant.PunchConstant;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mid.AlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.vo.CarInfoVo;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.base.core.util.ApplicationContextUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.Env;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AlarmDeterminationServiceImpl implements AlarmDeterminationService {

    @Autowired
    private PositionRedisService positionRedisService;
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private EhcacheService ehcacheService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private AccHistoryService accHistoryService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private UserService userService;
    @Autowired
    private List<AlarmHandler> alarmHandlerList;
    @Autowired
    private RedisService redisService;
    @Autowired
    private List<PlatformAlarmProducer> platformAlarmProducerList;
    @Autowired
    private ConsumerConfig consumerConfig;
    @Autowired
    private ThreadPoolTaskExecutor alarmAsyncExecutor;
    @Value("${spring.profiles.active}")
    private String environment;

    /**
     * 告警处理器
     * 通过{@link AlarmDeterminationServiceImpl#postConstruct()}初始化
     */
    private Map<Integer, AlarmHandler> alarmHandlerMap;

    @Autowired
    private TwRmCacheService twRmCacheService;

    @PostConstruct
	private void postConstruct() {
        initAlarmHandlerMap();
    }

    private void initAlarmHandlerMap() {
        if(CollectionUtils.isEmpty(alarmHandlerList)) {
            alarmHandlerMap = Collections.emptyMap();
            return;
        }

        Map<Integer, AlarmHandler> tempMap = new HashMap<>(alarmHandlerList.size());
        for (AlarmHandler alarmHandler : alarmHandlerList) {
            int alarmId = alarmHandler.handleAlarmId();
            AlarmHandler usedAlarmHandler = tempMap.putIfAbsent(alarmId, alarmHandler);
            if (Objects.nonNull(usedAlarmHandler)) {
                log.warn("告警{}处理器存在不同处理：已使用{}，未使用{}", alarmId, usedAlarmHandler, alarmHandler);
            }
        }
        alarmHandlerMap = Collections.unmodifiableMap(tempMap);
    }

    //同一设备,避免数据的并发处理产生异常
    @Override
    public void alarmDetermination(PositionDto position) {
        String imei = position.getImei();
        if (StringUtils.isBlank(imei)) {
            log.error("imei为空，数据{}", position);
            return;
        }
        try {
            CarInfoVo carInfoVo = loadCarInfoVo(imei);
            //处理当前数据
            alarmDeterminationProcess(position, carInfoVo);
        } catch (Exception e) {
            log.error("positionHandle异常", e);
        }
    }
    private CarInfoVo loadCarInfoVo(String imei) {
        List<String> fields = Arrays.asList(
                RedisConstant.REDIS_TER_ID,
                RedisConstant.REDIS_TER_TYPE,
                RedisConstant.REDIS_TER_ALARM,
                RedisConstant.ALARM_TIME);
        Map<String, String> hmget = redisService.hmget(RedisConstant.TERMINAL_IMEI_HEAD + imei, fields);

        CarInfoVo carInfoVo = new CarInfoVo();


        if (MapUtils.isEmpty(hmget)) {
            log.error("redis中无车辆信息，imei={}", imei);
            return carInfoVo;
        }


        carInfoVo.setCarId(hmget.get(RedisConstant.REDIS_TER_ID));

        // 最后告警时间
        Map<String, String> lastAlarmTimes = getLastAlarmTimes(hmget.get(RedisConstant.ALARM_TIME));
        carInfoVo.setLastAlarmsTime(lastAlarmTimes);
        // 终端信息
        if (StringUtils.isNotBlank(hmget.get(RedisConstant.REDIS_TER_TYPE))){
            String[] typeArr = hmget.get(RedisConstant.REDIS_TER_TYPE).split(",");
            Terminal terminal = new Terminal();
            terminal.setImei(imei);
            terminal.setMachineTypeId(Integer.parseInt(typeArr[0]));
            terminal.setWireless(Integer.parseInt(typeArr[1]) == 1);
            carInfoVo.setTerminal(terminal);
        }

        // 告警开关
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = getCarAlarmSwitchs(hmget.get(RedisConstant.REDIS_TER_ALARM),
                hmget.get(RedisConstant.REDIS_TER_TYPE), hmget.get(RedisConstant.REDIS_TER_ID));

        carInfoVo.setAlarm(hmget.get(RedisConstant.REDIS_TER_ALARM));
        carInfoVo.setCarAlarmSwitchMap(carAlarmSwitchMap);
        return carInfoVo;
    }

    /***
     * 最后告警时间
     * @param alarmsTime
     * @return
     */
    private Map<String, String> getLastAlarmTimes(String alarmsTime){
        Map<String, String> map = new HashMap<>();
        if(StringUtils.isBlank(alarmsTime)) {
            return map;
        }
        return JSONObject.parseObject(alarmsTime, new TypeReference<Map<String, String>>() {});

    }

    /**
     * 告警开关
     * @param carSwitchesString
     * @param type
     * @param carId
     * @return
     */
    private Map<Integer, CarAlarmSwitch> getCarAlarmSwitchs(String carSwitchesString, String type, String carId) {
        List<CarAlarmSwitch> carAlarmSwitchList = new ArrayList<>(0);
        if(StringUtils.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
        }
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = CarAlarmSwitchConstant.getDefaultMap(Integer.parseInt(type.split(",")[0]), Long.parseLong(carId));
        //用户自定义值
        for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
            carAlarmSwitchMap.put(carAlarmSwitch.getType(), carAlarmSwitch);
//            if(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.equals(carAlarmSwitch.getType())
//                    && StringUtils.isNotBlank(carAlarmSwitch.getValue())){
//                carAlarmSwitch.setValue(Integer.parseInt(carAlarmSwitch.getValue()) / 3600 + "");
//            }
        }
        return carAlarmSwitchMap;
    }

    @Override
    public void alarmDeterminationProcess(PositionDto position, CarInfoVo carInfoVo) {
        PositionDto prePosition = positionRedisService.getPrePosition(position.getImei());
        machineAlarmHandle(prePosition, position, carInfoVo);
        //当前定位时间大于前一次定位时间，则更新最新定位
        if (!position.getOldDataFlag()) {
            positionRedisService.modifyLatestPosition(position);
        }
        //S309 S309L打卡包不含经纬度，当状态包处理，入库打卡记录表
        positionPunchHandle(prePosition, position, carInfoVo);
        //S711L、S722L充电状态变更时，入库统计
        chargingStatusHandle(position, carInfoVo);
        //更新数据库的静止时间
        insertLastPos(prePosition, position);

        //批量入库处理
        if (!position.getTerStatusFlag()) {
//            positionRedisService.addHistoryPosition(position);
            mqProducer.sendInsertPosition(JSON.toJSONString(position),position.getImei());
            //国内或者是海外台湾锐猛才发送
            if (environment.startsWith(Env.INTERNAL_PROD.getEnv()) || twRmCacheService.isTwRmImei(position.getImei())) {
                mqProducer.sendOpenSourceLocation(JSON.toJSONString(position));
            }
            //已经无消费者处理，所以注释掉
//            positionPushTwHandle(prePosition, position);
        }
        //acc有变化则入库；旧数据如果计算，会出现acc持续时间为负的情况
        if (!position.getOldDataFlag()) {
            accHistoryService.addHisAcc(prePosition, position);
        }
    }

    private void positionPunchHandle(PositionDto prePosition, PositionDto position, CarInfoVo carInfoVo) {
        if (position.getExDataMap() == null) {
            return;
        }
//        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Terminal ter = carInfoVo.getTerminal();
        if (ter == null) {
            return;
        }
        //S309 S309L 上班打卡后，才开启GPS定位，所以要将打卡记录里的经纬度更新为下一次GPS定位包里的地址
        //非状态包、非首次定位、最近一次打卡记录是上班打卡、redis上记录需要修改地址经纬度->更新数据库上班打卡记录的经纬度、更新redis
        //如果上班打卡后的第一个数据包就是下班打卡包，不会进入此逻辑，因为上下班打卡包以状态包传进来
        if ((MachineTypeID.S309 == ter.getMachineTypeId() || MachineTypeID.S309L == ter.getMachineTypeId())
                && prePosition != null && !position.getTerStatusFlag()) {
            String posStatus = positionRedisService.getPunchInPosChangeStatus(position);
            RemotePunchRecordDto record = userService.getLatestPunchRecord(position.getImei());
            if (record != null && PunchConstant.PUNCH_IN_TYPE == record.getType()
                    && StringUtils.isNotBlank(posStatus) && PunchConstant.PUNCH_IN_POS_NEED_CHANGE.equals(posStatus)) {
                record.setLon(position.getLon());
                record.setLat(position.getLat());
                record.setUpdateTime(DateTimeUtil.getNowTime());
                positionRedisService.modifyPunchInPosChangeStatus(position, PunchConstant.PUNCH_IN_POS_NOT_NEED_CHANGE);
                CompletableFuture.runAsync(() -> {
                    long currentTimeMillis = System.currentTimeMillis();
                    userService.updatePunchRecordPos(record);
                    log.info("imei:{},更新打卡记录耗时{}",record.getImei(),System.currentTimeMillis() - currentTimeMillis);
                });
            }
        }

        //打卡信息需要入库
        if (position.getExDataMap().containsKey(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS)
                && position.getExDataMap().containsKey(LocationEumDef.Ext_PUNCH_IN_OUT_TIME)) {
            //入库db
            String now = DateTimeUtil.getNowTime();
            RemotePunchRecordDto punchRecord = new RemotePunchRecordDto();
            punchRecord.setRecordId(SnowFlakeComponent.getInstance().nextId());
            punchRecord.setCreateTime(now);
            punchRecord.setPunchTime(DateTimeUtil.getUTCTime(Long.parseLong(position.getExDataMap().get(LocationEumDef.Ext_PUNCH_IN_OUT_TIME))));
            punchRecord.setUpdateTime(now);
            punchRecord.setImei(position.getImei());
            punchRecord.setLat(position.getLat());
            punchRecord.setLon(position.getLon());
            punchRecord.setState(PunchConstant.PUNCH_STATE_NORMAL);
            punchRecord.setType(Integer.parseInt(position.getExDataMap().get(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS)));
            CompletableFuture.runAsync(() -> {
                long currentTimeMillis = System.currentTimeMillis();
                userService.savePunchRecord(punchRecord);
                log.info("imei:{},保存打卡记录耗时{}",punchRecord.getImei(),System.currentTimeMillis() - currentTimeMillis);
            });

            if (PunchConstant.PUNCH_IN_TYPE == punchRecord.getType()) {
                //上班打卡 更新redis，便于后续更新地址
                positionRedisService.modifyPunchInPosChangeStatus(position, PunchConstant.PUNCH_IN_POS_NEED_CHANGE);
            }

            //发消息到alarm
            mqProducer.sendPunchAlarm(punchRecord);
        }
    }

    @Deprecated
    private void updateDBStopDt(PositionDto prePosition, PositionDto position) {
        //运动间隔作为静止时间;
        //首次定位的时间作为第一个静止时间;其他速度大于10则变动静止时间点
        PositionDto posDb = new PositionDto();
        posDb.setImei(position.getImei());
        posDb.setStopDt(DateTimeUtil.getUTCTime(position.getLongTime()));
        posDb.setSpeed(position.getSpeed());
        String ehKey = RedisConstant.getTerHashId(position.getImei()) + EhcacheConstant.EHCACHE_SHARP + RedisConstant.REDIS_TER_STOP_DB;
        if (prePosition == null) {
            ehcacheService.put(ehKey, position.getPointDt());
            deviceService.updateStopDtAndSpeed(posDb);
        } else if (position.getSpeed() > consumerConfig.getStaticSpeedValve()) {
            Object stopTimeDB = ehcacheService.get(ehKey);
            if (stopTimeDB == null || DateTimeUtil.diffSeconds(position.getPointDt(), (String) stopTimeDB) > 5 * 60) {
                ehcacheService.put(ehKey, position.getPointDt());
                deviceService.updateStopDtAndSpeed(posDb);
            }
        }
    }


    private void insertLastPos(PositionDto prePosition, PositionDto position) {
        if (position.getOldDataFlag() == null || !position.getOldDataFlag()){
            position.setOnline(1);
            position.setDataDt(DateTimeUtil.getUTCNowTime());

            Object lastPostTimeTmp = ehcacheService.get(RedisConstant.LAST_POST_TIME);
            Object lastPosition = ehcacheService.get(RedisConstant.LAST_POSITION);
            if (lastPostTimeTmp != null && lastPosition != null){
                HashMap<String, PositionDto> positionHashMap = (HashMap<String, PositionDto>)lastPosition;
                //大于10秒，则进行如可
                if (System.currentTimeMillis() - (Long) lastPostTimeTmp > 10000){
                    ehcacheService.removeBatch(RedisConstant.LAST_POS_AND_TIME);
                    CompletableFuture.runAsync(() -> {
                        long currentTimeMillis = System.currentTimeMillis();
                        deviceService.insertLastPosBatch(positionHashMap);
                        log.info("*******最后点位插入执行耗时{}",System.currentTimeMillis() - currentTimeMillis);
                    });
                }else {
                    positionHashMap.put(position.getImei(),position);
                    ehcacheService.put(RedisConstant.LAST_POSITION,positionHashMap);
                }
            }else {
                ehcacheService.put(RedisConstant.LAST_POST_TIME,System.currentTimeMillis());
                HashMap<String, PositionDto> positionHashMap = new HashMap<>();
                positionHashMap.put(position.getImei(),position);
                ehcacheService.put(RedisConstant.LAST_POSITION,positionHashMap);
            }
        }

    }

    private void machineAlarmHandle(PositionDto prePosition, PositionDto position, CarInfoVo carInfoVo) {
        String imei = position.getImei();
        Terminal ter = carInfoVo.getTerminal();
        if (ter == null) {
            return;
        }
//        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = carInfoVo.getCarAlarmSwitchMap();
        //单车总开关
        boolean carAlarmAllOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL).getIsOpen();
        if (!carAlarmAllOpen) {
            return;
        }
        //长期静止设备，状态数据产生报警，定位时间复用的旧时间可能是数天前的
        //报警时间，如果是心跳包，则用当前时间；若为定位包，则用定位时间
        String alarmTime = position.getTerStatusFlag() ? DateTimeUtil.getUTCNowTime() : DateTimeUtil.getUTCTime(position.getLongTime());
//        Map<String, String> lastAlarmsTime = terminalCacheService.getPreAlarmsTime(imei);
        Map<String, String> lastAlarmsTime = carInfoVo.getLastAlarmsTime();


        //优化  2025年7月1日15:01:09
        List<String> results = new ArrayList<>();
        for (PlatformAlarmProducer producer : platformAlarmProducerList) {
            try {
                String result = producer.produce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime);
                if (!Objects.equals(result, PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE)) {
                    results.add(result);
                }
            } catch (Exception e) {
                log.error("{}告警处理异常", JSON.toJSONString(position), e);
            }
        }
        //W20L AC/车门报警 （W20L是由心跳包上传的AC/车门报警，需单独处理，默认处理器不支持心跳）
        if(MachineTypeID.W20L==ter.getMachineTypeId()){
            try {
                PlatformAlarmProducer producerAc = ApplicationContextUtils.getBean(AcPlatformAlarmProducer.class);
                PlatformAlarmProducer producerDoor = ApplicationContextUtils.getBean(DoorPlatformAlarmProducer.class);
                String ac = producerAc.doProduce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime);
                String door = producerDoor.doProduce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime);
                if (!Objects.equals(ac, PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE)) {
                    results.add(ac);
                }
                if (!Objects.equals(door, PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE)) {
                    results.add(door);
                }
            }catch (Exception e) {
                log.error("{}==AC/停车告警处理异常", JSON.toJSONString(position.getImei()), e);
            }

        }

        StringJoiner stringJoiner = new StringJoiner(":");
        stringJoiner.add(position.getAlarm());
        results.forEach(stringJoiner::add);

//        List<CompletableFuture<String>> completableFutureList = platformAlarmProducerList.stream()
//                .map(producer -> CompletableFuture.supplyAsync(
//                        () -> producer.produce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime), alarmAsyncExecutor)
//                )
//                .collect(Collectors.toList());
//        StringJoiner stringJoiner = new StringJoiner(":");
//        stringJoiner.add(position.getAlarm());
//        completableFutureList.stream()
//                .map(cf -> {
//                    try {
//                        return cf.get();
//                    } catch (InterruptedException | ExecutionException e) {
//                        log.error("{}告警处理异常", JSON.toJSONString(position), e);
//                        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
//                    }
//                })
//                .filter(alarm -> !Objects.equals(alarm, PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE))
//                .forEach(stringJoiner::add);

        position.setAlarm(stringJoiner.toString());

        String alarms = position.getAlarm();
        //控制在100字符以内，不然入库会报错
        if (position.getAlarm().length() > 100) {
            String tmpAlarm = position.getAlarm().substring(0, 100);
            alarms = tmpAlarm.substring(0, tmpAlarm.lastIndexOf(":"));
        }
        List<AlarmDto> alarmDtoList = alarmExString2AlarmDto(alarms);
        Collections.sort(alarmDtoList);

        // alarmtype 特殊定制类型转换
        doSpecialAlarmTypeConversion(alarmDtoList,ter);

        if (alarmDtoList.size() > 10) {
            log.warn("报警数量={}，截取10个，原始数据={}", alarmDtoList.size(), position);
            alarmDtoList = alarmDtoList.subList(0, 10);
            alarms = alarmDto2AlarmExString(alarmDtoList);
        } else {
            alarms = alarmDto2AlarmExString(alarmDtoList);
        }

        //怠速报警判断
        //优化 2025年7月1日14:41:35
//        String continuousState = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.CONTINUOUS_STATE);
//        String idleAlarmStatus = redisService.get(RedisConstant.getTerHashId(imei), RedisConstant.IDLE_ALARM);
//        boolean idleAlarm = BruneiTeamStatusTypeConstant.IDLE_CAR.equals(continuousState);
//        boolean idleAlarmFlag = BruneiTeamStatusTypeConstant.IDLE_ALARM.equals(idleAlarmStatus);

//        Map<String, String> map = redisService.hmget(RedisConstant.getTerHashId(imei), Arrays.asList(RedisConstant.IDLE_ALARM, RedisConstant.CONTINUOUS_STATE));
//        boolean idleAlarm = Objects.equals(BruneiTeamStatusTypeConstant.IDLE_CAR, map.get(RedisConstant.CONTINUOUS_STATE));
//        boolean idleAlarmFlag = Objects.equals(BruneiTeamStatusTypeConstant.IDLE_ALARM, map.get(RedisConstant.IDLE_ALARM));

//        CarAlarmSwitch carAlarmSwitch = carAlarmSwitchMap.get(MachineAlarmSwitch.IDLE_ALARM);
//        Boolean idleAlarmSwitch = carAlarmSwitch.getIsOpen();
//        if (idleAlarmSwitch == null){
//            idleAlarmSwitch = false;
//        }
//        //怠速，并且当前没有怠速报警的标志锁
//        if (idleAlarm && !idleAlarmFlag && idleAlarmSwitch){
//            //产生怠速报警
//            AlarmDto alarmDto = new AlarmDto(String.valueOf(AlarmTypeConstant.ALARM_TYPE_IDLE_ALARM), "");
//            alarmDtoList.add(alarmDto);
//            redisService.set(RedisConstant.getTerHashId(imei), RedisConstant.IDLE_ALARM,BruneiTeamStatusTypeConstant.IDLE_ALARM);
//
//            alarms = position.getAlarm() + ":" + AlarmTypeConstant.ALARM_TYPE_IDLE_ALARM;
//            log.info("产生怠速报警{}",JSON.toJSONString(position));
//            //产生怠速定位exData
//            handleIdleExData(position);
//        }
//
//        //如果是正在怠速报警中
//        if (idleAlarmFlag && idleAlarmSwitch){
//            handleIdleExData(position);
//        }

        // 如果受限报警开关为 true ，则需要受限驾驶报警检查
        CarAlarmSwitch driveLimitSwitch = carAlarmSwitchMap.get(MachineAlarmSwitch.DRIVE_LIMITATION_ALARM);
        if (!Objects.isNull(driveLimitSwitch) && driveLimitSwitch.getIsOpen() != null && driveLimitSwitch.getIsOpen()) {
            alarms = this.checkDriveLimitation(position, alarmDtoList, alarms, carAlarmSwitchMap.get(AlarmTypeConstant.ALARM_TYPE_DRIVE_LIMITATION));
        }

        // 告警触发的业务处理
        for (AlarmDto alarmDto : alarmDtoList) {
            alarmHandlerMap.getOrDefault(Integer.valueOf(alarmDto.getAlarmId()), AlarmHandler.DEFAULT)
                    .handle(prePosition, position, alarmDto);
        }
        List<AlarmDto> validAlarms = new ArrayList<>();
        List<AlarmDto> invalidAlarms = new ArrayList<>();
		//alarmsTime记录最后一次报警的时间，当前alarm里相同ID有多个报警不影响，因为报警时间是一样的，取一个就行，当前代码即取了最后一个
		Map<String, String> alarmsTime = new HashMap<>();
        for (AlarmDto dto : alarmDtoList) {
            String alarmId = dto.getAlarmId();
            String lastTime = lastAlarmsTime.get(alarmId);
			int alarmIdInt = Integer.parseInt(alarmId);
            if (StringUtils.isBlank(lastTime)) {
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
                continue;
            }

            // 无需校验报警时间的，直接加入
            if (AlarmTypeConstant.NO_CHECK_TIME_ALARM_LIST.contains(alarmIdInt)) {
                validAlarms.add(dto);
                continue;
            }

            //上一次报警时间~当前报警时间的时间间隔，单位：秒
            int interval = DateTimeUtil.diffSeconds(alarmTime, lastTime);
            // 受限驾驶报警时间和围栏超速报警时间间隔限制9秒以上
            if (alarmIdInt == AlarmTypeConstant.ALARM_TYPE_DRIVE_LIMITATION) {
                if (interval > 9) {
                    validAlarms.add(dto);
                }
                continue;
            }

            //围栏超速报警时间限制一分钟以上
            if (alarmIdInt == AlarmTypeConstant.ALARM_TYPE_FENCE_OVER_SPEED_ALARM) {
                if (interval >= 60) {
                    validAlarms.add(dto);
                    alarmsTime.put(alarmId, alarmTime);
                }
                continue;
            }

            // 防干扰报警时间间隔限制5秒以上
            if (alarmIdInt == AlarmTypeConstant.ALARM_TYPE_JAMMER_SIGNAL_ALERT) {
                if (interval > 5) {
                    validAlarms.add(dto);
                }
                continue;
            }

            //出入围栏不做报警时间间隔限制
            if (isCarFenceAlarm(alarmIdInt)) {
                validAlarms.add(dto);
                continue;
            }
            // 路径规划偏离告警已采用设定的时间间隔
            if (alarmIdInt == AlarmTypeConstant.ALARM_TYPE_OUTSIDE_THE_PATH) {
                validAlarms.add(dto);
                continue;
            }
            // AC报警或车门报警不做报警时间间隔限制
            if (isAcAlarmOrDoorAlarm(alarmIdInt)) {
                validAlarms.add(dto);
                continue;
            }
			if (isAdsAndDsmAlarmId(alarmIdInt)){
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
                continue;
            }
            //视频报警
            boolean videoAlarmFlag = alarmIdInt == AlarmTypeConstant.ALARM_TYPE_VIDEO_SIGNAL_LOSS
                    || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_OCCLUDED_VIDEO_PICTURE
                    || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_STORAGE_UNIT_FAILURE;
            if (alarmIdInt == AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT && interval > consumerConfig.getAlarmAccTimeoutIntervalSecond()) {
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
            } else if (videoAlarmFlag && interval > consumerConfig.getAlarmVideoIntervalSecond()) {
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
            } else if (alarmIdInt != AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT && !videoAlarmFlag && interval > consumerConfig.getAlarmIntervalSecond()) {
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
            } else {
                invalidAlarms.add(dto);
            }
        }
        if (invalidAlarms.size() > 0) {
            log.debug("报警时间限制alarms={},定位数据=【{}】", alarmDto2AlarmExString(invalidAlarms), position);
        }
        if (alarmsTime.size() > 0) {
            lastAlarmsTime.putAll(alarmsTime);
            terminalCacheService.updateAlarmTime(imei, lastAlarmsTime);
        }
        /*
         * alarms和filterValidAlarm区别：
         * alarms的通过设备告警开关判定的就会进machineAlarm表
         * 但在此基础上，在filterValidAlarm中的才会触发告警推送
         */
        position.setAlarm(alarms);
        position.setFilterValidAlarm(alarmDto2AlarmExString(validAlarms));
		if (StringUtils.isNotBlank(alarms)) {
            //兼容旧格式，alarm接收的pointDt是时间戳
            PositionDto pos = new PositionDto();
            BeanUtils.copyProperties(position, pos);
            pos.setPointDt(position.getLongTime().toString());

            // 使用线程池执行异步任务
            alarmAsyncExecutor.execute(() -> {
                try {
                    mqProducer.sendAlarm(pos);
                } catch (Exception e) {
                    log.error("异步发送告警消息失败，position={}", JSON.toJSONString(pos), e);
                }
            });
//            mqProducer.sendAlarm(pos);
        }
    }


    private void doSpecialAlarmTypeConversion(List<AlarmDto> alarmDtoList, Terminal ter) {
        if (SysConstant.PROFILE_ABROAD.equals(environment)) {
            // 20240606 修改 v1.2.5 需求：P1设备低压告警（3 和8 ） 转化为电量警告（110）
            if(Objects.equals(MachineTypeID.P1, ter.getMachineTypeId())){
                for (int i = 0; i< alarmDtoList.size(); i++){
                    AlarmDto alarmDto = alarmDtoList.get(i);
                    if(String.valueOf(AlarmTypeConstant.ALARM_TYPE_POWER_LACK).equals(alarmDto.getAlarmId()) || String.valueOf(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX).equals(alarmDto.getAlarmId())){
                        log.info("doSpecialAlarmTypeConversion P1!");
                        alarmDto.setAlarmId(String.valueOf(AlarmTypeConstant.ALARM_TYPE_BATTERY));
                    }
                }
            }
        }
    }

    /**
     * 判断position的定位时间和速度是否已到达受限驾驶程度
     *
     * @param position       定位点
     * @param alarmDtoList   报警集合，用于存储新增的报警code
     * @param alarms         报警字符串
     * @param carAlarmSwitch
     * @return 更新后的报警字符串
     */
    private String checkDriveLimitation(PositionDto position, List<AlarmDto> alarmDtoList, String alarms, CarAlarmSwitch carAlarmSwitch) {
        log.debug("imei: {} 速度为:{} ", position.getImei(), position.getSpeed());
        // 判断 alarms 和 list 是否含有 101 报警
        boolean strContains101 = alarms.contains(":101");
        boolean listContains101 = false;
        if (!alarmDtoList.isEmpty()) {
            listContains101 = alarmDtoList.stream().anyMatch(alarmDto -> Objects.equals(Objects.toString(AlarmTypeConstant.ALARM_TYPE_DRIVE_LIMITATION), alarmDto.getAlarmId()));
        }

        // 校验定位速度是否为零
        if (position.getSpeed() <= 4) {
            alarms = position.getAlarm().replace(":101", "");
            // 去除集合中的 ":101" 字符串
            if (listContains101) {
                alarms = alarms.replace(":101", "");
            }
            log.debug("imei: {} 定位速度为:{} 不超过4km/h, 不存在受限驾驶报警", position.getImei(), position.getSpeed());
            return alarms;
        }

        // 校验是否存在受限设置
        if (Objects.isNull(carAlarmSwitch) || StringUtils.isBlank(carAlarmSwitch.getValue())) {
            return alarms;
        }
        String pointDt = position.getPointDt();

        log.info("checkDriveLimitation pointDt:{}", pointDt);
        //UTC0 转 UTC8
        //pointDt = DateTimeUtil.convertLocalTimeToUTC0(pointDt, -8 * 3600);
        LocalTime pointTime = LocalDateTime.parse(pointDt, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).toLocalTime();
        log.info("checkDriveLimitation pointTime:{}", pointTime);

        // 校验数据库储存的时间格式是否正确
        try {
            String[] limitTimeStrArray = carAlarmSwitch.getValue().split(";");
            log.info("checkDriveLimitation limitTimeStrArray:{}", JSON.toJSONString(limitTimeStrArray));
            for (String limitTimeStr : limitTimeStrArray) {
                String[] splitTime = limitTimeStr.split("-");
                LocalTime startTime = LocalTime.parse(splitTime[0], DateTimeFormatter.ofPattern("HH:mm"));
                LocalTime endTime = LocalTime.parse(splitTime[1], DateTimeFormatter.ofPattern("HH:mm"));

                // 修正endTime
                endTime = endTime.equals(LocalTime.MIDNIGHT) ? LocalTime.MAX : endTime.minusNanos(1L);

                // 校验坐标时间是否在限制时间段内
                if ((startTime.isAfter(endTime) && (!pointTime.isBefore(startTime) || !pointTime.isAfter(endTime))) ||
                        (startTime.isBefore(endTime) && (!pointTime.isBefore(startTime) && !pointTime.isAfter(endTime)))) {
                    log.info("产生受限驾驶报警,报警imei:{},报警时间段:{}~{}", position.getImei(), startTime, endTime);
                    if (!strContains101) {
                        alarms = alarms + ":" + AlarmTypeConstant.ALARM_TYPE_DRIVE_LIMITATION;
                    }
                    if (!listContains101) {
                        alarmDtoList.add(new AlarmDto(String.valueOf(AlarmTypeConstant.ALARM_TYPE_DRIVE_LIMITATION), ""));
                    }
                    return alarms;
                }
            }
        } catch (DateTimeParseException e) {
            log.error("受限检查时,carAlarmSwitch数据库获取的value时间格式错误，imei={},value={}", position.getImei(), carAlarmSwitch.getValue());
        }
        return alarms;
    }

    /**
     * 添加怠速中的标识到position
     * @param position
     */
    private void handleIdleExData(PositionDto position) {
        String alarmPos = RedisConstant.IDLE_ALARM_POS + "=" + BruneiTeamStatusTypeConstant.IDLE_ALARM;
        if (StringUtils.isBlank(position.getExData())){
            position.setExData(alarmPos);
        }else {
            position.setExData(position.getExData() + ";" + alarmPos);
        }
    }

    private List<AlarmDto> alarmExString2AlarmDto(String alarm) {
        List<AlarmDto> alarmDtoList = new ArrayList<>();
        if (StringUtils.isBlank(alarm)) {
            return alarmDtoList;
        }
        String[] pairs = alarm.split(":");
        for (String keyValue : pairs) {
            if (StringUtils.isBlank(keyValue)) {
                continue;
            }
            String[] kv = keyValue.split(",");
            if (kv.length >= 2) {
                alarmDtoList.add(new AlarmDto(kv[0], kv[1]));
            } else {
                alarmDtoList.add(new AlarmDto(kv[0], ""));
            }
        }
        return alarmDtoList;
    }

    private String alarmDto2AlarmExString(List<AlarmDto> alarmDtoList) {
        if (alarmDtoList == null || alarmDtoList.size() <= 0) {
            return "";
        }
        StringBuilder alarm = new StringBuilder();
        for (AlarmDto dto : alarmDtoList) {
            alarm.append(":").append(dto.getAlarmId());
            if (StringUtils.isNotBlank(dto.getAlarmValue())) {
                alarm.append(",").append(dto.getAlarmValue());
            }
        }
        return alarm.toString();
    }

    private void positionPushTwHandle(PositionDto prePosition, PositionDto position) {

        if (!positionRedisService.hitPushTwImeiList(position)) {
            log.debug("台湾车辆推送GPS，设备{}不在列表中", position.getImei());
            return;
        }

        //初次定位
        if (prePosition == null && position.getExDataMap() != null && position.getExDataMap().containsKey(LocationEumDef.Ext_Acc_Status)
                && LocationEumDef.Acc_On_Stop.toString().equals(position.getExDataMap().get(LocationEumDef.Ext_Acc_Status))) {
            //发送汽车发动期间的GPS定位信息
            mqProducer.sendPushTw(position, MqMsgIdConstant.MSG_ID_POSITION);
            return;
        }

        //非初次定位

        //ACC状态不存在
        if (prePosition == null || prePosition.getExDataMap() == null || prePosition.getExDataMap().get(LocationEumDef.Ext_Acc_Status) == null
                || position.getExDataMap() == null || position.getExDataMap().get(LocationEumDef.Ext_Acc_Status) == null) {
            log.debug("台湾车辆推送GPS，设备{}没有ACC状态", position.getImei());
            return;
        }
        //ACC 有变化
        if (!prePosition.getExDataMap().get(LocationEumDef.Ext_Acc_Status).equals(position.getExDataMap().get(LocationEumDef.Ext_Acc_Status))) {
            Integer accPre = Integer.parseInt(prePosition.getExDataMap().get(LocationEumDef.Ext_Acc_Status));
            Integer accNow = Integer.parseInt(position.getExDataMap().get(LocationEumDef.Ext_Acc_Status));
            //打火->熄火
            if (LocationEumDef.Acc_On_Stop.equals(accPre) && LocationEumDef.Ext_Acc_Off.equals(accNow)) {
                //发送熄火消息
                mqProducer.sendPushTw(position, MqMsgIdConstant.MSG_ID_ACC_OFF);
                return;
            }
            //熄火->打火
            if (LocationEumDef.Ext_Acc_Off.equals(accPre) && LocationEumDef.Acc_On_Stop.equals(accNow)) {
                //发送点火消息
                mqProducer.sendPushTw(position, MqMsgIdConstant.MSG_ID_ACC_ON);
            }
        } else {
            //ACC 无变化，且当前ACC打火状态
            if (LocationEumDef.Acc_On_Stop.toString().equals(position.getExDataMap().get(LocationEumDef.Ext_Acc_Status))) {
                //发送汽车发动期间的GPS定位信息
                mqProducer.sendPushTw(position, MqMsgIdConstant.MSG_ID_POSITION);
            }
        }

    }

    private static boolean isCarFenceAlarm(int alarmIdInt) {
        return alarmIdInt == AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_TYPE_DANGER_IN
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_SAFE_OUT;
    }

    private static boolean isAcAlarmOrDoorAlarm(int alarmIdInt) {
        return alarmIdInt == AlarmTypeConstant.ALARM_TYPE_AC_ON
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_AC_OFF
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE;
    }

    private boolean isAdsAndDsmAlarmId(Integer i){
        if (AlarmTypeConstant.ATTACH_ALARM_LIST.contains(i)){
            return true;
        }
        return false;
    }

    /**
     * 充电状态变更处理
     * @param position 点位
     */
    private void chargingStatusHandle(PositionDto position, CarInfoVo carInfoVo) {
        Map<String, String> exData = position.getExDataMap();
        if (Objects.isNull(exData)) {
            return;
        }
//        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        Terminal ter = carInfoVo.getTerminal();
        if (Objects.isNull(ter)) {
            return;
        }
        Integer machineTypeId = ter.getMachineTypeId();
        if (Objects.equals(machineTypeId, MachineTypeID.S711L)
                || Objects.equals(machineTypeId, MachineTypeID.S722L)) {
            if (exData.containsKey(LocationEumDef.EXT_CHARGING_STATUS)) {
                String chargingStatus = exData.get(LocationEumDef.EXT_CHARGING_STATUS);
                // 按不同充电状态进行统计
                Charging charging = ChargingFactory.chargingStatusHandle(chargingStatus);
                charging.chargingHandle(position);
            }
        }
    }
}
