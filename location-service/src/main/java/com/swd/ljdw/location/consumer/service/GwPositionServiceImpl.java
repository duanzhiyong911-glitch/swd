package com.swd.ljdw.location.consumer.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.swd.ljdw.api.helper.BluetoothHelper;
import com.swd.ljdw.commons.constant.BruneiTeamStatusTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.LabelConstant;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.MachineTypeConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.PositionRunStatusConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.location.config.ConsumerConfig;
import com.swd.ljdw.location.constant.consumer.EhcacheConstant;
import com.swd.ljdw.location.constant.consumer.PositionStatus;
import com.swd.ljdw.location.consumer.service.transfer.PositionTransferService;
import com.swd.ljdw.location.consumer.util.PositionUtil;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.comsumer.Terminal;
import com.swd.ljdw.location.entity.dto.comsumer.TerminalStatus;
import com.swd.ljdw.location.entity.dto.third.HeavyDutyConfig;
import com.swd.ljdw.location.entity.po.CarTravelStatisticsArchive;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import com.swd.ljdw.location.feign.dto.CarOilDto;
import com.swd.ljdw.location.service.LabelService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.fleet.CarTravelStatisticsArchiveService;
import com.swd.ljdw.location.service.mq.MQProducer;
import com.swd.ljdw.location.service.timeZones.AdaptiveTimeZonesServices;
import com.swd.ljdw.location.util.LogUtil;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.location.util.WeightCalculator;
import com.zzc.treecache.constants.UserConstant;
//import com.zzc.treecache.constants.UserConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

@Service("gwPositionService")
@Slf4j
public class GwPositionServiceImpl implements GwPositionService {

    @Autowired
    private PositionRedisService positionRedisService;
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private EhcacheService ehcacheService;
    @Autowired
	private List<PositionTransferService> positionTransferServiceList;
    @Autowired
    private ConsumerConfig consumerConfig;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private CarTravelStatisticsArchiveService carTravelStatisticsArchiveService;
    @Autowired
    private LabelService labelService;
    @Value("${consumer.brunei.admin.user.id:99907}")
    private Long bruneiAdminUserId;
    @Autowired
    private WeightCalculator weightCalculator;
    @Autowired
    private AdaptiveTimeZonesServices adaptiveTimeZonesServices;
    @Autowired
    private BluetoothHelper bluetoothHelper;

	/**
	 * 定位信息转换map
	 * 通过{@link GwPositionServiceImpl#postConstruct()}初始化
	 */
	private Map<Integer,PositionTransferService> positionTransferServiceMap;

    /**
     * 海外解析LBS定位和wifi定位的imei本地缓存
     */
    private LoadingCache<String, Set<String>> lbsAndWifiAbroadLocalCache;
    @Value("${consumer.lbs-and-wifi-abroad-local-cache-day:1}")
    private Integer lbsAndWifiAbroadLocalCacheDay;

	@PostConstruct
	private void postConstruct() {
        initPositionTransferServiceMap();
        initLbsAndWifiAbroadImeiSet();
    }

    private void initLbsAndWifiAbroadImeiSet() {
        log.info("初始化海外解析LBS定位和WIFI定位的IMEI本地缓存, 缓存过期时间：{}天", lbsAndWifiAbroadLocalCacheDay);
        lbsAndWifiAbroadLocalCache = CacheBuilder.newBuilder()
                // 设置缓存的最大容量，防止内存溢出
                .maximumSize(32)
                // 设置写入后 1天 过期
                .expireAfterWrite(lbsAndWifiAbroadLocalCacheDay, TimeUnit.DAYS)
                // 加载缓存的值
                .build(new CacheLoader<String, Set<String>>() {
                    @NotNull
                    @Override
                    public Set<String> load(@NotNull String key) {
                        return getLbsAndWifiAbroadImeiSet();
                    }
                });
    }

    /**
     * 是否是海外解析LBS定位的设备
     */
    @Override
    public boolean isLbsAndWifiAbroadImeiSet(String imei) {
        return getLbsAndWifiAbroadImeiSet().contains(imei);
    }

    /**
     * 获取海外解析LBS定位的imei集合
     */
    private Set<String> getLbsAndWifiAbroadImeiSet() {
        Set<String> lbsAbroadImeiSet = null;
        try {
            if (lbsAndWifiAbroadLocalCache != null) {
                lbsAbroadImeiSet = lbsAndWifiAbroadLocalCache.get(RedisConstant.LBS_AND_WIFI_ABROAD_IMEI_SET_KEY);
            }
        } catch (Exception e) {
            log.error("加载海外解析LBS定位的imei本地缓存失败", e);
        }

        //加载双保险
        if (CollectionUtil.isEmpty(lbsAbroadImeiSet)) {
            lbsAbroadImeiSet = redisService.getSet(RedisConstant.LBS_AND_WIFI_ABROAD_IMEI_SET_KEY);
            lbsAndWifiAbroadLocalCache.put(RedisConstant.LBS_AND_WIFI_ABROAD_IMEI_SET_KEY, lbsAbroadImeiSet);
            log.warn("加载海外解析LBS定位的imei本地缓存为空，从redis加载:{}", JSONUtil.toJsonStr(lbsAbroadImeiSet));
        }
        return lbsAbroadImeiSet;
    }


    private void initPositionTransferServiceMap() {
        if (CollectionUtils.isEmpty(positionTransferServiceList)) {
            positionTransferServiceMap = Collections.emptyMap();
            return;
        }

        Map<Integer,PositionTransferService> tempMap = new HashMap<>(positionTransferServiceList.size());
        for (PositionTransferService positionTransferService : positionTransferServiceList) {
            int supportPointType = positionTransferService.supportPointType();
            PositionTransferService usedPositionTransferService = tempMap.putIfAbsent(supportPointType, positionTransferService);
            if (Objects.nonNull(usedPositionTransferService)) {
                log.warn("定位类型{}转换存在不同转换处理：已使用{}，未使用{}", supportPointType, usedPositionTransferService, positionTransferService);
            }
        }
        positionTransferServiceMap = Collections.unmodifiableMap(tempMap);
    }

    @Override
    public void statusHandle(TerminalStatus terStatus) {
        Set<Integer> alarmSet = terStatus.getAlarmSet();
        Map<String, String> exDataMap = terStatus.getExDataMap();
        String status = terStatus.getStatus();
        if ((null == alarmSet || alarmSet.size() == 0) &&
                (null == exDataMap || exDataMap.size() == 0) &&
                CharSequenceUtil.isBlank(status)) {
            log.debug("无告警、传感、状态数据需要处理，原始数据【{}】", terStatus);
            return;
        }
        GwPosition position = new GwPosition();
        position.setImei(terStatus.getImei());
        position.setAlarmSet(terStatus.getAlarmSet());
        position.setExDataMap(terStatus.getExDataMap());
        position.setStatus(terStatus.getStatus());
        position.setTerStatusFlag(true);
        positionHandle(position);
    }

    @Override
    public void batchPositionHandle(List<GwPosition> positionList) {
        for (GwPosition position : positionList) {
            positionHandle(position);
        }
    }

    //同一设备,避免数据的并发处理产生异常
    @Override
    public void positionHandle(GwPosition position) {
        try {
            String imei = position.getImei();
            if (CharSequenceUtil.isBlank(imei)) {
                log.error("imei为空，数据{}", position);
                return;
            }
            CarInfoVo carInfoVo = loadCarInfoVo(imei);
            //处理当前数据
            positionHandleProcess(position, carInfoVo);
        } catch (Exception e) {
            log.error("positionHandle异常={}", e);
        }
    }

    private CarInfoVo loadCarInfoVo(String imei) {
        List<String> fields = Arrays.asList(RedisConstant.IDLE_ALARM,
                RedisConstant.CONTINUOUS_STATE,
                RedisConstant.CONTINUOUS_STATE_CHANGE_TIME,
                RedisConstant.REDIS_TER_ID,
                RedisConstant.CURRENT_MILEAGE_START_TIME,
                RedisConstant.IDLE_TIME,
                RedisConstant.REDIS_TER_LAST_POS,
                RedisConstant.REDIS_TER_TIMEZONE,
                RedisConstant.REDIS_TER_TYPE,
                RedisConstant.AUXILIARY_TANK_SWITCH,
                RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG,
                RedisConstant.REDIS_TER_ALARM);
        Map<String, String> hmget = redisService.hmget(RedisConstant.TERMINAL_IMEI_HEAD + imei, fields);
        String pos = redisService.get(RedisConstant.LOCATION_IMEI_POSITION + imei, RedisConstant.REDIS_TER_LOCATION_LAST_POS);
        CarInfoVo carInfoVo = new CarInfoVo();

        if (MapUtils.isEmpty(hmget)) {
            log.error("redis中无车辆信息，imei={}", imei);
            return carInfoVo;
        }

        carInfoVo.setIdleAlarm(hmget.get(RedisConstant.IDLE_ALARM));
        carInfoVo.setContinuousState(hmget.get(RedisConstant.CONTINUOUS_STATE));
        carInfoVo.setContinuousStateChangeTime(hmget.get(RedisConstant.CONTINUOUS_STATE_CHANGE_TIME));
        carInfoVo.setCarId(hmget.get(RedisConstant.REDIS_TER_ID));
        carInfoVo.setCurrentMileageStartTime(hmget.get(RedisConstant.CURRENT_MILEAGE_START_TIME));
        carInfoVo.setIdleTime(hmget.get(RedisConstant.IDLE_TIME));
        carInfoVo.setPos(pos);
        carInfoVo.setTimezone(hmget.get(RedisConstant.REDIS_TER_TIMEZONE));
        if (StringUtils.isNotBlank(hmget.get(RedisConstant.REDIS_TER_TYPE))){
            String[] typeArr = hmget.get(RedisConstant.REDIS_TER_TYPE).split(",");
            carInfoVo.setMachineTypeId(Integer.valueOf(typeArr[0]));
            carInfoVo.setWireless(Integer.valueOf(typeArr[1]).equals(1)? true : false);
        }
        carInfoVo.setAuxiliaryTankSwitch(hmget.get(RedisConstant.AUXILIARY_TANK_SWITCH));
        carInfoVo.setHeavyDutyConfig(hmget.get(RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG));
        carInfoVo.setAlarm(hmget.get(RedisConstant.REDIS_TER_ALARM));
        return carInfoVo;
    }

    @Override
    public void positionHandleProcess(GwPosition pos, CarInfoVo carInfoVo) {
        String imei = pos.getImei();

        GwPosition prePosition = positionRedisService.getPrePosition(pos.getImei());
		//字段值修正2024-07-10 08:07:45
        GwPosition position = positionFieldAdjust(prePosition, pos);
        //处理子标签状态
        labelService.processLabelStatus(position, carInfoVo);
        //处理车队状态
//        if (isIndiaFleetCar(imei) || isBruneiFleetCar(imei)) {
            bruneiTeamStatusCheckAndSet(position, carInfoVo);
//        }

        if (Objects.isNull(position)
            || !positionValidate(prePosition, position)) {
            return;
        }
        position = transferAndValidate(prePosition, position, carInfoVo);
        if (Objects.isNull(position)) {
            return;
        }
        //自适应时区设备处理
        adaptiveTimeZonesServices.adaptiveTimeZones(position, carInfoVo, prePosition);

        positionTimeCheck(prePosition, position, carInfoVo);
        //报警数据、模式数据、传感数据、位置数据
        //更新传感数据，增量更新前一个点的数据；非补传数据进行更新
        boolean exDataChangeFlag = positionExDataUpdate(prePosition, position, carInfoVo);
        //更新模式数据
        positionStatusUpdate(prePosition, position,carInfoVo);
        //补传数据不丢弃
        boolean discardFlag = positionDiscardCheck(prePosition, position, exDataChangeFlag, carInfoVo);
        if (discardFlag) {
            return;
        }
        calcStopTimeAndSignalMile(prePosition, position,carInfoVo);
        // 车队里程计算
//        if (isIndiaFleetCar(imei)) {
            fleetMileageSta(position, carInfoVo);
//        }
        //计算油量
        parseOilMessage(position,carInfoVo);
        //温度显示控制
        machineTemperatureHandle(prePosition, position);
        //湿度显示控制
        machineHumidityHandle(position,carInfoVo);
        // 载重计算
        machineLoadHandle(position,carInfoVo);

        position.setExData(PositionUtil.exDataMap2String(position.getExDataMap()));

        //终端报警+运算报警，发送alarm模块进行推送处理；围栏报警有围栏id扩展数据
        position.setAlarm(PositionUtil.alarmSet2String(position.getAlarmSet()));
        // todo 换缓存key
        //当前定位时间大于前一次定位时间，则更新最新定位
        if (!position.getOldDataFlag()) {
            positionRedisService.modifyLatestPosition(position);
        }
        log.info("发送告警判定数据，position：{}", JSON.toJSONString(position));
        //定位信息推送到告警进行告警判定
        mqProducer.sendOrder(RocketMQConstant.TOPIC_ALARM_DETERMINATION, JSON.toJSONString(position), pos.getImei());
    }

    /**
     * 是否是文莱车队设备
     *
     * @param imei imei
     * @return 是否是文莱车队设备
     */
    private boolean isBruneiFleetCar(String imei) {
        return getBruneiFleetImeiSet().contains(imei);
    }

    /**
     * 是否是印度车队设备
     *
     * @param imei imei
     * @return 是否是印度车队设备
     */
    private boolean isIndiaFleetCar(String imei) {
        return getIndiaFleetImeiSet().contains(imei);
    }

    private Set<String> getBruneiFleetImeiSet() {
        Set<String> bruneiFleetImeiSet = null;
        try {
             bruneiFleetImeiSet = (Set<String>)ehcacheService.get(RedisConstant.BRUNEI_FLEET_CAR_IMEI_LOCAL_CACHE_KEY);
        } catch (Exception e) {
            log.error("加载车队IMEI本地缓存失败", e);
        }

        //加载双保险
        if (CollectionUtil.isEmpty(bruneiFleetImeiSet)) {
            // todo 文莱项目放在旧服务运行，历史代码未迁移改造，待定
            bruneiFleetImeiSet = redisService.getSet(String.format("%s%s", UserConstant.CARIDS, bruneiAdminUserId));
            ehcacheService.put(RedisConstant.BRUNEI_FLEET_CAR_IMEI_LOCAL_CACHE_KEY, bruneiFleetImeiSet);
            log.warn("加载车队IMEI本地缓存为空，从redis加载:{}", JSONUtil.toJsonStr(bruneiFleetImeiSet));
        }
        return bruneiFleetImeiSet;
    }

    /**
     * 获取印度车队imei集合
     *
     * @return 车队imei集合
     */
    private Set<String> getIndiaFleetImeiSet() {
        Set<String> indiaFleetImeiSet = null;
        try {
            indiaFleetImeiSet = (Set<String>)ehcacheService.get(EhcacheConstant.ALL_CACHE, RedisConstant.FLEET_CAR_IMEI_CACHE_KEY);
        } catch (Exception e) {
            log.error("加载车队IMEI本地缓存失败", e);
        }

        //加载双保险
        if (CollectionUtil.isEmpty(indiaFleetImeiSet)) {
            indiaFleetImeiSet = redisService.getSet(RedisConstant.FLEET_CAR_IMEI_CACHE_KEY);
            ehcacheService.put(EhcacheConstant.ALL_CACHE, RedisConstant.FLEET_CAR_IMEI_CACHE_KEY, indiaFleetImeiSet);
            log.warn("加载车队IMEI本地缓存为空，从redis加载:{}", JSONUtil.toJsonStr(indiaFleetImeiSet));
        }
        return indiaFleetImeiSet;
    }
    
    /**
     * W18L 湿度显示控制
     * @param position
     */
    private void machineHumidityHandle(GwPosition position, CarInfoVo carInfoVo) {
        Integer machineTypeId = carInfoVo.getMachineTypeId();
        if (machineTypeId == null) {
            return;
        }
        if (!carInfoVo.getMachineTypeId().equals(MachineTypeID.W18LC)
                && !carInfoVo.getMachineTypeId().equals(MachineTypeID.W18L)
                && !carInfoVo.getMachineTypeId().equals(MachineTypeID.W18LE)
                && !carInfoVo.getMachineTypeId().equals(MachineTypeID.C2)
                && !carInfoVo.getMachineTypeId().equals(MachineTypeID.W21L)) {
            return;
        }
        String humidity = position.getExDataMap().get(PositionEumDef.EXT_HUMIDITY);
        if (StringUtils.isBlank(humidity)) {
            return;
        }
        // W18L的湿度为FF时，无效
        if (Integer.parseInt(humidity) == 65535) {
            position.getExDataMap().remove(PositionEumDef.EXT_HUMIDITY);
        }
    }

    /**
     * 车队里程统计
     * @param position
     */
    public void fleetMileageSta(GwPosition position,CarInfoVo carInfoVo) {
        if (position != null){
            if(position.getTerStatusFlag()){
                log.debug("此定位信息为状态事件复用的最新定位信息，无需更新设备相关状态{}", position);
                return;
            }
            if (position.getOldDataFlag() == null || !position.getOldDataFlag()){
                String statusType = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CONTINUOUS_STATE);
                //静止速度阈值
                Double carStaticValue = getCarStaticValue(carInfoVo);
                //超速
                if (position.getSpeed() > 120 || BruneiTeamStatusTypeConstant.SPEED_CAR.equals(statusType)){
                    // 设置当前行程里程和当前行程时间
                    setCurrentJourneyMileageAndDuration(position);
                    return;
                }

                //当速度大于静止速度阈值
                if (carStaticValue.compareTo(Double.valueOf(position.getSpeed())) < 0){
                    // 设置当前行程里程和当前行程时间
                    setCurrentJourneyMileageAndDuration(position);
                }
            }
        }
    }

    /**
     * 设置当前行程里程和当前行程时间
     * @param position
     */
    private void setCurrentJourneyMileageAndDuration(GwPosition position) {
        // 设置当前行程里程
        setCurrentJourneyMileage(position);
        // 设置当前行程启动时间
        setCurrentJourneyDuration(position);
    }

    /**
     * 设置当前行程里程
     * 当前行程：从最后停留点开始统计当前行程的里程
     * @param position
     */
    private void setCurrentJourneyMileage(GwPosition position) {
        // 获取当前行程里程
        String curMileageStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE);
        if (StringUtils.isNotBlank(curMileageStr)){
            Integer curMileage = Integer.valueOf(curMileageStr);
            Integer signalMile = Objects.isNull(position.getSignalMile()) ? 0 : position.getSignalMile();
            Integer all =  curMileage + signalMile;
            curMileageStr = String.valueOf(all);
            log.info("设备：{}，点里程：{}，设备当前里程：{}，相加后：{}", position.getImei(), position.getSignalMile(),curMileageStr,all);
        } else {
            log.info("设备：{}，点里程：{}", position.getImei(), position.getSignalMile());
            if (!Objects.isNull(position.getSignalMile())){
                curMileageStr = String.valueOf(position.getSignalMile());
            } else {
                curMileageStr = "0";
            }
        }
        // 设置当前行程里程
        redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE, curMileageStr);
        log.info("设备：{}，设置当前行程里程为：{}", position.getImei(), curMileageStr);
    }

    /**
     * 当前行程持续时间
     * 行程持续时间：最后停留点开始统计当前行程的行驶时间
     * @param position
     */
    private void setCurrentJourneyDuration(GwPosition position) {
        // 获取当前行程持续时间
        String curMileageStartTimeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE_START_TIME);
        if (StringUtils.isBlank(curMileageStartTimeStr) && !Objects.isNull(position.getLongTime())){
            curMileageStartTimeStr = String.valueOf(position.getLongTime());
            // 设置当前行程持续时间
            redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE_START_TIME,curMileageStartTimeStr);
            log.info("设备：{}，设置当前行程持续时间为：{}",position.getImei(), curMileageStartTimeStr);
        }
    }

    /**
     * 设置车队状态
     * @param position
     * @return
     */
    public void bruneiTeamStatusCheckAndSet(GwPosition position, CarInfoVo carInfoVo) {
        if (position != null){
            if(position.getTerStatusFlag()){
                log.debug("此定位信息为状态事件复用的最新定位信息，无需更新设备相关状态{}", position);
                return;
            }
            if (position.getOldDataFlag() == null || !position.getOldDataFlag()){
                boolean idleAlarmFlag = Objects.equals(BruneiTeamStatusTypeConstant.IDLE_ALARM, carInfoVo.getIdleAlarm());
                // 产生了怠速报警，acc关闭和运动后，将已怠速报警的key进行删除
                String accState = position.getExDataMap().get(PositionEumDef.Ext_Acc_Status);
                //静止速度阈值
                Double carStaticValue = getCarStaticValue(carInfoVo);
                log.debug("文莱车队速度状态imei{},{},速度{}",position.getImei(),carStaticValue,position.getSpeed());
                //speed有可能为null
                if (PositionEumDef.Ext_Acc_Off.toString().equals(accState) ||
                        carStaticValue.compareTo((double) (position.getSpeed() == null ? 0 : position.getSpeed())) < 0){

                    //acc关 或者速度大于静止速度阈值
                    if (idleAlarmFlag){
                        redisService.del(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.IDLE_ALARM);
                        //怠速拓展字段删除
                        String alarmPos = RedisConstant.IDLE_ALARM_POS + "=" + BruneiTeamStatusTypeConstant.IDLE_ALARM;
                        if (StringUtils.isNotBlank(position.getExData())){
                            position.setExData(position.getExData().replace(alarmPos,""));
                            position.setExData(position.getExData().replace(alarmPos + ";",""));
                        }
                    }
                }
                //超速
                if (position.getSpeed() > 120){
                    //超速，速度大于120km/h
                    checkAndSetStatus(position, BruneiTeamStatusTypeConstant.SPEED_CAR, carInfoVo);
                    // 设置当前行程里程和当前行程时间
//                    setCurrentJourneyMileageAndDuration(position);
                    return;
                }

                //当速度大于静止速度阈值
                if (position.getSpeed() > carStaticValue){
                    // 设置当前行程里程和当前行程时间
//                    setCurrentJourneyMileageAndDuration(position);
                    //运动
                    checkAndSetStatus(position, BruneiTeamStatusTypeConstant.RUN_CAR, carInfoVo);
                } else{
                    // 今日总启动时间：今日所有当前行程时间的总和
                    totalStartUpTime(position);
                    // 重置当前行程里程和当前行程时间
                    resetCurrentJourneyMileageAndDuration(position);
                    //判断是否是怠速
                    if (idleStatusCheck(position.getExDataMap(), position.getImei(), carInfoVo)){
                        return;
                    }
                    //静止
                    checkAndSetStatus(position, BruneiTeamStatusTypeConstant.STILLNESS_CAR, carInfoVo);
                }
            }
        }
    }

    //判断怠速,设置完怠速的redis，则返回true
    private boolean idleStatusCheck(Map<String, String> exDataMap, String imei, CarInfoVo carInfoVo){
        //redis是怠速状态，则就是怠速
        String imeiStatus = carInfoVo.getContinuousState();
        String accState = exDataMap.get(PositionEumDef.Ext_Acc_Status);
        //acc关
        if (PositionEumDef.Ext_Acc_Off.toString().equals(accState)){
            return false;
        }
        //怠速直接返回正确
        if (BruneiTeamStatusTypeConstant.IDLE_CAR.equals(imeiStatus)){
            return true;
        }
        if (BruneiTeamStatusTypeConstant.STILLNESS_CAR.equals(imeiStatus)){
            if (StringUtils.isNotBlank(accState) && !PositionEumDef.Ext_Acc_Off.equals(Integer.parseInt(accState))) {
                String utcNowTime = DateTimeUtil.getUTCNowTime();
                String stillnessTime = carInfoVo.getContinuousStateChangeTime();
                Date stillnessDateTime = DateTimeUtil.StringToDateTime(stillnessTime);
                Date utcDateTime = DateTimeUtil.StringToDateTime(utcNowTime);
                long continuousTimeSeconds = DateUtil.between(stillnessDateTime, utcDateTime, DateUnit.SECOND);
                //分钟
                String idleTime = carInfoVo.getIdleTime();
                if (StringUtils.isBlank(idleTime)){
                    idleTime = "3";
                }
                // 20240624 debug8035-修复车辆刚启动时的第一个点位报怠速报警的bug
                String prePositionJson = carInfoVo.getPos();
                String preAccState = null;
                if (StringUtils.isNotBlank(prePositionJson)) {
                    Map<String, String> preExDataMap = JSONUtil.toBean(prePositionJson, Position.class).getExDataMap();
                    if (preExDataMap != null) {
                        preAccState = preExDataMap.get(PositionEumDef.Ext_Acc_Status);
                    }
                }
                if (preAccState != null && preAccState.equals(PositionEumDef.Ext_Acc_Off.toString())) {
                    redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CONTINUOUS_STATE_CHANGE_TIME, DateTimeUtil.getUTCNowTime());
                    return false;
                }
                if (continuousTimeSeconds > Integer.parseInt(idleTime) * 60L) {
                    redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CONTINUOUS_STATE, BruneiTeamStatusTypeConstant.IDLE_CAR);
                    redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.CONTINUOUS_STATE_CHANGE_TIME, utcNowTime);
                    String carId = carInfoVo.getCarId();
                    recordContinuousChangeTime(imei, Long.valueOf(carId), stillnessDateTime, utcDateTime, BruneiTeamStatusTypeConstant.STILLNESS_CAR, continuousTimeSeconds);
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    /**
     * 重置当前行程里程和当前行程时间
     * @param position
     */
    private void resetCurrentJourneyMileageAndDuration(GwPosition position) {
        log.info("设备：{}，重置当前行程",position.getImei());
        // 删除当前行程里程
        redisService.del(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE);
        // 删除当前行程开始运动时间
        redisService.del(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE_START_TIME);
    }

    /**
     * 今日总启动时间：今日所有当前行程时间的总和
     */
    private void totalStartUpTime(GwPosition position) {
        String curMileageStartTimeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + position.getImei(), RedisConstant.CURRENT_MILEAGE_START_TIME);
        Long curStartTime = null;
        Long curEndTime = null;
        Long expirationTime = null;
        if (StringUtils.isNotBlank(curMileageStartTimeStr) && Objects.nonNull(position.getLongTime())) {
            curStartTime = Long.valueOf(curMileageStartTimeStr);
            curEndTime = position.getLongTime();
            Long curJourneyTime = curEndTime - curStartTime;
            // 缓存过期时间
            expirationTime = DateTimeUtil.getSecondsUntilUTCZero();
            String allStartTimeStr = redisService.get(RedisConstant.TODAY_ALL_START_TIME + position.getImei());
            if (StringUtils.isEmpty(allStartTimeStr)) {
                redisService.add(RedisConstant.TODAY_ALL_START_TIME + position.getImei(), String.valueOf(curJourneyTime),
                        Integer.valueOf(expirationTime.toString()));
                log.info("设备：{}，今日所有当前行程时间的总和：{}", position.getImei(), curJourneyTime);
            } else {
                Long allStartTime = Long.valueOf(allStartTimeStr);
                redisService.add(RedisConstant.TODAY_ALL_START_TIME + position.getImei(),
                        String.valueOf(allStartTime + curJourneyTime), Integer.valueOf(expirationTime.toString()));
                log.info("设备：{}，今日所有当前行程时间的总和累加，累加前：{}，累加后：{}", position.getImei(), allStartTime, allStartTimeStr);
            }
        }
    }

    /**
     * 设置状态变更时间和状态
     */
    public void checkAndSetStatus(GwPosition position, String targetStatus, CarInfoVo carInfoVo) {
        String imei = position.getImei();
        String hashId = RedisConstant.TERMINAL_IMEI_HEAD + imei;
        String originStatus = carInfoVo.getContinuousState();
        log.info("改变车队状态，imei={},originStatus={},targetStatus={}", imei, originStatus, targetStatus);
        if (!targetStatus.equals(originStatus)) {
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            // 如果原状态是运动、静止、怠速，则记录状态和持续时间
            if (Objects.equals(originStatus, BruneiTeamStatusTypeConstant.RUN_CAR)
                    || Objects.equals(originStatus, BruneiTeamStatusTypeConstant.IDLE_CAR)
                    || Objects.equals(originStatus, BruneiTeamStatusTypeConstant.STILLNESS_CAR)) {
                String continuousTime = carInfoVo.getContinuousStateChangeTime();
                String carId =carInfoVo.getCarId();
                if (StrUtil.isNotBlank(carId)) {
                    Date continuousDateTime = DateTimeUtil.StringToDateTime(continuousTime);
                    Date utcDateTime = DateTimeUtil.StringToDateTime(utcNowTime);
                    long continuousTimeSeconds = DateUtil.between(continuousDateTime, utcDateTime, DateUnit.SECOND);
                    recordContinuousChangeTime(imei, Long.valueOf(carId), continuousDateTime, utcDateTime, originStatus, continuousTimeSeconds);
                }
            }
            // 更新状态
            redisService.set(hashId, RedisConstant.CONTINUOUS_STATE, targetStatus);
            redisService.set(hashId, RedisConstant.CONTINUOUS_STATE_CHANGE_TIME, utcNowTime);
        }
    }

    /**
     * 记录车队行驶统计，运动、怠速、静止的持续时间
     */
    private void recordContinuousChangeTime(String imei, Long carId, Date startTime, Date endTime, String continuousState, Long continuousTimeSeconds) {
        CarTravelStatisticsArchive archive = new CarTravelStatisticsArchive();
        archive.setImei(imei);
        archive.setCarId(carId);
        archive.setStartTime(startTime);
        archive.setEndTime(endTime);
        if (Objects.equals(continuousState, BruneiTeamStatusTypeConstant.RUN_CAR)) {
            archive.setRunTime(continuousTimeSeconds);
        } else if (Objects.equals(continuousState, BruneiTeamStatusTypeConstant.IDLE_CAR)) {
            archive.setIdleTime(continuousTimeSeconds);
        } else if (Objects.equals(continuousState, BruneiTeamStatusTypeConstant.STILLNESS_CAR)) {
            archive.setStillnessTime(continuousTimeSeconds);
        }
        archive.setCreateTime(DateTimeUtil.getUTCDate());
        log.info("记录车队状态，imei={}，持续状态={}，持续时间={}", imei, continuousState, continuousTimeSeconds);
        //
        carTravelStatisticsArchiveService.save(archive);
//        mqProducerService.sendTerminalChangeStatusMsg(archive);
    }

    /**
     * 根据imei获取静止速度阈值，未在报警设置静止速度阈值，则默认是5
     * @param carInfoVo
     * @return
     */
    private Double getCarStaticValue(CarInfoVo carInfoVo){
        String carSwitchesString =carInfoVo.getAlarm(); //redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ALARM);

        List<CarAlarmSwitch> carAlarmSwitchList;
        if(StringUtils.isNotBlank(carSwitchesString)) {//初始化状态redis中没有值
            carAlarmSwitchList = JSONArray.parseArray(carSwitchesString, CarAlarmSwitch.class);
            if (CollectionUtils.isNotEmpty(carAlarmSwitchList)){
                //用户自定义值
                for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
                    if(MachineAlarmSwitch.CAR_STATIC_SPEED_VALVE.equals(carAlarmSwitch.getType())
                            && CharSequenceUtil.isNotEmpty(carAlarmSwitch.getValue())){
                        return Double.parseDouble(carAlarmSwitch.getValue());
                    }
                }
            }
        }
        //默认是是速度小于5，为静止
        return 5.0;
    }

    private GwPosition transferAndValidate(GwPosition prePosition, GwPosition pos, CarInfoVo carInfoVo) {
        GwPosition position = transfer(prePosition, pos,carInfoVo);

        // 删除R12L-C登录标识
        deleteLoginSign(position,carInfoVo);

        if (Objects.isNull(position)) {
            return null;
        }
        //首次定位可能出现0，0
        if (position.getLon() == 0
                || position.getLat() == 0) {
            log.warn("数据校验经纬度异常=【{}】", position);
            return null;
        }
        return position;
    }

    private void deleteLoginSign(GwPosition position,CarInfoVo carInfoVo) {
        if(!Objects.isNull(position)){
            Integer machineTypeId = carInfoVo.getMachineTypeId();
            if (!Objects.isNull(machineTypeId)){
                if (machineTypeId.equals(MachineTypeID.R12LC)){
                    // 登录标识
                    String loginSign = redisService.get(RedisConstant.LOGIN_SIGN_KEY, position.getImei());
                    // 判断是否是第一次登录上的第一个定位包，如果是则删除登录标记
                    if (CharSequenceUtil.isNotBlank(loginSign)){
                        log.info("删除登录标记imei：{}",position.getImei());
                        // 删除登录标识
                        redisService.del(RedisConstant.LOGIN_SIGN_KEY, position.getImei());
                    }
                }
            }
        }
    }

    private GwPosition positionFieldAdjust(GwPosition prePosition, GwPosition position){
		setDefaultValueForNull(position);

        //无GPS的状态数据，除报警数据、传感数据、模式数据，复用前一次追踪数据
		if(position.getTerStatusFlag()) {
			if(Objects.isNull(prePosition)) {
				log.warn("imei={},不处理无定位数据的状态更新，状态数据{}", position.getImei(), position);
				return null;
			}
			position = rebuildStatus(prePosition, position);
		}

		setDefaultValue(position);
        return position;
	}

	private GwPosition transfer(GwPosition prePosition, GwPosition position,CarInfoVo carInfoVo) {
		PositionTransferService positionTransferService = positionTransferServiceMap.get(position.getPointType());
		if (Objects.isNull(positionTransferService)) {
			log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }
		return positionTransferService.transfer(prePosition, position, carInfoVo);
	}

	/**
	 * 重新生成状态数据对象
	 * 复用上次定位信息
	 * @param prePosition 上次定位信息
	 * @param position 状态数据
	 * @return 新状态数据
	 */
	private GwPosition rebuildStatus(GwPosition prePosition, GwPosition position) {
        GwPosition posCopy = new GwPosition();
        BeanUtils.copyProperties(prePosition, posCopy);
        posCopy.setAlarmSet(position.getAlarmSet());
        posCopy.setExDataMap(position.getExDataMap());
        posCopy.setStatus(position.getStatus());
        posCopy.setAlarm("");
        posCopy.setExData("");
        posCopy.setTerStatusFlag(true);
        posCopy.setRemark("status");
		return posCopy;
	}

	/**
	 * 为null的属性设置默认值
	 * @param position 位置信息
	 */
	private void setDefaultValueForNull(GwPosition position) {
		if(Objects.isNull(position.getAltitude())) {
			position.setAltitude(0);
		}
		if(Objects.isNull(position.getStatus())) {
			position.setStatus("");
		}
		if(Objects.isNull(position.getRemark())) {
			position.setRemark("");
		}
		if(Objects.isNull(position.getPointType())) {
			position.setPointType(PositionEumDef.POINT_TYPE_UNKNOWN);
		}
		if(Objects.isNull(position.getAlarmSet())) {
			position.setAlarmSet(new HashSet<>(0));
		}
		if(Objects.isNull(position.getExDataMap())) {
			position.setExDataMap(new HashMap<>(0));
		}
		if(Objects.isNull(position.getTerStatusFlag())) {
			position.setTerStatusFlag(false);
        }
	}

	/**
	 * 为属性设置默认值
	 * @param position 位置信息
	 */
	private void setDefaultValue(GwPosition position) {
        position.setLongTime(DateTimeUtil.UTCStringToDateTime(position.getPointDt()).getTime());
        position.setOldDataFlag(false);//与最新数据比较
        position.setInvalidDelayFlag(false);//与当前时间比较
        position.setRemark("dt=" + DateTimeUtil.getUTCNowTime() + ";" + position.getRemark());
    }

    private boolean positionValidate(GwPosition prePosition, GwPosition position) {
        //长时间静止，更新状态
        if (position.getTerStatusFlag()) {
            return true;
        }
//        long currentTime = System.currentTimeMillis();
//        //时间有效性的校验，向后、向前偏移超出设定则丢弃
//		long intervalMin = (currentTime-position.getLongTime())/60000;
//		if(intervalMin > PositionEumDef.POSITION_BACK_OFFSET_MIN || intervalMin*-1 > PositionEumDef.POSITION_FORWORD_OFFSET_MIN ) {
//            log.warn("数据校验时间异常currentTime：{},intervalMin:{},position:【{}】", currentTime,intervalMin, position);
//            return false;
//        }
//        // 新设备才有此redis值，旧设备没有也不影响此需求
//        Date activeTime = terminalCacheService.getActiveTimeByImei(position.getImei());
//        if (Objects.nonNull(activeTime)) {
//            Long activeLongTime = activeTime.getTime();
//            if (activeLongTime - position.getLongTime() > PositionEumDef.FIRST_POSITION_DELAY_MIN * 60 * 1000) {
//                log.warn("丢弃补传激活前的数据【{}】", position);
//                return false;
//            }
//        }
        return true;
    }

    private void positionTimeCheck(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo) {
        if (prePosition == null) {
            return;
        }
        //当前定位时间小于前一次定位时间，补传数据
        Long intervalSec = (position.getLongTime() - prePosition.getLongTime()) / 1000;
        if (intervalSec < 0 && !MachineTypeID.adaptiveDevices.contains(carInfoVo.getMachineTypeId())) {
            position.setOldDataFlag(true);
        }
        //非旧数据定位，但延时较长进行标识
        Long intervalMin = (System.currentTimeMillis() - position.getLongTime()) / 60000;
        if (intervalMin > PositionEumDef.POSITION_BACK_OFFSET_30MIN) {
            position.setInvalidDelayFlag(true);
        }
    }

    private boolean positionExDataUpdate(GwPosition prePosition, GwPosition position,CarInfoVo carInfoVo) {
        if (position.getOldDataFlag() || prePosition == null) {
            return true;
        }
        String imei = position.getImei();
        boolean exDataChangeFlag = true;//默认数据有变化，跟之前数据不同
        // 新建一个Map，避免下面逻辑修改了缓存中上次定位信息的exData，导致数据丢失。
        // 例如：判定为exData没有更新，但后续没入库，导致缓存中的exData被删除部分需要复用的信息。
        Map<String, String> preExDataMap = new HashMap<>(prePosition.getExDataMap());
        if (preExDataMap != null && preExDataMap.size() > 0) {
            Map<String, String> map = position.getExDataMap();
            if (map != null && preExDataMap.size() == map.size()) {
                int i = 0;
                for (Entry<String, String> entry : map.entrySet()) {
                    if (entry.getValue().equals(preExDataMap.get(entry.getKey()))) {
                        //pre有相同的key value则所有值相同
                        i++;
                    }
                }
                if (i == map.size()) {
                    exDataChangeFlag = false;
                }
            }
            //更新传感数据，增量更新前一个点的数据
            preExDataMap.remove(PositionEumDef.Ext_UTCTime);
            //add on 20201016 温度不进行复用
            //add on 20210128 温度恢复复用，可能存在的问题：设备原本接了温感，后来撤掉温感，仍然显示温度；解决：可以用温度显示开关控制
            //preExDataMap.remove(PositionEumDef.Ext_Temperature);
            
            // 副油箱开光状态不复用
            preExDataMap.remove(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH);

            //超速报警状态不复用
            preExDataMap.remove(PositionEumDef.EXT_OVERSPEED_SWITCH);

            preExDataMap.remove(PositionEumDef.EXT_OVERSPEED_SWITCH_THRESHOLD);
            // 载重值不复用
            preExDataMap.remove(PositionEumDef.HEAVY_DUTY_VALUE);
            //打卡状态和打卡时间不复用
            preExDataMap.remove(PositionEumDef.Ext_PUNCH_IN_OUT_STATUS);
            preExDataMap.remove(PositionEumDef.Ext_PUNCH_IN_OUT_TIME);

            //怠速报警不复用
            preExDataMap.remove(RedisConstant.IDLE_ALARM_POS);

            //油电状态不复用
            preExDataMap.remove(PositionEumDef.EXT_OIL_ELECTRICITY_STATUS);

            // 卫星模组id不复用
            preExDataMap.remove(PositionEumDef.SATELLITE_MODULE_ID);

            //add on 20200929 by xuejun
           // Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
            if (carInfoVo.getWireless() || MachineTypeID.filterAccMachineIds.contains(carInfoVo.getMachineTypeId())) {
                preExDataMap.remove(PositionEumDef.Ext_Acc_Status);
                position.getExDataMap().remove(PositionEumDef.Ext_Acc_Status);
                terminalCacheService.deleteAccTime(position.getImei());
                log.debug("acc状态移除：{}", position.getImei());
            }

            //有线设备，电量不复用 (W20L有线设备复用）
            if (!carInfoVo.getWireless()&& !MachineTypeID.wiredDevicePowerPercent.contains(carInfoVo.getMachineTypeId())) {
                preExDataMap.remove(PositionEumDef.Ext_Power_Percent);
            }
            //卫星相关信息不复用
            if(Objects.equals(MachineTypeID.R12LC, carInfoVo.getMachineTypeId())){
                preExDataMap.remove(PositionEumDef.GPS_SATELLITE_AVG);
                preExDataMap.remove(PositionEumDef.BDS_SATELLITE_AVG);
                preExDataMap.remove(PositionEumDef.GLONASS_SATELLITE_AVG);
                preExDataMap.remove(PositionEumDef.GALILEO_SATELLITE_AVG);
                preExDataMap.remove(PositionEumDef.GMS_SIGNAL_LEVEL);
                preExDataMap.remove(PositionEumDef.GNSS_SATELLITE_CNT);
            }

            // 视频设备不复用信号强度
            if (MachineTypeID.VIDEO_MACHINE_TYPE_LIST.contains(carInfoVo.getMachineTypeId())) {
                preExDataMap.remove(PositionEumDef.GMS_SIGNAL_LEVEL);
            }

            Set<String> keySet = preExDataMap.keySet();
            // R12L-E 车门状态和AC状态共用一条信号线，不会同时存在
            if (Objects.equals(MachineTypeID.R12LE, carInfoVo.getMachineTypeId())
                && containsAnyExData(position, PositionEumDef.R12LE_CONFLICT_DATA_LIST)) {
                PositionEumDef.R12LE_CONFLICT_DATA_LIST.forEach(keySet::remove);
            }
            // S208 车门状态和AC状态有三条线，任意一条线有设置对应的信号便复用
            if (MachineTypeID.consumeSwitchSignalMachineIds.contains(carInfoVo.getMachineTypeId())) {
//                if (containsAnyExData(position, Collections.singletonList(PositionEumDef.EXT_DOOR))) {
//                    keySet.remove(PositionEumDef.EXT_DOOR);
//                }
//                if (containsAnyExData(position, Collections.singletonList(PositionEumDef.EXT_AC))) {
//                    keySet.remove(PositionEumDef.EXT_AC);
//                }
                String consumeSwitchSignal = terminalCacheService.getConsumeSwitchSignal(position.getImei());
                if (CharSequenceUtil.isBlank(consumeSwitchSignal) || !consumeSwitchSignal.contains(PositionEumDef.EXT_DOOR)) {
                    keySet.remove(PositionEumDef.EXT_DOOR);
                }
                if (CharSequenceUtil.isBlank(consumeSwitchSignal) || !consumeSwitchSignal.contains(PositionEumDef.EXT_AC)) {
                    keySet.remove(PositionEumDef.EXT_AC);
                }
            }

            /* 总里程复用,不同类型互相覆盖 */
            if(containsAnyExData(position, PositionEumDef.MILEAGE_KEY_LIST)) {
                PositionEumDef.MILEAGE_KEY_LIST.forEach(keySet::remove);
            }
            /* 累计里程复用,不同类型互相覆盖 */
            if (containsAnyExData(position, PositionEumDef.ACCUMULATED_MILEAGE_KEY_LIST)) {
                PositionEumDef.ACCUMULATED_MILEAGE_KEY_LIST.forEach(keySet::remove);
            }

            keySet.removeIf(key -> key.startsWith(PositionEumDef.EXT_ADAS_ALARM_ATTACH_ID)
                    || key.startsWith(PositionEumDef.EXT_ADAS_ALARM_IDENTITY)
                    || key.startsWith(PositionEumDef.EXT_DSM_ALARM_ATTACH_ID)
                    || key.startsWith(PositionEumDef.EXT_DSM_ALARM_IDENTITY)
                    || key.startsWith(PositionEumDef.EXT_BSD_ALARM_IDENTITY)
                    || key.startsWith(PositionEumDef.EXT_BSD_ALARM_ATTACH_ID)
                    || key.startsWith(PositionEumDef.EXT_VIDEO_ALARM_LOSS_SIGNAL)
                    || key.startsWith(PositionEumDef.EXT_VIDEO_ALARM_OCCLUDED_VIDEO)
                    || key.startsWith(PositionEumDef.EXT_VIDEO_ALARM_STORAGE_FAILURE)
                    || key.startsWith(PositionEumDef.EXT_MEMORY_STATUS1)
                    || key.startsWith(PositionEumDef.EXT_MEMORY_STATUS2)
            );

            if(MachineTypeID.G511 == carInfoVo.getMachineTypeId() || MachineTypeID.G611 == carInfoVo.getMachineTypeId()){
                keySet.removeIf(key -> key.startsWith(PositionEumDef.EXT_CHARGING_STATUS)
                        || key.startsWith(PositionEumDef.Ext_Power_Percent)
                );
            }

            Map<String, String> preExDataMapCopy = PositionUtil.exDataMapCopy(preExDataMap);
            preExDataMapCopy.putAll(position.getExDataMap());
            position.setExDataMap(preExDataMapCopy);
        }
        return exDataChangeFlag;
    }

    private boolean containsAnyExData(GwPosition position, List<String> exDataKeyList) {
        Map<String, String> exDataMap = position.getExDataMap();
        for (String key : exDataKeyList) {
            if (exDataMap.containsKey(key)) {
                return true;
            }
        }
        return false;
    }

    private void positionStatusUpdate(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo) {
        Set<Integer> statusSet = PositionUtil.statusString2Set(position.getStatus());
        String accState = position.getExDataMap().get(PositionEumDef.Ext_Acc_Status);
        //兼容旧网关数据格式，新版本未使用该字段
        position.setStatFlag("0");
//        if (CharSequenceUtil.isNotBlank(accState) && !PositionEumDef.Ext_Acc_Off.equals(Integer.parseInt(accState))) {
//            position.setStatFlag("1");
//            statusSet.add(PositionStatus.STATUS_ACCON);
//            if (Objects.nonNull(prePosition)) {
//                // ACC为开的情况，考虑原来的断油电状态
//                if (StringUtil.isNotBlank(prePosition.getStatus()) &&
//                        prePosition.getStatus().contains(PositionStatus.STATUS_CUT_OFF.toString())) {
//                    statusSet.add(PositionStatus.STATUS_CUT_OFF);
//                }
//            }
//        }
        // 获取设防撤防最终状态
        String realCondition = redisService.get(RedisConstant.STATUS_LOCK_KEY,position.getImei());
        if (CharSequenceUtil.isNotBlank(realCondition)){
            statusSet.add(Integer.valueOf(realCondition));
            redisService.del(RedisConstant.STATUS_LOCK_KEY,position.getImei());
        } else {
            // 上一个定位包不为空，且当前包不包含设防撤防状态，则复用上一个定位包的设防撤防状态
            if(Objects.nonNull(prePosition) &&
                    !statusSet.contains(PositionStatus.STATUS_LOCK) &&
                    !statusSet.contains(PositionStatus.STATUS_UNLOCK)){

                // 上一个定位包状态
                String preStatus = prePosition.getStatus();
                //Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
                // G612保留设防撤防状态
                if (CharSequenceUtil.isNotBlank(preStatus) &&
                        MachineTypeID.stateRetentionLists.contains(carInfoVo.getMachineTypeId()) &&
                        // 上一个定位包状态包含设防状态
                        preStatus.contains(String.valueOf(PositionStatus.STATUS_LOCK))) {

                    statusSet.add(PositionStatus.STATUS_LOCK);
                }
            }
        }
        position.setStatus(PositionUtil.statusSet2String(statusSet));
    }

    private boolean positionDiscardCheck(GwPosition prePosition, GwPosition position, Boolean exDataChangeFlag, CarInfoVo carInfoVo) {
        if (position.getOldDataFlag() || prePosition == null) {
            return false;
        }
        Integer machineTypeId = carInfoVo.getMachineTypeId();
        //S13相同定位数据不过滤 20201229
        if (MachineTypeID.S13 == machineTypeId
                || MachineTypeID.S706L == machineTypeId
                || MachineTypeID.S716L == machineTypeId
                || MachineTypeID.adaptiveDevices.contains(carInfoVo.getMachineTypeId())) {
            return false;
        }
        // W18L-C的蓝牙标签数据存在即更新
        if (MachineTypeID.W18LC == machineTypeId && position.getExDataMap().get(LabelConstant.EXT_POINT_DATE_BLUETOOTH) != null) {
            position.getExDataMap().remove(LabelConstant.EXT_POINT_DATE_BLUETOOTH);
            return false;
        }
        Set<Integer> alarmSet = position.getAlarmSet();
        boolean modelSameFlag = position.getStatus().equals(prePosition.getStatus());
        //状态包，传感数据、模式数据、报警数据；过滤掉这样的数据，无需做更新处理
        boolean statusSameFlag = !exDataChangeFlag && modelSameFlag && (null == alarmSet || alarmSet.size() == 0);
        if (position.getTerStatusFlag() && statusSameFlag) {
            log.warn("状态数据无更新imei={}，旧数据={}，新数据={}", position.getImei(), prePosition.getExDataMap(), new TreeMap<>(position.getExDataMap()));
            return true;
        }
        if (MachineTypeID.S101B == machineTypeId || MachineTypeID.S116B == machineTypeId) {
            return false;
        }
        //定位包，传感数据、模式数据、报警数据；经度、纬度
        boolean posSameFlag = position.getLat().equals(prePosition.getLat()) && position.getLon().equals(prePosition.getLon());
        if (!position.getTerStatusFlag() && statusSameFlag && posSameFlag) {
            log.warn("定位数据无更新imei={}，\n旧数据={}，\n新数据={}", position.getImei(), prePosition, position);
            return true;
        }
        return false;
    }

    private void calcStopTimeAndSignalMile(GwPosition prePosition, GwPosition position,CarInfoVo carInfoVo) {
        String imei = position.getImei();
        //无定位的状态数据，直接使用前一次定位数据
        if (position.getTerStatusFlag()) {
            position.setStopTime(0);
            position.setSignalMile(0);
            return;
        }
        //首次定位
        if (prePosition == null) {
            terminalCacheService.updateLatestStopTime(imei, position.getLongTime());
            position.setStopDt(DateTimeUtil.getUTCNowTime(position.getLongTime()));
            position.setRunStatus(PositionRunStatusConstant.fromCarStatus(null, setCarStatus(position)));
            position.setStopTime(0);
            position.setSignalMile(0);
            return;
        }
        //当前定位时间小于前一次定位时间的补传数据
        if (position.getOldDataFlag()) {
            position.setStopTime(-1);
            position.setSignalMile(-1);
            return;
        }

        Integer carStatus = setCarStatus(position);

        //一般正常数据
        Double distance = PositionUtil.getDistance(prePosition.getLon(), prePosition.getLat(), position.getLon(), position.getLat());//单位：米
        position.setStopTime(0);
        position.setSignalMile(distance.intValue());

//        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        int curSpeed = position.getSpeed();

        //以下逻辑主要更新静止时间

        //1.缓存不存在静止时间，直接更新
        Long lastStopTime = terminalCacheService.getLatestStopTime(imei);
        if (lastStopTime == null) {
            terminalCacheService.updateLatestStopTime(imei, position.getLongTime());
            position.setStopDt(DateTimeUtil.getUTCNowTime(position.getLongTime()));
            position.setRunStatus(PositionRunStatusConstant.fromCarStatus(prePosition.getRunStatus(), carStatus));
            return;
        }

        //2.S309 S309L型号特殊处理
        if (MachineTypeID.S309 == carInfoVo.getMachineTypeId() || MachineTypeID.S309L == carInfoVo.getMachineTypeId()) {
            calcStopTimeAndSignalMileForS309OrS309L(prePosition, position, carInfoVo, distance, lastStopTime);
            return;
        }

        //3.用户自定义静止阈值逻辑处理
        boolean result = calcStopTimeAndSignalMileForCustomStaticSpeed(prePosition, position, carInfoVo, distance, lastStopTime);
        //true:已处理，无需走下面的逻辑
        if (result) {
            return;
        }

        //4.用户没自定义静止阈值或者阈值不合法，进入平台通用规则
        if (curSpeed > consumerConfig.getStaticSpeedValve()) {
            calcStopTimeAndSignalMileForHighSpeed(prePosition, position, distance, lastStopTime);
        } else {
            //20210604，无线设备两次上报经纬度距离超过1KM，则重置静止时间
            if (carInfoVo.getWireless()) {
                calcStopTimeAndSignalMileForWireless(prePosition, position, distance, lastStopTime);
            } else {
                position.setRunStatus(PositionRunStatusConstant.STATIC);
            }
        }
    }

    private void calcStopTimeAndSignalMileForS309OrS309L(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo, Double distance, Long lastStopTime) {
        if (MachineTypeID.S309 != carInfoVo.getMachineTypeId() && MachineTypeID.S309L != carInfoVo.getMachineTypeId()) {
            return;
        }

        if ((position.getSpeed() > 0) ||
                (position.getSpeed() == 0 && new BigDecimal(distance).compareTo(new BigDecimal(consumerConfig.getWirelessStaticDistanceValve())) > 0)) {
            int stopTime = getStopTimeAndUpdateLatestStopTime(prePosition, position, lastStopTime);
            position.setStopTime(stopTime);
        } else {
            position.setRunStatus(PositionRunStatusConstant.STATIC);
        }
    }

    private void calcStopTimeAndSignalMileForWireless(GwPosition prePosition, GwPosition position, Double distance, Long lastStopTime) {
        if (new BigDecimal(distance).compareTo(new BigDecimal(consumerConfig.getWirelessStaticDistanceValve())) > 0) {
            int stopTime = getStopTimeAndUpdateLatestStopTime(prePosition, position, lastStopTime);
            position.setStopTime(stopTime);
        } else {
            position.setRunStatus(PositionRunStatusConstant.STATIC);
        }

    }

    /**
     * 用户自定义了静止阈值，根据静止阈值进行静止判断，返回值true：已处理；false：需继续下一步
     * @param prePosition
     * @param position
     * @param carInfoVo
     * @param distance
     * @param lastStopTime
     * @return
     */
    private boolean calcStopTimeAndSignalMileForCustomStaticSpeed(GwPosition prePosition, GwPosition position, CarInfoVo carInfoVo, Double distance, Long lastStopTime) {
        String imei = position.getImei();

        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        //单车总开关
        boolean carAlarmAllOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL).getIsOpen();
        if (!carAlarmAllOpen) {
            return false;
        }
        //设备没设置静止状态的自定义速度阈值or开关是关闭状态
        CarAlarmSwitch staticSwitch = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_STATIC_SPEED_VALVE);
        if (staticSwitch == null || !staticSwitch.getIsOpen() || CharSequenceUtil.isBlank(staticSwitch.getValue())) {
            return false;
        }
        Double staticSpeed = Double.parseDouble(staticSwitch.getValue());
        //阈值不合法
        if (staticSpeed > consumerConfig.getStaticSpeedValveMax() || staticSpeed < consumerConfig.getStaticSpeedValveMin()) {
            return false;
        }
        //当前速度小于阈值
        if (position.getSpeed() <= staticSpeed) {
            //无线设备还需结合距离来判断运动状态
            if (carInfoVo.getWireless()) {
                calcStopTimeAndSignalMileForWireless(prePosition, position, distance, lastStopTime);
                return true;
            }
            position.setRunStatus(PositionRunStatusConstant.STATIC);
            return true;
        }

        //当前速度大于阈值，判定为运动状态
        int stopTime = getStopTimeAndUpdateLatestStopTime(prePosition, position, lastStopTime);
        position.setStopTime(stopTime);

        return true;
    }

    private void calcStopTimeAndSignalMileForHighSpeed(GwPosition prePosition, GwPosition position , Double distance, Long lastStopTime) {
        if (position.getSpeed() <= consumerConfig.getStaticSpeedValve()) {
            return;
        }

        int stopTime = getStopTimeAndUpdateLatestStopTime(prePosition, position, lastStopTime);
        position.setStopTime(stopTime);
    }

    /**
     * 更新上次运动时间和相邻运动点间隔时长
     * @param prePosition  上次定位
     * @param position     当前定位
     * @param lastStopTime 上次运动时间
     */
    private int getStopTimeAndUpdateLatestStopTime(GwPosition prePosition, GwPosition position, Long lastStopTime) {
        long stopTime, latestStopTime;
        if (prePosition.getStopTime() == 0 || Objects.isNull(prePosition.getLongTime())) {
            stopTime = (position.getLongTime() - prePosition.getLongTime()) / 1000;
            latestStopTime = prePosition.getLongTime();
        } else {
            stopTime = (position.getLongTime() - lastStopTime) / 1000;
            latestStopTime = position.getLongTime();
        }
        terminalCacheService.updateLatestStopTime(position.getImei(), latestStopTime);
        position.setStopDt(DateTimeUtil.getUTCNowTime(latestStopTime));
        position.setRunStatus(PositionRunStatusConstant.RUN);
        return (int) stopTime;
    }

    /**
     * 设置车辆的运动状态
     */
    private Integer setCarStatus(GwPosition position) {
        Integer preCarStatus = terminalCacheService.getLatestCarStatus(position.getImei());
        if (Objects.isNull(position.getSpeed())) {
            // 没有速度的定位消息不修改
            return null;
        }
        Integer curCarStatus = judgeCarRunState(position);
        if (Objects.isNull(preCarStatus) || !Objects.equals(preCarStatus, curCarStatus)) {
            terminalCacheService.updateLatestCarStatus(position.getImei(), curCarStatus);
        }
        return curCarStatus;
    }

    /**
     * 根据速度判断车辆的运动状态：运动、静止
     */
    private Integer judgeCarRunState(GwPosition position) {
        
        Double staticSpeed = Double.valueOf(consumerConfig.getStaticSpeedValve()); //平台默认静止阈值

        String imei = position.getImei();

        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        //单车总开关
        boolean carAlarmAllOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL).getIsOpen();
        //设备没设置静止状态的自定义速度阈值or开关是关闭状态
        CarAlarmSwitch staticSwitch = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_STATIC_SPEED_VALVE);
        if (carAlarmAllOpen && staticSwitch != null && staticSwitch.getIsOpen() && StrUtil.isNotBlank(staticSwitch.getValue())) {
            
            double speed = Double.parseDouble(staticSwitch.getValue());
            boolean checkSpeedSetValid = CharSequenceUtil.isNotBlank(staticSwitch.getValue())
                    && (speed > consumerConfig.getStaticSpeedValveMin() && speed < consumerConfig.getStaticSpeedValveMax());
            if (checkSpeedSetValid) {
                staticSpeed = speed;
            }
        }

        return position.getSpeed() > staticSpeed ? 1 : 0;


    }


    private void parseOilMessage(GwPosition position,CarInfoVo carInfoVo) {
        String imei = position.getImei();

        // 如果有开启蓝牙油量模块，则不处理定位包中的油量数据
        if (MachineTypeID.BLUETOOTH_MACHINE_TYPE.contains(carInfoVo.getMachineTypeId())) {
            if (bluetoothHelper.isEnable(imei, BluetoothBizType.MAIN_FUEL_TANK)
                    || bluetoothHelper.isEnable(imei, BluetoothBizType.AUXILIARY_FUEL_TANK)) {
                position.getExDataMap().remove(PositionEumDef.Ext_Resistance);
                position.getExDataMap().remove(PositionEumDef.Ext_Resistance_EX);
                log.info("设备：{},当前使用的是蓝牙模块油量值,抹除定位包油量相关数据",imei);
                return;
            }
        }

        String resistance = position.getExDataMap().get(PositionEumDef.Ext_Resistance);
        String resistance_EX = position.getExDataMap().get(PositionEumDef.Ext_Resistance_EX);
        List<Integer> oilList = new ArrayList<>();
        CarOilDto carOil = terminalCacheService.getCarOilByGrade(imei, 0);
        if (CharSequenceUtil.isNotBlank(resistance)) {
            int res = Integer.parseInt(resistance);
            if (res != PositionEumDef.OIL_VALUE && res != PositionEumDef.OIL_VALUE_EX) {
                if (carOil != null) {
                    oilList = parseResistance(res, carOil);
                    if (oilList.size() == 2) {
                        position.getExDataMap().put(PositionEumDef.Ext_Oil_Volum, oilList.get(0) + "");
                        position.getExDataMap().put(PositionEumDef.Ext_Oil_Percent, oilList.get(1) + "");
                    } else {
                        log.error("解析油量出错 imei={}", position.getImei());
                    }
                } else {
                    log.warn("获取主油箱油量设置参数错误,imei={}", imei);
                }
            }
        }
        
        // 获取副油箱开关
        boolean auxiliaryTankSwitch = auxiliaryTankSwitch(imei);
        if (auxiliaryTankSwitch) {
            CarOilDto carOil_EX = terminalCacheService.getCarOilByGrade(imei, 1);
            if (CharSequenceUtil.isNotBlank(resistance_EX)) {
                int res = Integer.parseInt(resistance_EX);
                if (res != PositionEumDef.OIL_VALUE && res != PositionEumDef.OIL_VALUE_EX) {
                    if (carOil_EX != null) {
                        oilList = parseResistance(res, carOil_EX);
                        if (oilList.size() == 2) {
                            position.getExDataMap().put(PositionEumDef.Ext_Oil_Volum1, oilList.get(0) + "");
                            position.getExDataMap().put(PositionEumDef.Ext_Oil_Percent1, oilList.get(1) + "");
                        } else {
                            log.error("解析油量出错 imei={}", position.getImei());
                        }
                    } else {
                        log.warn("获取副油箱油量参数错误，imei={}", imei);
                    }
                }
            }
        }
        // 添加副油箱开关状态
        if (!auxiliaryTankSwitch && StringUtil.isNotBlank(resistance_EX)) {
            position.getExDataMap().put(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH, PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.toString());
            position.getExDataMap().put(PositionEumDef.Ext_Oil_Volum1, 0 + "");
            position.getExDataMap().put(PositionEumDef.Ext_Oil_Percent1, 0 + "");
            log.info("设备：{},副油箱关闭，设置默认值为0",imei);
        }
    }

    private List<Integer> parseResistance(int res, CarOilDto carOil) {
        BigDecimal oilBfb = new BigDecimal(0);
        BigDecimal oilV = new BigDecimal(0);
        List<Integer> oiList = new ArrayList<>();
        if (carOil != null && carOil.getMaxResistance() != carOil.getMinResistance()) {
            //满箱最大值计算方式
            // 电阻值占比 = （当前电阻值-最小电阻值）/ (满箱最大电阻值-最小电阻值) * 100
            oilBfb = new BigDecimal(res - carOil.getMinResistance())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(carOil.getMaxResistance() - carOil.getMinResistance()), 2, RoundingMode.HALF_UP);
            if (oilBfb.compareTo(BigDecimal.ZERO) >= 0) {
                oilBfb = BigDecimal.valueOf(Math.min(100, oilBfb.doubleValue()));
                // 电阻值占比 * 满油箱油量 / 100
                oilV = oilBfb.multiply(BigDecimal.valueOf(carOil.getFullCapacity())).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
        }
        oiList.add(oilV.intValue());
        oiList.add(oilBfb.intValue());
        return oiList;
    }


    private void machineTemperatureHandle(GwPosition prePosition, GwPosition position) {
        String imei = position.getImei();
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        //20210125 新增温度开关，true-要显示，false-不显示
        parseTemperatureSwitch(position, carAlarmSwitchMap);
    }

    private void parseTemperatureSwitch(GwPosition position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        //温度开关，值为true-要显示，没设置或者值为false-不显示
        CarAlarmSwitch temperatureOpenSwitch = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_TEMPERATURE);
        if (temperatureOpenSwitch == null || !temperatureOpenSwitch.getIsOpen()) {
            position.getExDataMap().remove(PositionEumDef.Ext_Temperature);
            position.getExDataMap().remove(PositionEumDef.Ext_Temperature1);
            position.getExDataMap().remove(PositionEumDef.Ext_Temperature2);
            position.getExDataMap().remove(PositionEumDef.Ext_Temperature3);
        }
    }
    /**
     * 获取副油箱开关状态
     * @param imei
     * @return
     */
    private boolean auxiliaryTankSwitch(String imei){
        String auxiliaryTankSwitch = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.AUXILIARY_TANK_SWITCH);
        if(StringUtil.isNotBlank(auxiliaryTankSwitch)){
            if(auxiliaryTankSwitch.equals(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString())){
                LogUtil.info("设备：{},副油箱开关已开，状态：{}",imei, PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString());
                return true;
            }
        }
        return false;
    }

    /**
     * 载重计算
     *
     * @param position
     */
    private void machineLoadHandle(GwPosition position, CarInfoVo carInfoVo) {
        String imei = position.getImei();

        // 如果有开启载重蓝牙模块，则不处理定位包中的载重数据
        if (MachineTypeConstant.BLUETOOTH_MACHINE_TYPE.contains(carInfoVo.getMachineTypeId())
                && bluetoothHelper.isEnable(imei, BluetoothBizType.HEAVY_DUTY)) {
            position.getExDataMap().remove(PositionEumDef.HEAVY_DUTY_VOLTAGE);
            return;
        }

        // 判断是否上传载重电流
        String heavyDutyVoltageStr = position.getExDataMap().get(PositionEumDef.HEAVY_DUTY_VOLTAGE);
        if (StringUtil.isBlank(heavyDutyVoltageStr)) {
            return;
        }

        // 判断开关
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        CarAlarmSwitch carAlarmSwitch = carAlarmSwitchMap.get(CarAlarmSwitchConstant.LOAD_MAIN_SWITCH);
        if (!carAlarmSwitch.getIsOpen()) {
            return;
        }
        // 判断是否配置标定参数
        String heavyDutyConfigStr = carInfoVo.getHeavyDutyConfig();

        if (StringUtil.isBlank(heavyDutyConfigStr)) {
            return;
        }

        // 校验配置信息
        HeavyDutyConfig config = JSON.parseObject(heavyDutyConfigStr, HeavyDutyConfig.class);
        Double heavyDutyVoltage = Double.valueOf(heavyDutyVoltageStr);
        Double heavyDutyValue = weightCalculator.calculateWeight(config.getHdVoltageOne(), config.getHeavyDutyOne()
                , config.getHdVoltageTwo(), config.getHeavyDutyTwo(), heavyDutyVoltage, imei);

        Map<String, String> exDataMap = position.getExDataMap();
        exDataMap.put(PositionEumDef.HEAVY_DUTY_VALUE, String.valueOf(heavyDutyValue));
    }
}
