package com.swd.ljdw.location.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.PointTypeGroupConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.config.BaiDuSwitchConfig;
import com.swd.ljdw.location.entity.dto.position.PoisitionArchiveDto;
import com.swd.ljdw.location.entity.dto.third.GroupCarDto;
import com.swd.ljdw.location.entity.po.DrivingAnalysisArchive;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.feign.dto.AlarmCarStaDto;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.MachineAlarmService;
import com.swd.ljdw.location.mapper.loc.DrivingAnalysisArchiveDao;
import com.swd.ljdw.location.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.location.service.*;
import com.swd.ljdw.location.util.CarStatusUtil;
import com.swd.ljdw.location.util.DistanceStaUtil;
import com.swd.ljdw.location.util.HistoryFilterUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service
@Slf4j
public class PositionJobServiceImpl implements PositionJobService {

    @Autowired
    private PositionArchiveService positionArchiveService;

    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;

    @Autowired
    private PositionTdengineDao positionDao;

    @Autowired
    private TdenginePositionServiceImpl tdenginePositionService;

    @Autowired
    private DrivingAnalysisArchiveDao drivingAnalysisArchiveDao;

    @Autowired
    private CarService carService;

    @Autowired
    private MachineAlarmService machineAlarmService;

    @Autowired
    BaiDuPositionService baiDuPositionService;

    @Autowired
    RedisService redisService;

    @Autowired
    BaiDuSwitchConfig baiDuSwitchConfig;

    @Value("${findPos.count}")
    private Integer findPosCount;

    @Value("${findPos.timeRange}")
    private Integer findPosTimeRange;

    @Override
    public void queryCalcPosition(PoisitionArchiveDto dto) {
        String yesterday = dto.getYesterday();
        String imei = dto.getImei();
        Long carId = dto.getCarId();
        Map<String, Object> params = dto.getParams();

        Map<String, PositionArchive> groupHourByDays = CarStatusUtil.getGroupHourByDays(yesterday, imei, carId);
        params.put("imei", imei);

        /**里程、停车统计*/
        boolean isExist = queryAndhandleCalcMileagesPosition(groupHourByDays, params, imei, yesterday);
        if (!isExist) {
            return;
        }

//		/**停车统计*/
//		List<GroupCarDto> stops = this.getStopByImei(params);
//		handleCalcStopsPosition(groupHourByDays, stops);

        /**超速统计*/
       // List<GroupCarDto> overSpeeds = this.getOverSpeedByImei(params);
        List<GroupCarDto> overSpeeds = this.getOverSpeedByImeiV2(params,yesterday);
        handleCalcSpeedsPosition(groupHourByDays, overSpeeds);
        Collection<PositionArchive> values = groupHourByDays.values();
        List<PositionArchive> insertList = new ArrayList<>(values);
        positionArchiveService.insertBatch(insertList);

        /**
         * 里程总数归档
         * */
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectByImei(imei);
        if(positionTotalArchive == null){
            positionTotalArchive = new PositionTotalArchive();
            positionTotalArchive.setCarId(carId);
            positionTotalArchive.setImei(imei);
            positionTotalArchive.setMileages(0);
            positionTotalArchive.setSpeeds(0);
            positionTotalArchive.setStops(0);
            positionTotalArchive.setCreateTime(DateTimeUtil.getUTCNowTime());
            positionTotalArchive.setUpdateTime(DateTimeUtil.getUTCNowTime());
            positionTotalArchiveService.insert(positionTotalArchive);
        }
        int yesterdayMillTotal = groupHourByDays.values().stream().mapToInt(PositionArchive::getMileages).sum();
        int yesterdaySpeedTotal = groupHourByDays.values().stream().mapToInt(PositionArchive::getSpeeds).sum();
        int yesterdayStopTotal = groupHourByDays.values().stream().mapToInt(PositionArchive::getStops).sum();

        if (yesterdayMillTotal == 0 && yesterdaySpeedTotal == 0 && yesterdayStopTotal == 0) {
            return;
        }

        String utcNowTime = DateTimeUtil.getUTCNowTime();
        positionTotalArchive.setCarId(positionTotalArchive.getCarId());
        positionTotalArchive.setImei(positionTotalArchive.getImei());
        positionTotalArchive.setSpeeds(positionTotalArchive.getSpeeds() + yesterdaySpeedTotal);
        positionTotalArchive.setStops(positionTotalArchive.getStops() + yesterdayStopTotal);
        positionTotalArchive.setMileages(positionTotalArchive.getMileages() + yesterdayMillTotal);
        positionTotalArchive.setCreateTime(utcNowTime);
        positionTotalArchive.setUpdateTime(utcNowTime);
        positionTotalArchiveService.insert(positionTotalArchive);
        log.info("里程总数归档:{}", JSONObject.toJSONString(positionTotalArchive));
    }

    private void handleCalcSpeedsPosition(Map<String, PositionArchive> groupHourByDays, List<GroupCarDto> speeds) {
        if (speeds == null || speeds.size() == 0) {
            return;
        }
        for (GroupCarDto speed : speeds) {
            String timeKey = speed.getCreateTime();
            String localTime = DateTimeUtil.convertUtc0ToLocalTime(timeKey, 28800);
            if (groupHourByDays.containsKey(localTime)) {
                groupHourByDays.get(localTime).setSpeeds(speed.getSpeeds());
            }
        }
    }

    /**
     * 获取里程统计和停留次数统计
     * @return 有数据返回true ， 无数据返回false
     * @author: saiuna
     * @Date: 2021/1/15  16:37
     */
    private boolean queryAndhandleCalcMileagesPosition(Map<String, PositionArchive> groupHourByDays, Map<String, Object> params, String imei, String yesterday) {

        //避免无效查询
//		Integer count = this.checkIsExist(params);
//		if (count == 0) {
//			return false;
//		}
        CarDto car = carService.getByImei(imei);

        //获取数据
        List<Position> positions = gainFilterPosition(yesterday, car);
        //分隔数据
        Map<String, GroupCarDto> hourMileages = splitHourMileages(positions);

        Integer allMileage = 0;
        PositionArchive positionArchive;
        for (String ymh : hourMileages.keySet()) {
            if (hourMileages.get(ymh) == null) {
                continue;
            }
            positionArchive = groupHourByDays.get(ymh);
            if (positionArchive == null) {
                positionArchive = new PositionArchive();
                positionArchive.setMileages(0);
                positionArchive.setStops(0);
            } else {
                GroupCarDto groupCarDto = hourMileages.get(ymh);
                Integer mileage = groupCarDto.getMileage();
                Integer stops = groupCarDto.getStops();
                positionArchive.setMileages(mileage);
                positionArchive.setStops(stops);
                allMileage += mileage;
            }
            positionArchive.setImei(imei);
            positionArchive.setCarId(car.getCarId());
            positionArchive.setCreateTime(ymh);
        }


        if (allMileage == 0) {
            return false;
        }
        return true;
    }

    private Map<String, GroupCarDto> splitHourMileages(List<Position> positions){
        Map<String, GroupCarDto> result = new HashMap<>(24);
        if (CollectionUtils.isEmpty(positions)) {
            return result;
        }
        // 当前的小时
        String curHour;
        // 下一个点的小时
        String nextHour;
        // 前一小时的总里程数
        int preHourMileages = 0;
        // 停留次数
        int stopCount = 0;
        // 临时停留次数，用于补充最后一个点
        int tmpStopCount = 0;
        Position curPos;
        for (int i=0; i<positions.size()-1; i++) {
            curPos = positions.get(i);

            curHour = curPos.getPointDt().substring(0, 13);
            nextHour = positions.get(i+1).getPointDt().substring(0,13);
            // 停留次数
            if (curPos.getIsStop()) {
                ++stopCount;
            }
            tmpStopCount = stopCount;
            // 下一个点与当前的在同一小时内
            if(nextHour.equals(curHour)){
                continue;
            }

            // 该小时的里程数 = 该小时最后一个点的mileages - 前一个小时最后一个点的mileages
            int mileage = curPos.getMileage() - preHourMileages;

            GroupCarDto groupCarDto = new GroupCarDto();
            groupCarDto.setMileage(mileage);
            groupCarDto.setStops(stopCount);

            // 时区转换，数据用当前时间做分片归档
            curHour = DateTimeUtil.convertYMH(curHour) + ":00:00";
            curHour = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, curHour);
            result.put(curHour, groupCarDto);
            preHourMileages = curPos.getMileage();
            tmpStopCount = 0;
            stopCount = 0;
        }

        // 补上最后一点
        Position lastPos = positions.get(positions.size() -1);
        String lastPosTime = DateTimeUtil.convertYMH(lastPos.getPointDt().substring(0, 13)) + ":00:00";
        lastPosTime = DateTimeUtil.getUTCTimeByTimeZone(-8 * 3600, lastPosTime);

        GroupCarDto lastPosGroupCarDto = new GroupCarDto();
        Integer lastPosMileage = lastPos.getMileage() - preHourMileages;
        lastPosGroupCarDto.setMileage(lastPosMileage);
        int lastPosStopCount = lastPos.getIsStop() ? ++tmpStopCount : tmpStopCount;
        lastPosGroupCarDto.setStops(lastPosStopCount);
        result.put(lastPosTime, lastPosGroupCarDto);
        return result;
    }

    private List<Position> gainFilterPosition(String yesterday, CarDto car){
        // 一次性统计昨天的定位
        Map<String,Object> dbParams = new HashMap<>();
        dbParams.put("imei", car.getImei());
        // 转换为tPosition用的UTC时间
        dbParams.put("startTime", DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 00:00:00"));
        dbParams.put("endTime", DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 23:59:59"));

        List<Position> positions = tdenginePositionService.getByImeiAndTime(dbParams);
        positions = compensateRunPoint(positions);
        positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
        List<Position> trackPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), positions, 180L, false);
        return trackPositions;
    }

    public List<Position> compensateRunPoint(List<Position> positions) {
        if (CollectionUtils.isEmpty(positions)) {
            return positions;
        }
        Position firstPoint = positions.get(0);
        boolean isStop = HistoryFilterUtil.checkIsStop(firstPoint);
        if (!isStop) {
            return positions;
        }
        List<Position> findPositions = getCertainTimePosition(firstPoint.getImei(), firstPoint.getPointDt(), findPosCount);
        if (CollectionUtils.isEmpty(findPositions)) {
            return positions;
        }
        Position previousRunPoint = recursionFindPreviousRunPoint(findPositions);
        if (Objects.isNull(previousRunPoint)) {
            return positions;
        }
        int time = DateTimeUtil.getTime(previousRunPoint.getPointDt(), positions.get(0).getPointDt());
        if (time > findPosTimeRange) {
            return positions;
        }
        positions.add(0, previousRunPoint);
        return positions;
    }

    private Position recursionFindPreviousRunPoint(List<Position> findPositions) {
        Position previousPoint = null;
        for (int i = 0; i < findPositions.size() - 1; i++) {
            previousPoint = findPositions.get(i);
            boolean isStop = HistoryFilterUtil.checkIsStop(previousPoint);
            if (!isStop) {
                break;
            }
        }
        return previousPoint;
    }

    @Override
    public List<Position> getCertainTimePosition(String imei, String endTime, Integer pageSize) {
        Map<String, Object> params = new HashMap<>();
        params.put("imei", imei);
        params.put("endTime", endTime);
        params.put("pageSize", pageSize);
        return positionDao.getCertainTimePosition(params);
    }
    @Override
    public List<GroupCarDto> getOverSpeedByImei(Map<String, Object> params) {
        return positionDao.getOverSpeedByImei(params);
    }

    @Override
    public List<GroupCarDto> getOverSpeedByImeiV2(Map<String, Object> params,String yesterday) {
        Map<String,Object> dbParams = new HashMap<>();
        dbParams.put("imei", params.get("imei"));
        // 转换为tPosition用的UTC时间
        dbParams.put("startTime", DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 00:00:00"));
        dbParams.put("endTime", DateTimeUtil.getUTCTimeByTimeZone(8 * 3600, yesterday + " 23:59:59"));
        return positionDao.getOverSpeedByImei(dbParams);
    }

    @Override
    public void fixCalcPositionArchive(PoisitionArchiveDto dto) {
        String yesterday = dto.getYesterday();
        String imei = dto.getImei();
        Long carId = dto.getCarId();
        Map<String, Object> params = dto.getParams();

        Map<String, PositionArchive> groupHourByDays = CarStatusUtil.getGroupHourByDays(yesterday, imei, carId);
        params.put("imei", imei);

        /**里程统计*/
        boolean isExist = queryAndhandleCalcMileagesPosition(groupHourByDays, params, imei, yesterday);
        if (!isExist) {
            return;
        }

        /**超速统计*/
        List<GroupCarDto> overSpeeds = this.getOverSpeedByImei(params);
        handleCalcSpeedsPosition(groupHourByDays, overSpeeds);
        List<PositionArchive> insertList = new ArrayList<>(groupHourByDays.values());
        positionArchiveService.insertBatch(insertList);
    }

    @Override
    public void drivingAnalysisArchiveHandler(CarDto car, String qStartTime, String qEndTime) {

        String imei = car.getImei();
        String machineName = car.getMachineName();
        Long carId = car.getCarId();

        long driveTime = 180;
        long diffDays = DateTimeUtil.diffDays(qEndTime, qStartTime);
        if (diffDays < 0 || diffDays > 31) {
            log.error("时间区间有误！");
            return;
        }
        Map<String,Object> params= new HashMap<>();
        params.put("imei", car.getImei());
        params.put("startTime", qStartTime);
        params.put("endTime", qEndTime);
        List<Position> positions = Lists.newArrayList();
        try {
            positions = tdenginePositionService.getByImeiAndTime(params);
        } catch (Exception e){
            log.info("PositionJobServiceImpl getByImeiAndTime error,params:{}", params, e);
        }
        if (org.apache.commons.collections.CollectionUtils.isEmpty(positions)){
            return;
        }
        positions = HistoryFilterUtil.filterPositionByPointType(positions, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
        List<Position> filterPositions = HistoryFilterUtil.filterPosition(positions);
        List<List<Position>> driveSpanList = DistanceStaUtil.getDriveSpanPosition(filterPositions, driveTime);
        List<DistanceStaResDto> distanceStaResDtos = DistanceStaUtil.getDriveSpanStatisticAll(carId, driveSpanList);
        if(CollUtil.isEmpty(distanceStaResDtos)){
            return;
        }
        List<DrivingAnalysisArchive> analysisArchiveList = new ArrayList<>();
        for (DistanceStaResDto distanceStaResDto : distanceStaResDtos) {
            String startTime = distanceStaResDto.getStartTime();
            String endTime = distanceStaResDto.getEndTime();
            Integer[] integers = staGroupAlarmTypeByCar(carId, startTime, endTime);
            DrivingAnalysisArchive drivingAnalysisArchive = new DrivingAnalysisArchive();
            drivingAnalysisArchive.setId(IdUtil.getSnowflakeNextId());
            Date startDateTime = DateUtil.parseDateTime(startTime).toJdkDate();
            Date endDateTime = DateUtil.parseDateTime(endTime).toJdkDate();
            drivingAnalysisArchive.setStartTime(startDateTime);
            drivingAnalysisArchive.setEndTime(endDateTime);
            drivingAnalysisArchive.setImei(imei);
            long between = DateUtil.between(endDateTime, startDateTime, DateUnit.SECOND);
            drivingAnalysisArchive.setDrivingTime(between);
            Integer mileage = distanceStaResDto.getMileage();
            drivingAnalysisArchive.setMileage(mileage);
            Date utcNowTime = DateTimeUtil.getUTCDate();
            drivingAnalysisArchive.setCreateTime(utcNowTime);
            drivingAnalysisArchive.setUpdateTime(utcNowTime);
            drivingAnalysisArchive.setStartLon(distanceStaResDto.getStartLon());
            drivingAnalysisArchive.setStartLat(distanceStaResDto.getStartLat());
            drivingAnalysisArchive.setEndLon(distanceStaResDto.getEndLon());
            drivingAnalysisArchive.setEndLat(distanceStaResDto.getEndLat());
            drivingAnalysisArchive.setMachineName(machineName);
            drivingAnalysisArchive.setAccelerationCount(integers[0]);
            drivingAnalysisArchive.setSlowdownCount(integers[1]);
            drivingAnalysisArchive.setSharpturnCount(integers[2]);
            analysisArchiveList.add(drivingAnalysisArchive);
        }
        if(CollUtil.isNotEmpty(analysisArchiveList)){
            drivingAnalysisArchiveDao.insertBatch(analysisArchiveList);
        }

    }


    private Integer [] staGroupAlarmTypeByCar(Long carId, String startTime, String endTime) {
        Integer [] ret = new Integer[]{0,0,0};
        List<Integer> alarmTypes = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        List<AlarmCarStaDto> alarmCarStas = machineAlarmService.staGroupAlarmTypeByCar(alarmTypes,carId,startTime,endTime);
        if(CollUtil.isNotEmpty(alarmCarStas)){
            for (AlarmCarStaDto alarmCarSta : alarmCarStas) {
                if(AlarmTypeConstant.ALARM_TYPE_ACCELERATION.equals(alarmCarSta.getAlarmType())){
                    ret[0] = alarmCarSta.getAlarmCount();
                }
                if(AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN.equals(alarmCarSta.getAlarmType())){
                    ret[1] = alarmCarSta.getAlarmCount();
                }
                if(AlarmTypeConstant.ALARM_TYPE_SHARP_TURN.equals(alarmCarSta.getAlarmType())){
                    ret[2] = alarmCarSta.getAlarmCount();
                }
            }
        }
        return ret;
    }

}
