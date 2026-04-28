package com.swd.ljdw.location.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.location.constant.tw.TwRmApiConstant;
import com.swd.ljdw.location.consumer.util.PositionUtil;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.pojo.openApi.TwRmRequestVo;
import com.swd.ljdw.location.entity.pojo.openApi.TwRmResponseVo;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.service.MapService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.TwRmLocationService;
import com.swd.ljdw.location.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class TwRmLocationServiceImpl implements TwRmLocationService {
    @Resource
    private CarService carService;

    @Resource
    private MapService mapService;

    @Resource
    private RedisService redisService;

    /**
     * 怠速开关本地缓存
     */
    private LoadingCache<String, Boolean> carImeiIdleOpenLocalCache;

    /**
     * 一路温度 摄氏度
     */
    public static final String EXT_TEMPERATURE = "t";
    public static final Integer SUCCESS = 1;
    /**
     * 熄火
     */
    public static final Integer TURN_OFF_ENGINE = 1;
    /**
     * 怠速
     */
    public static final Integer IDLE_SPEED = 2;
    /**
     * 行驶
     */
    public static final Integer RUNNING = 3;
    /**
     * 怠速显示开关
     */
    public static final Integer CAR_IDLE_SHOW_OPEN = 20;
    /**
     * 未知定位方式
     */
    public static final Integer UNKNOWN_POINT_TYPE = 0;

    /**
     * 补传状态
     */
    public static final Integer SUPPLEMENTARY_TRANSMISSION = 2;

    /**
     * 正常
     */
    public static final Integer NORMAL = 1;

    public static final String GPS_VENDOR = "REMOTRONICS";

    // 东八区时区
    private static final int TIME_ZONE_SECOND_UTC8 = 28800;

    @Override
    public void processLocation(Position position) {

        if (StringUtils.isBlank(position.getImei())) {
            return;
        }

        String imei = position.getImei();
        TwRmRequestVo requestVo = buildRequestParams(position);
        if (Objects.isNull(requestVo)) {
            return;
        }

        Map<String, List<TwRmRequestVo>> body = MapUtil.builder("data", Collections.singletonList(requestVo)).build();
        try {
            HttpResponse execute = HttpRequest
                    .post(TwRmApiConstant.REQUEST_URL)
                    .header("Authorization", TwRmApiConstant.REQUEST_TOKEN)
                    .body(JSON.toJSONString(body))
                    .execute();
            if (execute.isOk()) {
                TwRmResponseVo twRmResponseVo = JSON.parseObject(execute.body(), TwRmResponseVo.class);
                if (SUCCESS == twRmResponseVo.getStatus()) {
                    log.info("台湾锐猛 imei:{} 定位数据api推送成功 响应:{}", imei, twRmResponseVo.getMessage());
                }
            } else {
                String resp = execute.body();
                log.info("台湾锐猛 imei:{} 定位数据api推送异常 响应:{}", imei, resp);
            }
        } catch (Exception e) {
            log.info("台湾锐猛 imei:{} 定位数据api推送失败！！", imei, e);
        }
    }

    private TwRmRequestVo buildRequestParams(Position position) {

        CarDto car = carService.getByImei(position.getImei());
        if (Objects.isNull(car)) {
            log.info("台湾锐猛 imei:{},系统中未绑定车辆", position.getImei());
            return null;
        }
        // 拓展温度字段 逆向解析
        int temperature = 0;
        if (Objects.nonNull(position.getExData())) {
            Map<String, String> exDataMap = PositionUtil.exDataString2Map(position.getExData());
            temperature = exDataMap.containsKey(EXT_TEMPERATURE) ? Integer.parseInt(exDataMap.get(EXT_TEMPERATURE)) : 0;
        }
        // 温度数据为默认值直接返回null
        if (temperature == 0) {
            log.info("台湾锐猛 imei:{} 无温度数据不推送", position.getImei());
            return null;
        }
        String imei = position.getImei();
        // 获取车辆状态
        Integer carStatus = getTwRmCarState(imei, position);
        // 获取Car_IO状态
        Integer carIoState = getCarIoState(position);

        // 根据经纬度解析gps地址
        Double lon = position.getLon();
        Double lat = position.getLat();
        String address = mapService.getAddress(lon, lat,null);

        String pointDtUtc8 = DateTimeUtil.converUtC0ToLoaclTime(position.getPointDt(), TIME_ZONE_SECOND_UTC8);
        DateTime pointDate = DateUtil.parseDateTime(pointDtUtc8);
        String pureDate = DatePattern.PURE_DATE_FORMAT.format(pointDate);
        String pureTime = DatePattern.PURE_TIME_FORMAT.format(pointDate);
        return new TwRmRequestVo()
                .setDatE_YYYYMMDD(pureDate)
                .setTimE_HHMMSS(pureTime)
                .setCaR_NO(car.getCarNO())
                .setLatitude(position.getLat())
                .setLongitude(position.getLon())
                .setDirection(position.getDir())
                .setTempaturE_M(temperature)
                .setCaR_STATE(carStatus)
                .setCaR_IO(carIoState)
                .setSpeed(position.getSpeed())
                .setGpS_VENDOR(GPS_VENDOR)
                .setGpS_ADDRESS(address)
                .setTempaturE_F(null)
                .setTempaturE_E(null)
                .setSatellites(null)
                .setSpeeD_LIMIT(null)
                .setLatitudE_APP(null)
                .setLongitudE_APP(null);
    }

    /**
     * 获取车辆Io状态 車輛回傳註碼：1正常,2補傳
     *
     * @param position 定位数据
     * @return Io状态
     */
    private Integer getCarIoState(Position position) {
        // signalMile 为-1即为补传
        if (position.getSignalMile() == -1) {
            return SUPPLEMENTARY_TRANSMISSION;
        }
        return NORMAL;
    }

    /**
     * 获取台湾锐猛车辆状态
     *
     * @param imei 车辆IMEI
     * @return 车辆状态 1熄火,2怠速,3行駛
     */
    private Integer getTwRmCarState(String imei, Position position) {
        // 获取imei Acc、怠速、行驶状态
        Map<String, String> dataMap = getCarStateMapByImei(imei);
        String accChange = dataMap.get(RedisConstant.TIME_ACC_CHANGE);
        String stopTimeString = dataMap.get(RedisConstant.REDIS_TER_STOP);
        String isRun = dataMap.get(RedisConstant.REDIS_TER_RUN);
        Integer speed = position.getSpeed();
        Integer pointType = position.getPointType();

        // 静止时间
        long pointTime = getPointTime(position.getPointDt());
        long staticTime = StringUtil.isNotBlank(stopTimeString) ? Long.parseLong(stopTimeString) : pointTime;

        // 熄火=acc关
        if (StringUtils.isNotBlank(accChange) && accChange.contains(",")) {
            List<String> accChangeList = CharSequenceUtil.split(accChange, ",");
            int accStatus = Integer.parseInt(accChangeList.get(1));
            if (accStatus == 0) {
                return TURN_OFF_ENGINE;
            }

            // 通过Redis中的运动状态或定位包时间判断静止状态
            if (StringUtil.isEmpty(isRun) || "0".equals(isRun)) {
                speed = 0;
            }

            // 解析怠速状态
            // 怠速状态= 怠速开关开启 + acc状态开 + 定位状态不是未定位 + 超过3分钟保持一定的速度
            boolean idleOpen = getIdleOpen(imei);
            if (idleOpen && accStatus == 1 && speed == 0 && !UNKNOWN_POINT_TYPE.equals(pointType)) {
                Long time = DateTimeUtil.StringToNumber(accChangeList.get(0));
                long idleTime = time < staticTime ? staticTime : DateTimeUtil.StringToNumber(accChangeList.get(0));
                if (System.currentTimeMillis() - idleTime > 3 * 60 * 1000) {
                    return IDLE_SPEED;
                }
            }
        }

        return RUNNING;
    }

    private static long getPointTime(String pointDt) {
        Long pointTime = null;
        try {
            pointTime = Long.parseLong(pointDt);
        } catch (Exception e) {
            pointTime = convertToLong(pointDt);
        }
        return pointTime;
    }

    public static Long convertToLong(String time) {
        long pointTime;
        // 创建 SimpleDateFormat 并设置时区为 UTC
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            pointTime = sdf.parse(time).getTime();
        } catch (ParseException e) {
            return null;
        }
        return pointTime;
    }

    /**
     * 初始化台湾锐猛经销商车辆设备imei本地缓存
     */
    private void initCarImeiIdleOpenLocalCache() {

        carImeiIdleOpenLocalCache = CacheBuilder
                .newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build(new CacheLoader<String, Boolean>() {
                    @NotNull
                    @Override
                    public Boolean load(@NotNull String key) {
                        return getRedisCache(key);
                    }
                });
    }

    /**
     * 如果本地缓存get ke不存在时
     * 从Redis中加载数据进本地缓存
     *
     * @param imei 车辆imei
     * @return
     */
    public Boolean getRedisCache(String imei) {

        boolean idleOpen = false;
        // 获取车辆怠速开关
        String alarmSwitchStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM);
        if (StringUtil.isNotEmpty(alarmSwitchStr)) {
            List<CarAlarmSwitch> carAlarmSwitches = JSON.parseArray(alarmSwitchStr, CarAlarmSwitch.class);
            for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitches) {
                if (carAlarmSwitch.getType().equals(CAR_IDLE_SHOW_OPEN)) {
                    idleOpen = carAlarmSwitch.getIsOpen();
                }
            }
        }
        carImeiIdleOpenLocalCache.put(imei, idleOpen);
        return idleOpen;
    }

    /**
     * 获取怠速开关状态
     *
     * @param imei imei
     * @return 怠速开关状态
     */
    private boolean getIdleOpen(String imei) {
        // 懒加载初始化缓存
        if (Objects.isNull(carImeiIdleOpenLocalCache)) {
            synchronized (this) {
                if (Objects.isNull(carImeiIdleOpenLocalCache)) {
                    initCarImeiIdleOpenLocalCache();
                }
            }
        }

        boolean idleOpen = false;
        try {
            if (Objects.nonNull(carImeiIdleOpenLocalCache)) {
                idleOpen = carImeiIdleOpenLocalCache.get(imei);
            }
        } catch (Exception e) {
            log.error("台湾锐猛经销商 获取车辆怠速开关状态本地缓存失败", e);
        }
        return idleOpen;
    }

    /**
     * 从Redis获取车辆信息
     *
     * @param imei 车辆imei
     * @return 车辆信息Map
     */
    private Map<String, String> getCarStateMapByImei(String imei) {
        List<String> hashIds = Stream.of(imei).map(RedisUtil::getTerHashId).collect(Collectors.toList());
        List<String> fieldList = new ArrayList<>();
        // Acc
        fieldList.add(RedisConstant.TIME_ACC_CHANGE);
        fieldList.add(RedisConstant.REDIS_TER_STOP);
        // 运动状态
        fieldList.add(RedisConstant.REDIS_TER_RUN);
        Map<String, Map<String, String>> result = redisService.getByHashIdsSlave(hashIds, fieldList);
        return result.get(RedisUtil.getTerHashId(imei));
    }
}
