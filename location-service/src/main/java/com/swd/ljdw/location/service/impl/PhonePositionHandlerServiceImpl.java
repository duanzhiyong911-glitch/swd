package com.swd.ljdw.location.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.location.mileage.TodayMileageVo;
import com.swd.ljdw.api.pojo.location.phone.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.TrackPoint;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.convertor.PositionConvertor;
import com.swd.ljdw.location.entity.dto.position.Point;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.feign.service.DeviceService;
import com.swd.ljdw.location.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.service.PhonePositionHandlerService;
import com.swd.ljdw.location.util.ExDataUtil;
import com.swd.ljdw.location.util.MapUtils;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.*;

/**
 * The type Phone position handler service.
 *
 * @author icxx
 * @version 1.4
 * @since 2023 -06-28 14:24:11
 */
@Service
@Slf4j
public class PhonePositionHandlerServiceImpl implements PhonePositionHandlerService {

    /**
     * The PositionDto dao.
     */
    @Autowired
    private PositionTdengineDao positionDao;

    @Autowired
    private TdenginePositionServiceImpl tdenginePositionService;

    /**
     * The Calibrate service.
     */
    @Autowired
    private CalibrateService calibrateService;

    /**
     * The DeviceDto service.
     */
    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    /**
     * 类型，1：没有定位，2：移动，3：停留
     */
    private static final int ROUTE_TYPE_OFF_LINE = 1;
    /**
     * The constant ROUTE_TYPE_MOVE.
     */
    private static final int ROUTE_TYPE_MOVE = 2;
    /**
     * The constant ROUTE_TYPE_STOP.
     */
    private static final int ROUTE_TYPE_STOP = 3;
    /**
     * The constant MOVE_TO_MOVE.
     */
// status change 1：运动->运动 2：运动->静止 3：运动->离线 4 静止->静止 5 静止->运动 6 静止->离线
    private static final int MOVE_TO_MOVE = 1;
    /**
     * The constant MOVE_TO_STOP.
     */
    private static final int MOVE_TO_STOP = 2;
    /**
     * The constant MOVE_TO_OFF_LINE.
     */
    private static final int MOVE_TO_OFF_LINE = 3;
    /**
     * The constant STOP_TO_STOP.
     */
    private static final int STOP_TO_STOP = 4;
    /**
     * The constant STOP_TO_MOVE.
     */
    private static final int STOP_TO_MOVE = 5;
    /**
     * The constant STOP_TO_OFF_LINE.
     */
    private static final int STOP_TO_OFF_LINE = 6;
    /**
     * The constant OFF_LINE_TIME_LONG.
     */
//五分钟离线
    private static final long OFF_LINE_TIME_LONG = 5 * 60L;
    /**
     * The constant STOP_MIN_LONG.
     */
//五分钟停留
    private static final long STOP_MIN_LONG = 5 * 60L;
    /**
     * ios 信号是否有效阈值
     */
    private static final int IOS_SIGNAL_THRESHOLD = 60;
    /**
     * android 信号是否有效值，
     */
    private static final int ANDROID_SIGNAL_THRESHOLD = 60;


    private List<PositionDto> getPosition(Long deviceId, String startTime, String endTime) {
        Map<String, Object> queryMap = new HashMap<>();
        String imeiByDeviceId = deviceService.getImeiByDeviceId(deviceId);
        if (CharSequenceUtil.isBlank(imeiByDeviceId)) {
            return Collections.emptyList();
        }
        queryMap.put("imei", imeiByDeviceId);
        queryMap.put("startTime", startTime);
        queryMap.put("endTime", endTime);
        List<Position> byImeiAndTime = tdenginePositionService.getByImeiAndTime(queryMap);
        List<PositionDto> positionDtos = PositionConvertor.INSTANCE.toDtoList(byImeiAndTime);
        return positionDtos;
    }

    /**
     * 手机设备-行程记录（1.4.0）
     *
     * @param params the params
     * @return the phone route sta vo
     */
    @Override
    public PhoneRouteStaVO routeSta(@NonNull PhoneStaDTO params) {
        PhoneRouteStaVO phoneRouteStaVO = new PhoneRouteStaVO();
        //初始化
        phoneRouteStaVO.setMileage(0);
        phoneRouteStaVO.setDeviceId(params.getDeviceId());
        phoneRouteStaVO.setStepNumber(0);
        phoneRouteStaVO.setSceneType(params.getSceneType());
        phoneRouteStaVO.setStartTime(params.getStartTime());
        phoneRouteStaVO.setEndTime(params.getEndTime());
        phoneRouteStaVO.setStartTime(params.getStartTime());
        String imeiByDeviceId = deviceService.getImeiByDeviceId(params.getDeviceId());
        //获取点位信息
        List<PositionDto> positionList = getPosition(params.getDeviceId(), params.getStartTime(), params.getEndTime());
        int stepNumber = 0;
        if (isToday(params.getEndTime())) {
            String ter = String.format("%s.%s", RedisConstant.REDIS_TER_HASH_ID_HEAD, imeiByDeviceId);
            //设置定位状态
            HashOperations<String, String, String> stringObjectObjectHashOperations = redisTemplate.opsForHash();
            String stepNumberOnRedis = stringObjectObjectHashOperations.get(ter, RedisConstant.PHONE_POSITION_STEP_NUMBER);
            if (CharSequenceUtil.isNotBlank(stepNumberOnRedis)) {
                stepNumber = Integer.parseInt(stepNumberOnRedis);
            }
        } else {
            // 获取换成中的
            String exData = positionList.get(positionList.size() - 1).getExData();
            String stepNumberStr = ExDataUtil.getKeyValue(exData, "stepNumber");
            if (CharSequenceUtil.isNotBlank(stepNumberStr) && !"null".equals(stepNumberStr)) {
                stepNumber = Integer.parseInt(stepNumberStr);
            }
        }
        phoneRouteStaVO.setStepNumber(stepNumber);
        List<PhoneRouteVO> routes = new ArrayList<>();
        int size = positionList.size();
        int minLimit = 2;
        if (size < minLimit) {
            return phoneRouteStaVO;
        }
        if (isOffLine(params.getStartTime(), positionList.get(0).getPointDt())) {
            PhoneRouteVO beginOffLineVo = buildOffLineVO(params.getStartTime(), positionList.get(0).getPointDt());
            routes.add(beginOffLineVo);
        }
        //行程处理，分三种，没有定位（离线）、静止、运动
        positionRouteHandler(params, positionList, routes);
        //最后一个点
        PositionDto lastestPosition = positionList.get(size - 1);
        if (isOffLine(params.getEndTime(), lastestPosition.getPointDt())) {
            PhoneRouteVO beginOffLineVo = buildOffLineVO(lastestPosition.getPointDt(), params.getEndTime());
            routes.add(beginOffLineVo);
        }
        List<PhoneRouteVO> filterRoute = new ArrayList<>();
        int totalMileage = 0;


        //合并离线，统计总里程和步数
        for (PhoneRouteVO phoneRouteVO : routes) {
            phoneRouteVO.setPositions(null);
            long signMileage = phoneRouteVO.getMileage() == null ? 0L : phoneRouteVO.getMileage();
            if (ROUTE_TYPE_MOVE == phoneRouteVO.getType()) {
                totalMileage += signMileage;
                filterRoute.add(phoneRouteVO);
            } else if (ROUTE_TYPE_OFF_LINE == phoneRouteVO.getType()) {
                // 连续两个行程都是离线的，合并
                if (filterRoute.isEmpty()) {
                    filterRoute.add(phoneRouteVO);
                } else {
                    PhoneRouteVO filterLastItem = filterRoute.get(filterRoute.size() - 1);
                    if (ROUTE_TYPE_OFF_LINE == filterLastItem.getType()) {
                        filterLastItem.setEndTime(phoneRouteVO.getEndTime());
                    } else {
                        filterRoute.add(phoneRouteVO);
                    }
                }
            } else {
                filterRoute.add(phoneRouteVO);
            }
        }
        //倒序
        List<PhoneRouteVO> reverse = CollUtil.reverse(filterRoute);
        phoneRouteStaVO.setRoutes(reverse);
        phoneRouteStaVO.setMileage(totalMileage);
        return phoneRouteStaVO;
    }

    private boolean isToday(String endTime) {
        Date utcDate = DateTimeUtil.getUTCDate();
        String dataStr = DateUtil.formatDate(utcDate);
        return endTime.contains(dataStr);
    }

    /**
     * 手机设备-停留统计（1.4.0）
     *
     * @param params the params
     * @return the phone stop sta vo
     */
    @Override
    public PhoneStopStaVO stopSta(PhoneStaDTO params) {
        PhoneStopStaVO phoneStopStaVO = new PhoneStopStaVO();
        phoneStopStaVO.setDeviceId(params.getDeviceId());
        Long totalDuration = 0L;
        phoneStopStaVO.setSceneType(params.getSceneType());
        phoneStopStaVO.setStartTime(params.getStartTime());
        phoneStopStaVO.setEndTime(params.getEndTime());
        List<PositionDto> positionList = getPosition(params.getDeviceId(), params.getStartTime(), params.getEndTime());
        List<PhoneRouteVO> routes = new ArrayList<>();
        positionRouteHandler(params, positionList, routes);
        List<PhoneRouteVO> filterRoutes = new ArrayList<>();
        for (PhoneRouteVO route : routes) {
            route.setPositions(null);
            long duration = route.getDuration() == null ? 0L : route.getDuration();
            if (ROUTE_TYPE_STOP == route.getType()) {
                totalDuration += duration;
                filterRoutes.add(route);
            }
        }
        phoneStopStaVO.setDuration(totalDuration);
        filterRoutes.sort((o1, o2) -> o2.getDuration().compareTo(o1.getDuration()));
        List<PhoneRouteVO> subList;
        if (filterRoutes.size() > 5) {
            subList = filterRoutes.subList(0, 5);
        } else {
            subList = filterRoutes;
        }
        phoneStopStaVO.setRoute(subList);
        phoneStopStaVO.setDuration(totalDuration);
        return phoneStopStaVO;

    }

    /**
     * 手机设备-移动统计（1.4.0）
     *
     * @param params the params
     * @return the phone move sta vo
     */
    @Override
    public PhoneMoveStaVO moveSta(@NonNull PhoneStaDTO params) {
        PhoneMoveStaVO staVO = new PhoneMoveStaVO();
        staVO.setList(new ArrayList<>());
        staVO.setTotalMileage(0L);
        DateTime startTime = DateUtil.parse(params.getStartTime(), DatePattern.NORM_DATETIME_PATTERN);
        DateTime endTime = DateUtil.parse(params.getEndTime(), DatePattern.NORM_DATETIME_PATTERN);
        long startTimeLong = startTime.getTime();
        long endTimeLong = endTime.getTime();
        long interval = 24 * 60 * 60 * 1000L;
        Map<Long, PhoneDayMileage> dayMap = new HashMap<>();
        Map<Long, List<PositionDto>> positionListMap = new HashMap<>();
        List<Long> timeLong = new ArrayList<>();
        //初始化
        while (startTimeLong <= endTimeLong) {
            timeLong.add(startTimeLong);
            positionListMap.put(startTimeLong, new ArrayList<>());
            PhoneDayMileage dayMileage = new PhoneDayMileage();
            dayMap.put(startTimeLong, dayMileage);
            dayMileage.setStartTime(DateUtil.formatDateTime(new Date(startTimeLong)));
            startTimeLong = startTimeLong + interval;
            dayMileage.setEndTime(DateUtil.formatDateTime(new Date(startTimeLong)));
            dayMileage.setMileage(0L);
        }
        int size = timeLong.size();
        List<PositionDto> positionList = getPosition(params.getDeviceId(), params.getStartTime(), params.getEndTime());
        for (PositionDto position : positionList) {
            String pointDt = position.getPointDt();
            //跟开始时间相比，这里返回秒
            long between = between(params.getStartTime(), pointDt);
            int index = (int) between / (24 * 60 * 60);
            if (index < size) {
                Long aLong = timeLong.get(index);
                List<PositionDto> positions = positionListMap.get(aLong);
                positions.add(position);
            }
        }
        long totalMileage = 0L;
        for (Long aLong : timeLong) {
            List<PositionDto> positions = positionListMap.get(aLong);
            PhoneDayMileage dayMileage = dayMap.get(aLong);
            List<PhoneRouteVO> routes = new ArrayList<>();
            positionRouteHandler(params, positions, routes);
            long mileage = 0;
            for (PhoneRouteVO route : routes) {
                long signMileage = route.getMileage() == null ? 0L : route.getMileage();
                if (ROUTE_TYPE_MOVE == route.getType()) {
                    mileage = mileage + signMileage;
                }
            }
            totalMileage += mileage;
            dayMileage.setMileage(mileage);
            List<PhoneDayMileage> list = staVO.getList();
            list.add(dayMileage);
        }
        staVO.setTotalMileage(totalMileage);
        return staVO;
    }

    /**
     * 手机设备-数据总览（1.4.0）
     *
     * @param params the params
     * @return the phone data overview vo
     */
    @Override
    public PhoneDataOverviewVO dataOverview(PhoneStaDTO params) {
        PhoneDataOverviewVO phoneDataOverviewVO = new PhoneDataOverviewVO();
        //停留次数
        Integer stopCount = 0;
        //停留持续时间
        long stopDuration = 0;
        //总里程
        long mileage = 0L;
        //运动持续时间
        long runDuration = 0;
        //初始化
        phoneDataOverviewVO.setStartTime(params.getStartTime());
        phoneDataOverviewVO.setEndTime(params.getEndTime());
        phoneDataOverviewVO.setDeviceId(params.getDeviceId());
        phoneDataOverviewVO.setSceneType(params.getSceneType());
        phoneDataOverviewVO.setMileage(mileage);
        phoneDataOverviewVO.setAverageSpeed(0D);
        phoneDataOverviewVO.setStopCount(stopCount);
        phoneDataOverviewVO.setStopDuration(stopDuration);
        List<PositionDto> positionList = getPosition(params.getDeviceId(), params.getStartTime(), params.getEndTime());
        List<PhoneRouteVO> routes = new ArrayList<>();
        positionRouteHandler(params, positionList, routes);
        for (PhoneRouteVO route : routes) {
            long duration = route.getDuration() == null ? 0L : route.getDuration();
            long signMileage = route.getMileage() == null ? 0L : route.getMileage();
            if (ROUTE_TYPE_STOP == route.getType()) {
                stopCount++;
                stopDuration += duration;
            }
            if (ROUTE_TYPE_MOVE == route.getType()) {
                runDuration += duration;
                mileage += signMileage;
            }
        }
        double averageSpeed = 0D;
        if (runDuration > 0) {
            averageSpeed = (double) mileage / (double) runDuration * 3.6D;
        }
        phoneDataOverviewVO.setStartTime(params.getStartTime());
        phoneDataOverviewVO.setEndTime(params.getEndTime());
        phoneDataOverviewVO.setDeviceId(params.getDeviceId());
        phoneDataOverviewVO.setSceneType(params.getSceneType());
        phoneDataOverviewVO.setMileage(mileage);
        phoneDataOverviewVO.setAverageSpeed(averageSpeed);
        phoneDataOverviewVO.setStopCount(stopCount);
        phoneDataOverviewVO.setStopDuration(stopDuration);
        return phoneDataOverviewVO;
    }


    /**
     * 手机设备-轨迹回放（1.4.0）
     *
     * @param params 传入参数
     * @return list list
     */
    @Override
    public List<TrackPoint> replayTrack(@NonNull TrackParamDto params) {
        Long deviceId = params.getDeviceId();
        Integer sceneType = params.getSceneType();
        List<PhoneRouteVO> routes = new ArrayList<>();
        List<PositionDto> positionList = getPosition(params.getDeviceId(), params.getStartTime(), params.getEndTime());
        PhoneStaDTO dto = new PhoneStaDTO();
        dto.setDeviceId(params.getDeviceId());
        dto.setSceneType(params.getSceneType());
        dto.setStartTime(params.getStartTime());
        dto.setEndTime(params.getEndTime());
        dto.setMapType(params.getMapType());
        positionRouteHandler(dto, positionList, routes);
        List<TrackPoint> trackList = new ArrayList<>();
        //连续信号弱的点记录
        TrackPoint signalWeakBeginPos = null;
        TrackPoint signalWeakEndPos = null;
        boolean signalWeakFlag = false;
        for (PhoneRouteVO route : routes) {
            if (ROUTE_TYPE_STOP == route.getType()) {
                List<PositionDto> positions = route.getPositions();
                int size = positions.size();
                int index = size - 1;
                for (; index > 0; index--) {
                    PositionDto position = positions.get(index);
                    if (isStop(position) && isValidPositionByMove(position)) {
                        //记录最后一个点
                        TrackPoint phoneTrack = toPhoneTrack(deviceId, sceneType, position, params.getMapType());
                        phoneTrack.setIsStop(true);
                        int duration = route.getDuration() == null ? 0 : route.getDuration().intValue();
                        phoneTrack.setStopTime(duration);
                        Integer mileage = position.getMileage();
                        if (mileage == null) {
                            mileage = 0;
                        }
                        phoneTrack.setMileage((long) mileage);
//                        addTrackByFillDir(trackList, phoneTrack);
                        signalWeakBeginPos = phoneTrack;
                        break;
                    }
                }

                continue;
            }
            if (ROUTE_TYPE_MOVE == route.getType()) {
                List<PositionDto> positions = route.getPositions();
                for (PositionDto position : positions) {
                    TrackPoint phoneTrack = toPhoneTrack(deviceId, sceneType, position, params.getMapType());
                    //信号好，有效，不漂移的
                    if (isValidPositionByMove(position)) {
                        //这里新的点是有效的，针对上一段连续的信号查的点，使用百度轨迹修正
                        if (signalWeakFlag && signalWeakBeginPos != null && signalWeakEndPos != null) {
                            // signalWeakEndPos 还是偏移的，需要去下一个点就是当前的点
                            signalWeakEndPos = phoneTrack;
                            //调用百度api补全轨迹
                            getTrackByBaidu(signalWeakBeginPos, signalWeakEndPos, trackList, params.getMapType());
                            signalWeakBeginPos = null;
                            signalWeakEndPos = null;
                        }
                        //加入路线中
                        long mileage = position.getMileage() == null ? 0L : position.getMileage();
                        phoneTrack.setMileage(mileage);
                        addTrackByFillDir(trackList, phoneTrack);
                        //记录最后一个点
                        signalWeakBeginPos = phoneTrack;
                        //有效点，持续标记设置为false
                        signalWeakFlag = false;
                    } else {
                        //信号差，
                        if (signalWeakFlag && signalWeakBeginPos != null) {
                            //间隔
                            long between = between(phoneTrack.getPointDt(), signalWeakBeginPos.getPointDt());
                            // 大于十分钟，更新最后连续信号差的最后一个点
                            if (between > 10 * 50) {
                                signalWeakEndPos = phoneTrack;
                            }
                        }
                        //无有效点，持续标记设置为true
                        signalWeakFlag = true;
                    }
                }
                if (signalWeakFlag && signalWeakBeginPos != null && signalWeakEndPos != null) {
                    //调用百度api补全轨迹
                    getTrackByBaidu(signalWeakBeginPos, signalWeakEndPos, trackList, params.getMapType());
                }
                //重置信号若
                signalWeakBeginPos = null;
                signalWeakEndPos = null;
            }
            if (ROUTE_TYPE_OFF_LINE == route.getType()) {
                //重置信号若
                signalWeakBeginPos = null;
                signalWeakEndPos = null;
                signalWeakFlag = false;
            }

        }

        // todo remove
//        for (TrackPoint phoneTrack : trackList) {
//            phoneTrack.setLng(phoneTrack.getLonc());
//            phoneTrack.setLat(phoneTrack.getLatc());
//        }
        return trackList;
    }

    @Override
    public TodayMileageVo getTodayMileage(Long deviceId, Integer sceneType, String startTime, String endTime) {
        TodayMileageVo vo = new TodayMileageVo();
        Long todayMileage = 0L;
        vo.setTodayMileage(Math.toIntExact(todayMileage));
        List<PositionDto> positionList = getPosition(deviceId, startTime, endTime);
        PhoneStaDTO dto = new PhoneStaDTO();
        List<PhoneRouteVO> routes = new ArrayList<>();
        positionRouteHandler(dto, positionList, routes);
        for (PhoneRouteVO route : routes) {
            if (ROUTE_TYPE_MOVE == route.getType()) {
                Long mileage = route.getMileage();
                todayMileage += mileage;
            }
        }
        vo.setTodayMileage(Math.toIntExact(todayMileage));
        return vo;
    }

    private void addTrackByFillDir(List<TrackPoint> trackList, TrackPoint newPoint) {
        int size = trackList.size();
        if (size > 0) {
            //上个点计算角度
            TrackPoint lastPoint = trackList.get(size - 1);
            double bearing = MapUtils.bearing(lastPoint.getLon(), lastPoint.getLat(), newPoint.getLon(), newPoint.getLat());
            lastPoint.setDir((int) bearing);
            //计算距离
            double v = MapUtils.GetDistance(lastPoint.getLon(), lastPoint.getLat(), newPoint.getLon(), newPoint.getLat());
            DateTime prePointDt1 = DateUtil.parse(lastPoint.getPointDt(), DatePattern.NORM_DATETIME_PATTERN);
            DateTime pointDt1 = DateUtil.parse(newPoint.getPointDt(), DatePattern.NORM_DATETIME_PATTERN);
            long between = DateUtil.between(prePointDt1, pointDt1, DateUnit.SECOND);
            if (between > 0) {
                //计算速度
                double averageSpeed = v / between * 3.6D;
                newPoint.setSpeed((int) averageSpeed);
            }
        }
        trackList.add(newPoint);
    }

    /**
     * Gets track by baidu.
     *
     * @param beginPoint the begin point
     * @param endPoint   the end point
     * @param trackList  the track list
     * @param mapType    the map type
     */
    private void getTrackByBaidu(TrackPoint beginPoint, TrackPoint endPoint, List<TrackPoint> trackList, int mapType) {
        Integer pointType = beginPoint.getPointType();
        Double beginLon = beginPoint.getLon();
        Double beginLat = beginPoint.getLat();
        String beginPointDt = beginPoint.getPointDt();
        DateTime beginPointTime = DateUtil.parse(beginPointDt, DatePattern.NORM_DATETIME_PATTERN);
        long beginPointTimeLong = beginPointTime.getTime();
        Double endLon = endPoint.getLon();
        Double endLat = endPoint.getLat();
        String endPointDt = endPoint.getPointDt();
        DateTime endPointTime = DateUtil.parse(endPointDt, DatePattern.NORM_DATETIME_PATTERN);
        long endPointTimeLong = endPointTime.getTime();
        long between = endPointTimeLong - beginPointTimeLong;
        Long beginMileage = beginPoint.getMileage();
        String ak = "kSlbgnabCRnE0aCDgjLbC93kmPVkkZDs";
        String url = "https://api.map.baidu.com/direction/v2/transit?" +
                "origin=" + beginLat + "," + beginLon + "&destination=" + endLat + "," + endLon + "" +
                "&ak=" + ak +
                "&coord_type=wgs84&tactics_incity=5" +
                "&output=json" +
                "&page_size=1";
        //
        log.info("请求百度api获取线路，url为：" + url);
        String s = HttpUtil.get(url, 5000);
        JSONObject jsonObject = JSON.parseObject(s);
        int status = jsonObject.getIntValue("status");
        if (0 == status) {
            JSONObject result = jsonObject.getJSONObject("result");
            JSONArray routes = result.getJSONArray("routes");
            if (routes.size() < 1) {
                return;
            }
            JSONObject route = routes.getJSONObject(0);
            JSONArray steps = route.getJSONArray("steps");
            //时间和里程均分
            long interval = between / steps.size();
            String time = null;
            for (int i = 0; i < steps.size(); i++) {
                beginPointTimeLong += interval;
                long timeLong = beginPointTimeLong;
                if (timeLong >= endPointTimeLong) {
                    time = DateUtil.formatDateTime(new Date(endPointTimeLong));
                } else {
                    time = DateUtil.formatDateTime(new Date(timeLong));
                }
                JSONArray step = steps.getJSONArray(i);
                JSONObject stepObj = step.getJSONObject(0);
                String path = stepObj.getString("path");
                if (CharSequenceUtil.isNotBlank(path)) {
                    String[] split = path.split(";");
                    for (String item : split) {
                        //返回的是百度坐标
                        String[] lnglatArr = item.split(",");
                        String lonStr = lnglatArr[0];
                        String latStr = lnglatArr[1];
                        //坐标校正 百度->GPS
                        double bdLon = Double.parseDouble(lonStr);
                        double bdLat = Double.parseDouble(latStr);
                        Point point = new Point(bdLon, bdLat);
                        Point calibrate = calibrateService.calibrate(point, MapConstant.MAP_BAIDU, MapConstant.MAP_ORI);
                        TrackPoint track = new TrackPoint();
                        track.setMileage(0L);
                        track.setPointType(pointType);
                        track.setDataDt(time);
                        track.setStopTime(0);
                        track.setSpeed(0);
                        track.setMileage(0L);
                        track.setLon(calibrate.getX());
                        track.setLat(calibrate.getY());
                        setCalibrateToPhoneTrack(track, mapType);
                        track.setPointDt(time);
                        track.setMileage(beginMileage);
                        addTrackByFillDir(trackList, track);
                    }
                }
            }

        }
    }

    /**
     * Sets calibrate to phone track.
     *
     * @param track   the track
     * @param mapType the map type
     */
    private void setCalibrateToPhoneTrack(TrackPoint track, int mapType) {
        double lon = track.getLon();
        double lat = track.getLat();
        Point point = calibrateService.calibrateOffSet(lon, lat, mapType);
        track.setLatc(point.getY());
        track.setLonc(point.getX());
    }

    /**
     * To phone track phone track.
     *
     * @param deviceId  the device id
     * @param sceneType the scene type
     * @param position  the position
     * @param mapType   the map type
     * @return the phone track
     */
    private TrackPoint toPhoneTrack(Long deviceId, Integer sceneType, PositionDto position, int mapType) {
        TrackPoint trackPoint = new TrackPoint();
        BeanUtil.copyProperties(position, trackPoint);
        trackPoint.setDeviceId(deviceId);
        trackPoint.setSceneType(sceneType);
        Point point = calibrateService.calibrateOffSet(trackPoint.getLon(), trackPoint.getLat(), mapType);
        trackPoint.setLatc(point.getY());
        trackPoint.setLonc(point.getX());
        trackPoint.setDataDt(position.getPointDt());
        long mileage = position.getMileage() == null ? 0L : position.getMileage();
        trackPoint.setMileage(mileage);
        return trackPoint;
    }

    /**
     * 手机定位的行程统计，标记每段运行、停留和离线的信息。
     *
     * @param params       设备基础参数
     * @param positionList 列表
     * @param routes       行程
     */
    private void positionRouteHandler(@NonNull PhoneStaDTO params, @NonNull List<PositionDto> positionList,
                                      @NonNull List<PhoneRouteVO> routes) {
        int size = positionList.size();
        int minLimit = 2;
        if (size < minLimit) {
            return;
        }
        //用于计算里程用
        PositionDto[] mileageCalLastPosition = new PositionDto[1];
        //临时的行程点，临时标记一段行程的开始和结束情况
        PhoneRouteVO tmpRouteVo = new PhoneRouteVO();
        tmpRouteVo.setMapType(params.getMapType());
        for (int i = 0; i < size; i++) {
            if (i == 0) {
                PositionDto firstPosition = positionList.get(0);
                tmpRouteVo.setDeviceId(params.getDeviceId());
                tmpRouteVo.setSceneType(params.getSceneType());
                tmpRouteVo.setMapType(params.getMapType());
                if (isStop(firstPosition)) {
                    tmpRouteVo.setType(ROUTE_TYPE_STOP);
                } else {
                    tmpRouteVo.setType(ROUTE_TYPE_MOVE);
                    //添加点位信息
                    addPositionToRouteVO(tmpRouteVo, firstPosition);
                }
                tmpRouteVo.setStartLon(firstPosition.getLon());
                tmpRouteVo.setStartLat(firstPosition.getLat());
                tmpRouteVo.setStartTime(firstPosition.getPointDt());
                setCalibrateStart(tmpRouteVo);
                continue;
            }
            //状态切换时，拷贝当前VO，加入到list里，并且置空
            PositionDto prePosition = positionList.get(i - 1);

            PositionDto position = positionList.get(i);
            //状态处理
            positionStatusHandler(routes, tmpRouteVo, prePosition, position, mileageCalLastPosition);
        }
        //已经遍历完成了，状态不变，需要添加到行程上
        if (CharSequenceUtil.isNotBlank(tmpRouteVo.getEndTime())) {
            PhoneRouteVO clone = ObjectUtil.clone(tmpRouteVo);
            long duration = between(clone.getStartTime(), clone.getEndTime());
            clone.setDuration(duration);
            routes.add(clone);
        }
        int endSize = routes.size();
        if (endSize < 2) {
            return;
        }
        List<PhoneRouteVO> newRoutes = new ArrayList<>();
        PhoneRouteVO lastRouteVO = null;
        //合并相同的行程
        for (int i = 0; i < endSize; i++) {
            if (i == 0) {
                lastRouteVO = routes.get(0);
                PhoneRouteVO nextRouteVO = routes.get(1);
                //添加第一个点
                if (!lastRouteVO.getType().equals(nextRouteVO.getType())) {
                    newRoutes.add(lastRouteVO);
                }
                continue;
            }
            PhoneRouteVO phoneRouteVO = routes.get(i);
            //类型一样，合并
            if (lastRouteVO.getType().equals(phoneRouteVO.getType())) {
                Long lastDuration = lastRouteVO.getDuration() == null ? 0L : lastRouteVO.getDuration();
                Long lastMileage = lastRouteVO.getMileage() == null ? 0L : lastRouteVO.getDuration();
                Long duration = phoneRouteVO.getDuration() == null ? 0L : phoneRouteVO.getDuration();
                Long mileage = phoneRouteVO.getMileage() == null ? 0L : phoneRouteVO.getDuration();
                phoneRouteVO.setMileage(lastMileage + duration);
                phoneRouteVO.setDuration(lastDuration + mileage);
                phoneRouteVO.setStartLat(lastRouteVO.getStartLat());
                phoneRouteVO.setStartLon(lastRouteVO.getStartLon());
                phoneRouteVO.setStartLatC(lastRouteVO.getStartLatC());
                phoneRouteVO.setStartLonC(lastRouteVO.getStartLonC());
                phoneRouteVO.setStartTime(lastRouteVO.getStartTime());
                List<PositionDto> lastPositions = lastRouteVO.getPositions();
                if (ROUTE_TYPE_OFF_LINE != lastRouteVO.getType()) {
                    List<PositionDto> positions = phoneRouteVO.getPositions();
                    lastPositions.addAll(positions);
                }


                phoneRouteVO.setPositions(lastPositions);
            }
            lastRouteVO = phoneRouteVO;
            newRoutes.add(phoneRouteVO);
        }
        //重新设置返回点
        routes.clear();
        routes.addAll(newRoutes);
    }

    /**
     * 位置状态处理
     *
     * @param routes                 行程线路，返回值
     * @param tmpRouteVo             临时行程点
     * @param prePosition            上一个点
     * @param position               当前处理点
     * @param mileageCalLastPosition the mileage cal last position
     */
    private void positionStatusHandler(List<PhoneRouteVO> routes, PhoneRouteVO tmpRouteVo,
                                       PositionDto prePosition, PositionDto position, PositionDto[] mileageCalLastPosition) {
        //是否已经离线
        boolean offLine = isOffLine(prePosition.getPointDt(), position.getPointDt());
        //运动 ->运动
        if (isRun(prePosition) && isRun(position) && !offLine) {
            setTmpRouteVo(tmpRouteVo, prePosition, position, MOVE_TO_MOVE, routes, mileageCalLastPosition);
        }
        //运动 ->停留
        if (isRun(prePosition) && isStop(position) && !offLine) {
            setTmpRouteVo(tmpRouteVo, prePosition, position, MOVE_TO_STOP, routes, mileageCalLastPosition);
        }
        //运动 ->离线
        if (isRun(prePosition) && offLine) {
            setTmpRouteVo(tmpRouteVo, prePosition, position, MOVE_TO_OFF_LINE, routes, mileageCalLastPosition);
        }
        //停留 ->运动
        if (isStop(prePosition) && isRun(position) && !offLine) {
            setTmpRouteVo(tmpRouteVo, prePosition, position, STOP_TO_MOVE, routes, mileageCalLastPosition);
        }
        //停留 ->停留
        if (isStop(prePosition) && isStop(position) && !offLine) {
            setTmpRouteVo(tmpRouteVo, prePosition, position, STOP_TO_STOP, routes, mileageCalLastPosition);
        }
        //停留 ->离线
        if (isStop(prePosition) && offLine) {
            setTmpRouteVo(tmpRouteVo, prePosition, position, STOP_TO_OFF_LINE, routes, mileageCalLastPosition);
        }
    }

    /**
     * 设置临时的行程vo
     * change ：1：运动->运动 2：运动->静止 3：运动->离线 4 静止->静止 5 静止->运动 6 静止->离线
     *
     * @param tmpRouteVo             临时点
     * @param prePosition            上一个位置点
     * @param position               最新位置点
     * @param change                 the change
     * @param routes                 the routes
     * @param mileageCalLastPosition the mileage cal last position
     */
    private void setTmpRouteVo(PhoneRouteVO tmpRouteVo, PositionDto prePosition, PositionDto position, int change,
                               List<PhoneRouteVO> routes, PositionDto[] mileageCalLastPosition) {
        switch (change) {
            case MOVE_TO_MOVE: {
                tmpRouteVo.setEndTime(position.getPointDt());
                tmpRouteVo.setEndLon(position.getLon());
                tmpRouteVo.setEndLat(position.getLat());
                //加上坐标校正
                setCalibrateEnd(tmpRouteVo);
                if (mileageCalLastPosition[0] == null && isValidPositionByMove(prePosition)) {
                    mileageCalLastPosition[0] = prePosition;
                }
                //1、上一个有效点不为空，2、当前点有效，3、扩展属性中token一致
                if (mileageCalLastPosition[0] != null && isValidPositionByMove(position) && exDataTokenSame(mileageCalLastPosition[0], position)) {
                    //计算里程
                    Long mileage = tmpRouteVo.getMileage();
                    if (mileage == null) {
                        mileage = 0L;
                    }
                    Long distance = getDistance(mileageCalLastPosition[0], position);
                    mileage = mileage + distance;
                    //设置单词里程和总里程
                    position.setSignalMile(Math.toIntExact(distance));
                    position.setMileage(Math.toIntExact(mileage));
                    tmpRouteVo.setMileage(mileage);
                    //更新计算里程的positon
                    mileageCalLastPosition[0] = position;
                }
                //添加点位信息
                addPositionToRouteVO(tmpRouteVo, position);
                break;
            }

            case MOVE_TO_STOP: {
                tmpRouteVo.setEndTime(position.getPointDt());
                tmpRouteVo.setEndLon(position.getLon());
                tmpRouteVo.setEndLat(position.getLat());
                //加上坐标校正
                setCalibrateEnd(tmpRouteVo);
                //计算里程
                Long mileage = tmpRouteVo.getMileage();
                if (mileage == null) {
                    mileage = 0L;
                }
                //上一个有效点不为空并且扩展属性中token一致
                if (mileageCalLastPosition[0] != null && exDataTokenSame(mileageCalLastPosition[0], position)) {
                    Long distance = getDistance(mileageCalLastPosition[0], position);
                    mileage = mileage + distance;
                    //设置单词里程和总里程
                    position.setSignalMile(Math.toIntExact(distance));
                    position.setMileage(Math.toIntExact(mileage));
                    tmpRouteVo.setMileage(mileage);
                }
                PhoneRouteVO clone = ObjectUtil.clone(tmpRouteVo);
                long duration = between(clone.getStartTime(), clone.getEndTime());
                clone.setDuration(duration);
                routes.add(clone);
                //重置临时行程点
                resetRouteByBegin(tmpRouteVo, position);
                //添加点位信息
                addPositionToRouteVO(tmpRouteVo, position);
                //更新计算里程的position
                mileageCalLastPosition[0] = null;
                break;
            }
            case MOVE_TO_OFF_LINE: {
                //如果临时行程点有结束时间，状态结束
                if (CharSequenceUtil.isNotBlank(tmpRouteVo.getEndTime())) {
                    //添加点位信息
                    addPositionToRouteVO(tmpRouteVo, position);
                    PhoneRouteVO clone = ObjectUtil.clone(tmpRouteVo);
                    long duration = between(clone.getStartTime(), clone.getEndTime());
                    clone.setDuration(duration);
                    routes.add(clone);
                }
                //因为是离线，需要直接加入一条行程，状态为 ”没有新定位“
                routes.add(buildOffLineVO(prePosition.getPointDt(), position.getPointDt()));
                //重置临时行程点
                resetRouteByBegin(tmpRouteVo, position);
                //更新计算里程的position
                mileageCalLastPosition[0] = null;
                break;
            }
            case STOP_TO_STOP: {
                tmpRouteVo.setEndTime(position.getPointDt());
                tmpRouteVo.setEndLon(position.getLon());
                tmpRouteVo.setEndLat(position.getLat());
                //加上坐标校正
                setCalibrateEnd(tmpRouteVo);
                //添加点位信息
                addPositionToRouteVO(tmpRouteVo, position);
                break;
            }
            case STOP_TO_MOVE: {
                tmpRouteVo.setEndTime(position.getPointDt());
                tmpRouteVo.setEndLon(position.getLon());
                tmpRouteVo.setEndLat(position.getLat());
                //加上坐标校正
                setCalibrateEnd(tmpRouteVo);
                PhoneRouteVO clone = ObjectUtil.clone(tmpRouteVo);
                long duration = between(clone.getStartTime(), clone.getEndTime());
                clone.setDuration(duration);
                routes.add(clone);
                //重置临时行程点
                resetRouteByBegin(tmpRouteVo, position);
                //添加第一个点
                addPositionToRouteVO(tmpRouteVo, position);
                break;
            }
            case STOP_TO_OFF_LINE: {
                //如果临时行程点有结束时间，状态结束
                if (CharSequenceUtil.isNotBlank(tmpRouteVo.getEndTime())) {
                    //添加点位信息
                    addPositionToRouteVO(tmpRouteVo, position);
                    PhoneRouteVO clone = ObjectUtil.clone(tmpRouteVo);
                    long duration = between(clone.getStartTime(), clone.getEndTime());
                    clone.setDuration(duration);
                    routes.add(clone);
                }
                //因为是离线，需要直接加入一条行程，状态为 ”没有新定位“
                routes.add(buildOffLineVO(prePosition.getPointDt(), position.getPointDt()));
                //重置临时行程点
                resetRouteByBegin(tmpRouteVo, position);
                break;
            }
            default:
                break;
        }
    }

    /**
     * Sets calibrate start.
     *
     * @param routeVO the route vo
     */
    private void setCalibrateStart(PhoneRouteVO routeVO) {
        Integer mapType = routeVO.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        Double startLon = routeVO.getStartLon();
        Double startLat = routeVO.getStartLat();
        if (startLon == null || startLat == null) {
            return;
        }
        Point point = calibrateService.calibrateOffSet(startLon, startLat, mapType);
        routeVO.setStartLonC(point.getX());
        routeVO.setStartLatC(point.getY());
    }

    /**
     * Sets calibrate end.
     *
     * @param routeVO the route vo
     */
    private void setCalibrateEnd(PhoneRouteVO routeVO) {
        Integer mapType = routeVO.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        Double endLon = routeVO.getEndLon();
        Double endLat = routeVO.getEndLat();
        if (endLon == null || endLat == null) {
            return;
        }
        Point point = calibrateService.calibrateOffSet(endLon, endLat, mapType);
        routeVO.setEndLonC(point.getX());
        routeVO.setEndLatC(point.getY());
    }

    /**
     * Add position to route vo.
     *
     * @param tmpRouteVo the tmp route vo
     * @param position   the position
     */
    private void addPositionToRouteVO(PhoneRouteVO tmpRouteVo, PositionDto position) {
        //添加点位信息
        List<PositionDto> positions = tmpRouteVo.getPositions();
        if (positions == null) {
            positions = new ArrayList<>();
            tmpRouteVo.setPositions(positions);
        }
        //如果是移动的，添加上里程
        Long mileage = tmpRouteVo.getMileage();
        if (ROUTE_TYPE_MOVE == tmpRouteVo.getType() && mileage != null) {
            position.setSignalMile(Math.toIntExact(mileage));
            position.setMileage(Math.toIntExact(mileage));
        }

        positions.add(position);
    }

    /**
     * Is valid position by move boolean.
     *
     * @param position the position
     * @return the boolean
     */
    private boolean isValidPositionByMove(PositionDto position) {
        String exData = position.getExData();
        String signalStrength = ExDataUtil.getKeyValue(exData, "signalStrength");
        if (CharSequenceUtil.isBlank(signalStrength)) {
            return false;
        }
        //ios 信号强度小于60，则有效
        if (PointTypeConstant.POINT_TYPE_IOS.equals(position.getPointType())) {
            double signal = Double.parseDouble(signalStrength);
            return signal < IOS_SIGNAL_THRESHOLD;
        }
        //android 信号强度为1，2 ，则有效
        if (PointTypeConstant.POINT_TYPE_ANDROID.equals(position.getPointType())) {
            double signal = Double.parseDouble(signalStrength);
            return signal < ANDROID_SIGNAL_THRESHOLD;
        }
        return false;
    }

    /**
     * Ex data token same boolean.
     *
     * @param lastPosition the last position
     * @param position     the position
     * @return the boolean
     */
    private boolean exDataTokenSame(PositionDto lastPosition, PositionDto position) {
        String lastExData = lastPosition.getExData();
        String lastToken = ExDataUtil.getKeyValue(lastExData, "token");
        String exData = position.getExData();
        String token = ExDataUtil.getKeyValue(exData, "token");
        return CharSequenceUtil.isNotBlank(lastToken) && CharSequenceUtil.isNotBlank(token) && lastToken.equals(token);
    }

    /**
     * Is off line boolean.
     *
     * @param startTime the start time
     * @param endTime   the end time
     * @return the boolean
     */
    private boolean isOffLine(String startTime, String endTime) {
        long between = between(startTime, endTime);
        return between > OFF_LINE_TIME_LONG;
    }

    /**
     * Build off line vo phone route vo.
     *
     * @param startTime the start time
     * @param endTime   the end time
     * @return the phone route vo
     */
    private PhoneRouteVO buildOffLineVO(String startTime, String endTime) {
        PhoneRouteVO vo = new PhoneRouteVO();
        vo.setType(ROUTE_TYPE_OFF_LINE);
        vo.setStartTime(startTime);
        vo.setEndTime(endTime);
        return vo;
    }

    /**
     * Reset route by begin.
     *
     * @param vo            the vo
     * @param startPosition the start position
     */
    private void resetRouteByBegin(PhoneRouteVO vo, PositionDto startPosition) {
        if (isRun(startPosition)) {
            vo.setType(ROUTE_TYPE_MOVE);
        } else {
            vo.setType(ROUTE_TYPE_STOP);
        }
        if (startPosition == null) {
            vo.setStartTime(null);
            vo.setStartLon(null);
            vo.setStartLat(null);
            vo.setStartLonC(null);
            vo.setStartLatC(null);
        } else {
            vo.setStartTime(startPosition.getPointDt());
            vo.setStartLon(startPosition.getLon());
            vo.setStartLat(startPosition.getLat());
            //加上坐标校正
            setCalibrateStart(vo);
        }
        vo.setMileage(0L);
        vo.setDuration(0L);
        vo.setEndTime(null);
        vo.setEndLon(null);
        vo.setEndLat(null);
        vo.setEndLonC(null);
        vo.setEndLatC(null);
        vo.setPositions(null);

    }


    /**
     * Gets position.
     *
     * @return the position
     */
    public List<PositionDto> getPosition() {
        List<String> strings = FileUtil.readLines("D:\\position_1000.txt", Charset.defaultCharset());
        List<PositionDto> list = new ArrayList<>();
        for (String string : strings) {
            String[] split = string.split(StrPool.TAB);
            PositionDto position = new PositionDto();
            position.setImei(split[0]);
            position.setPointDt(split[1]);
            position.setPointType(Integer.valueOf(split[2]));
            position.setLon(Double.valueOf(split[3]));
            position.setLat(Double.valueOf(split[4]));
            position.setStatus(split[8]);
            position.setExData(split[13]);
            list.add(position);
        }
        return list;
    }

    /**
     * Is stop boolean.
     *
     * @param position the position
     * @return the boolean
     */
    private boolean isStop(PositionDto position) {
        return "101".equals(position.getStatus());
    }

    /**
     * Is run boolean.
     *
     * @param position the position
     * @return the boolean
     */
    private boolean isRun(PositionDto position) {
        return "100".equals(position.getStatus());
    }

    /**
     * Between long.
     *
     * @param prePointDt the pre point dt
     * @param pointDt    the point dt
     * @return the long
     */
    private long between(@NonNull String prePointDt, @NonNull String pointDt) {
        DateTime prePointDt1 = DateUtil.parse(prePointDt, DatePattern.NORM_DATETIME_PATTERN);
        DateTime pointDt1 = DateUtil.parse(pointDt, DatePattern.NORM_DATETIME_PATTERN);
        return DateUtil.between(prePointDt1, pointDt1, DateUnit.SECOND);
    }


    /**
     * 距离
     *
     * @param prePosition the pre position
     * @param position    the position
     * @return 米 distance
     */
    private Long getDistance(PositionDto prePosition, PositionDto position) {
        Double v = MapUtils.GetDistance(prePosition.getLon(), prePosition.getLat(), position.getLon(), position.getLat());
        return v.longValue();
    }

}
