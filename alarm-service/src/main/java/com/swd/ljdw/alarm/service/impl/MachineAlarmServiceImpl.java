package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.constant.AttachmentConstant;
import com.swd.ljdw.alarm.convertor.AttachmentConvertor;
import com.swd.ljdw.alarm.convertor.CarConvertor;
import com.swd.ljdw.alarm.convertor.UserConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.mq.DrivingStatisticsMsgDto;
import com.swd.ljdw.alarm.entity.dto.req.DriveOverViewDto;
import com.swd.ljdw.alarm.entity.dto.req.DrivingBehaviorDto;
import com.swd.ljdw.alarm.entity.dto.req.GetCountByCarIdReqDto;
import com.swd.ljdw.alarm.entity.dto.req.MachineAlarmDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.DrivingAlarmStatistics;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.DrivingAlarmStatisticsMapper;
import com.swd.ljdw.alarm.mapper.core.MachineAlarmMapper;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.ExcelHeaderBuilderService;
import com.swd.ljdw.alarm.service.MachineAlarmService;
import com.swd.ljdw.alarm.service.VersionService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.alarm.util.ExportPDFUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.pojo.alarm.AttachmentVo;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.AlarmCount;
import com.swd.ljdw.api.pojo.alarm.api.AlarmGroupByCar;
import com.swd.ljdw.api.pojo.alarm.api.QueryGroupByCarApiDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Slf4j
@Service
public class MachineAlarmServiceImpl implements MachineAlarmService {

    @Autowired
    private MachineAlarmMapper machineAlarmMapper;
    @Autowired
    private DrivingAlarmStatisticsMapper drivingAlarmStatisticsMapper;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private UserService userService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Autowired
    private VersionService versionService;
    @Autowired
    private PathPlanService pathPlanService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private MultimediaService multimediaService;

    @Override
    public Integer getAlarmCountByCarIds(List<Long> carIds, String startTime, String endTime) {
        if (CollectionUtils.isEmpty(carIds)) {
            return 0;
        }
        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.getAlarmCountByCarIds(params);
    }

    @Override
    public Integer getEventListTotal(GetEventListPageDto getEventListPageDto) {
        if (StringUtils.isNotBlank(getEventListPageDto.getCarIds())){
            List<Long> carIdList = Splitter.on(',')
                    .trimResults() // 去除空格
                    .omitEmptyStrings() // 忽略空字符串
                    .splitToList(getEventListPageDto.getCarIds())
                    .stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            getEventListPageDto.setCarIdList(carIdList);
        }
        if (StringUtils.isNotBlank(getEventListPageDto.getAlarmType())){
            List<Integer> alarmTypeList = Splitter.on(',')
                    .trimResults() // 去除空格
                    .omitEmptyStrings() // 忽略空字符串
                    .splitToList(getEventListPageDto.getAlarmType())
                    .stream()
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            getEventListPageDto.setAlarmTypeList(alarmTypeList);
        }

        return CollUtil.isEmpty(getEventListPageDto.getCarIdList()) ?
                machineAlarmMapper.getEventListTotalJoin(getEventListPageDto)
                : machineAlarmMapper.getEventListTotal(getEventListPageDto);
    }

    @Override
    public List<MachineAlarmVo> getEventListPage(GetEventListPageDto getEventListPageDto) {
        String carIds = getEventListPageDto.getCarIds();
        if (StringUtils.isNotBlank(carIds)) {
            List<Long> carIdList = Splitter.on(',')
                    .trimResults() // 去除空格
                    .omitEmptyStrings() // 忽略空字符串
                    .splitToList(carIds)
                    .stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            getEventListPageDto.setCarIdList(carIdList);
        }
        if (StringUtils.isNotBlank(getEventListPageDto.getAlarmType())){
            List<Integer> alarmTypeList = Splitter.on(',')
                    .trimResults() // 去除空格
                    .omitEmptyStrings() // 忽略空字符串
                    .splitToList(getEventListPageDto.getAlarmType())
                    .stream()
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            getEventListPageDto.setAlarmTypeList(alarmTypeList);
        }
        Integer offset = getEventListPageDto.getOffset();
        Assert.notNull(offset, DetailedErrorType.PARAM_IS_NULL);
        Integer pageSize = getEventListPageDto.getPageSize();
        Assert.notNull(pageSize, DetailedErrorType.PARAM_IS_NULL);
        return CollectionUtils.isEmpty(getEventListPageDto.getCarIdList()) ?
                machineAlarmMapper.getEventListPageJoin(getEventListPageDto)
                : machineAlarmMapper.getEventListPage(getEventListPageDto);
    }

    @Override
    public List<MachineAlarmVo> getEventList(GetEventListDto getEventListDto) {
        String carIds = getEventListDto.getCarIds();
        if (StringUtils.isNotBlank(carIds)) {
            List<Long> carIdList = Splitter.on(',')
                    .trimResults() // 去除空格
                    .omitEmptyStrings() // 忽略空字符串
                    .splitToList(getEventListDto.getCarIds())
                    .stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            getEventListDto.setCarIdList(carIdList);
        }
        if (StringUtils.isNotBlank(getEventListDto.getAlarmType())){
            List<Integer> alarmTypeList = Splitter.on(',')
                    .trimResults() // 去除空格
                    .omitEmptyStrings() // 忽略空字符串
                    .splitToList(getEventListDto.getAlarmType())
                    .stream()
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            getEventListDto.setAlarmTypeList(alarmTypeList);
        }
        return CollectionUtils.isEmpty(getEventListDto.getCarIdList()) ?
                machineAlarmMapper.getEventListExJoin(getEventListDto)
                : machineAlarmMapper.getEventList(getEventListDto);
    }

    @Override
    public List<MachineAlarm> queryDetail(List<Long> carIds, List<Integer> alarmTypes, String startTime, String endTime) {
        Map<String,Object> params=new HashMap<>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        return machineAlarmMapper.queryAll(params);
    }

    @Override
    public List<MachineAlarm> queryDetail(Long carId, List<Integer> alarmTypes, String startTime, String endTime) {
        return queryDetail(Collections.singletonList(carId), alarmTypes, startTime, endTime);
    }

    @Override
    public IPage<MachineAlarm> queryDetailPage(List<Long> carIds, List<Integer> alarmTypes, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        Map<String,Object> params=new HashMap<>();
        checkAlarmTypes(alarmTypes);
        params.put("carIds", StringUtil.getLongListString(carIds));
        params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        return machineAlarmMapper.queryPage(Page.of(pageNO, rowCount), params);
    }

    @Override
    public IPage<MachineAlarm> queryDetailPage(Long carId, List<Integer> alarmTypes, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        return queryDetailPage(Collections.singletonList(carId), alarmTypes, startTime, endTime, rowCount, pageNO);
    }

    @Override
    public List<AlarmGroupByDayVo> queryGroupByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
        /**权限判断*/
//        authService.authUserOperaCar(userType, userId, UserConstant.ACCOUNT_CAR, carId);

        /**天告警数值*/
        List<AlarmGroupByDayVo> alarmGroupByDays=new ArrayList<>();

        /**初始化数据*/
        /**时间转换为客户本地时间*/
        String startTimeLocal= DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond);
        String endTimeLocal=DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond);

        List<String> dates=DateTimeUtil.getBetweenDates(startTimeLocal,endTimeLocal);
        List<String> days=DateTimeUtil.getBetweenDays(startTimeLocal,endTimeLocal);
        Map<String,Integer> dayMap=new HashMap<>();
        for(int i=0;i<days.size();i++){
            dayMap.put(days.get(i), i);
        }

        for(String date:dates){
            alarmGroupByDays.add(new AlarmGroupByDayVo(date,new ArrayList<>()));
        }

        /**天、告警类型、告警总数列表*/
        List<AlarmDayStaVo>  alarmDayStas=staByDay(carId,startTime,endTime,timeZoneSecond);
        if(alarmDayStas.size()>0){
            /**天、告警列表*/
            Map<String,List<AlarmCountVo>> dayAlarmMap=new HashMap<>();
            for(AlarmDayStaVo alarmDaySta:alarmDayStas){
                List<AlarmCountVo> alarmCounts=dayAlarmMap.get(String.valueOf(alarmDaySta.getDay()));
                if(alarmCounts==null){
                    alarmCounts=new ArrayList<>();
                }

                alarmCounts.add(new AlarmCountVo(alarmDaySta.getAlarmType(),alarmDaySta.getAlarmCount()));

                dayAlarmMap.put(String.valueOf(alarmDaySta.getDay()), alarmCounts);
            }


            for(String day:dayAlarmMap.keySet()){
                Integer index=dayMap.get(day);
                if(index==null) {
                    continue;
                }
                alarmGroupByDays.get(index).setAlarmCounts(dayAlarmMap.get(day));
            }
        }

        return alarmGroupByDays;
    }

    @Override
    public List<AlarmDayStaVo> staByDay(Long carId, String startTime, String endTime, Integer timeZoneSecond) {
        Map<String,Object> params=new HashMap<String,Object>();
        params.put("carId", carId);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("timeZoneSecond", timeZoneSecond);
        
        List<AlarmDayStaVo> alarmDayStaVos = machineAlarmMapper.staByDay(params);
        
        return mergeAlarmCarSta(
                alarmDayStaVos,
                AlarmDayStaVo::getDay,
                AlarmDayStaVo::getAlarmType,
                AlarmDayStaVo::getAlarmCount,
                AlarmDayStaVo::setAlarmCount,
                key -> new AlarmDayStaVo((String) key, 3, 0)
        );
    }

    @Override
    public List<AlarmCountVo> findMachineAlarmByUserView(MachineAlarmDto machineAlarmVO) {
//        List<Long> carIds=deviceService.getCarIdsByUserId(machineAlarmVO.getUserId());
        Map<String,Object> params = new HashMap<>();
//        params.put("carIds", StringUtil.getCollectToString(carIds));
        params.put("entId", machineAlarmVO.getEntId());
        params.put("startTime", machineAlarmVO.getStartTime());
        params.put("endTime", machineAlarmVO.getEndTime());
        params.put("alarmTypes", StringUtil.getCollectToString(machineAlarmVO.getAlarmType()));
        List<AlarmCountVo> resultList = machineAlarmMapper.findMachineAlarmByUserView(params);
        Map<Integer,AlarmCountVo> dayAlarmMap = new HashMap<>();
        for (AlarmCountVo alarmCount:resultList) {
            dayAlarmMap.put(alarmCount.getAlarmType(),alarmCount);
        }
        for (Integer alarmType:machineAlarmVO.getAlarmType()) {
            if(dayAlarmMap.get(alarmType)==null){
                AlarmCountVo alarmCount=new AlarmCountVo();
                alarmCount.setAlarmType(alarmType);
                alarmCount.setAlarmCount(0);
                resultList.add(alarmCount);
            }
        }
        return resultList;
    }


    @Override
    public List<AlarmGroupByCarVo> queryGroupByCar(Long entId, List<CarVo> cars, Long carId, String startTime, String endTime) {
        return queryGroupByCar(entId, cars, startTime, endTime, carId, null, true);
    }

    @Override
    public List<AlarmGroupByCarVo> queryGroupByCar(Long entId, List<CarVo> cars, String startTime, String endTime,
                                                   Long carId, List<Integer> alarmTypes, Boolean showZero) {
        List<AlarmGroupByCarVo> alarmGroupByCars=new ArrayList<>();
        List<Long> carIds=new ArrayList<>();
        if (CollectionUtils.isEmpty(cars)) {
            return alarmGroupByCars;
        }
        for(CarVo car:cars){
            alarmGroupByCars.add(new AlarmGroupByCarVo(car.getCarId(), car.getMachineName(), new ArrayList<>()));
            carIds.add(car.getCarId());
        }
        List<AlarmCarStaVo> alarmCarStas=staByCar(entId, carId, carIds, startTime ,endTime , alarmTypes);
        // showZero不指定默认为true，默认展示0条告警数据
        showZero = !Objects.equals(false, showZero);
        if(CollectionUtils.isEmpty(alarmCarStas)){
            if(!showZero){
                return new ArrayList<>();
            }
            return alarmGroupByCars;
        }
        Map<Long, List<AlarmCountVo>> carIdAlarmMap = new HashMap<>();
        for (AlarmCarStaVo alarmCarSta : alarmCarStas) {
            List<AlarmCountVo> alarmCounts = carIdAlarmMap.get(alarmCarSta.getCarId());
            if (alarmCounts == null) {
                alarmCounts = new ArrayList<>();
            }
            alarmCounts.add(new AlarmCountVo(alarmCarSta.getAlarmType(), alarmCarSta.getAlarmCount()));
            carIdAlarmMap.put(alarmCarSta.getCarId(), alarmCounts);
        }
        Iterator<AlarmGroupByCarVo> iterator = alarmGroupByCars.iterator();
        AlarmGroupByCarVo next;
        while (iterator.hasNext()) {
            next = iterator.next();
            if (!showZero
                    && !carIdAlarmMap.containsKey(next.getCarId())) {
                iterator.remove();
            } else {
                next.setAlarmCounts(carIdAlarmMap.get(next.getCarId()));
            }
        }
        return alarmGroupByCars;
    }

    @Override
    public List<AlarmCarStaVo> staByCar(Long entId, Long carId, List<Long> carIds, String startTime, String endTime, List<Integer> alarmTypes) {
        Map<String,Object> params=new HashMap<>();
        params.put("carId", carId);
        params.put("entId", entId);
        if(!CollectionUtils.isEmpty(alarmTypes)){
            checkAlarmTypes(alarmTypes);
            params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        }
        if (CollectionUtils.isNotEmpty(carIds)) {
            params.put("carIds", carIds);
        }
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        List<AlarmCarStaVo> alarmCarStaVos = machineAlarmMapper.staByCar(params);
        return mergeAlarmCarSta(
                alarmCarStaVos,
                AlarmCarStaVo::getCarId,
                AlarmCarStaVo::getAlarmType,
                AlarmCarStaVo::getAlarmCount,
                AlarmCarStaVo::setAlarmCount,
                key -> new AlarmCarStaVo((Long) key, 3, 0)
        );
    }
    
    private static <T> List<T> mergeAlarmCarSta(List<T> alarmCarStaVos,
                                     Function<T, Object> getKeyExtractor,
                                     Function<T, Integer> getMergeType,
                                     Function<T, Integer> getMergeValue,
                                     BiConsumer<T, Integer> setMergeValue,
                                     Function<Object, T> createNewElement
    ) {
        // 使用一个 Map 来存储 alarmType = 8 的合并结果
        Map<Object, Integer> alarmCountMap = new HashMap<>();
        
        // 遍历列表，找出 alarmType = 8 的元素并累加 alarmCount
        for (T alarm : alarmCarStaVos) {
            if (getMergeType.apply(alarm) == 8) {
                alarmCountMap.merge(getKeyExtractor.apply(alarm), getMergeValue.apply(alarm), Integer::sum);
            }
        }
        if (alarmCountMap.isEmpty()) {
            return alarmCarStaVos;
        }
        
        // 创建一个新的列表来存储合并后的结果
        List<T> mergedList = alarmCarStaVos.stream()
                .filter(alarm -> getMergeType.apply(alarm) != 8)
                .collect(Collectors.toList());
        
        // 遍历原始列表，更新 alarmType = 3 的元素或添加新的元素
        for (T alarm : mergedList) {
            if (getMergeType.apply(alarm) == 3) {
                Integer additionalCount = alarmCountMap.get(getKeyExtractor.apply(alarm));
                if (additionalCount != null) {
                    setMergeValue.accept(alarm, getMergeValue.apply(alarm) + additionalCount);
                }
            }
        }
        
        // 如果没有 alarmType = 3 的元素，但有 alarmType = 8 的元素，则直接添加
        for (Map.Entry<Object, Integer> entry : alarmCountMap.entrySet()) {
            Object key = entry.getKey();
            Integer count = entry.getValue();
            // 检查 mergedList 中是否已经有对应的 alarmType = 3
            if (mergedList.stream().noneMatch(a -> getKeyExtractor.apply(a).equals(key) && getMergeType.apply(a) == 3)) {
                T newElement = createNewElement.apply(key);
                setMergeValue.accept(newElement, count);
                mergedList.add(newElement);
            }
        }
        
        return mergedList;
    }
    
    private void checkAlarmTypes(List<Integer> alarmTypes) {
        if (CollectionUtils.isEmpty(alarmTypes)) {
            return;
        }
        if (alarmTypes.contains(AlarmTypeConstant.ALARM_TYPE_POWER_LACK)) {
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX);
        } else if (alarmTypes.contains(AlarmTypeConstant.ALARM_TYPE_POWER_LACK_EX)) {
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
        }
    }
    
    @Override
    public List<AlarmCountVo> staByAlaramType(List<Long> carIds, String startTime, String endTime) {
        Map<String,Object> params= new HashMap<>();
        if (!CollectionUtils.isEmpty(carIds)) {
            params.put("carIds", StringUtil.getListStringLong(carIds));
        }
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.staByAlaramType(params);
    }

    @Override
    public List<AlarmCountVo> staBySubFlagAndAlaramType(Integer subFlag,Long objId, Integer objType,String parentLink, String startTime, String endTime) {
        Map<String,Object> params= new HashMap<>();
        params.put("subFlag", subFlag);
        params.put("objId", objId);
        params.put("objType", objType);
        if (StringUtils.isNotBlank(parentLink)) {
            params.put("parentLink", parentLink);
        }
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.staBySubFlagAndAlaramType(params);
    }

    @Override
    public List<AlarmCarCountVo> getAlarmCountRank(List<Long> carIds, String startTime, String endTime, Integer rank) {
        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("rank", rank);
        return machineAlarmMapper.getAlarmCountRank(params);
    }

    @Override
    public List<AlarmDayStaVo> staAlarmCountByDay(List<Long> carIds, String startTime, String endTime, Integer timeZoneSecond) {

        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("timeZoneSecond", timeZoneSecond);
        return machineAlarmMapper.staAlarmCountByDay(params);
    }

    @Override
    public JsonResult<AlarmDrivingStaVo> getDriveOverView(DriveOverViewDto req) {
//        Integer type = req.getType() == null ? 2 : req.getType();
//        List<Long> carIds = StringUtil.getNonRepeatLongList(req.getCarIds());
//        if (type != 1 && carIds.isEmpty()) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL, null, "carIds canit be empty");
//        }
//
//        //get all car driving ov
//        if (type == 1) {
//            Long userId = req.getTargetUserId() == null ? user.getUserId() : req.getTargetUserId();
//            AlarmDrivingStaVo sta = getAllCarDriveOverView(userId, req.getStartTime(), req.getEndTime(), req.getSubFlag());
//            return JsonResponseUtil.succ(sta);
//        }
//        //check auth
//        for (Long carId : carIds) {
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId, user.getParentId());
//        }
//
//        List<List<Long>> subCarList = ListUtil.partition(carIds, 100);


        JsonResult<List<Long>> result = remoteCarService.queryAllCarIdsByEntIdAndGroupId(req.getEntId(),req.getGroupId());
//        for (List<Long> cars : subCarList) {
       return getDriveOverViewResult(result.getData(),req.getStartTime(),req.getEndTime());
    }

    @Override
    public JsonResult<AlarmDrivingStaVo> getDriveOverViewResult(List<Long> cars,String startTime,String endTime) {
        AlarmDrivingStaVo sta = new AlarmDrivingStaVo(0,0,0);
        List<AlarmCarStaVo> alarmCarStas = staDrivingByCar(cars, startTime, endTime);
        handleAlarmCount(sta, alarmCarStas);
//        }
        return JsonResponseUtil.succ(sta);

    }

    private List<AlarmCarStaVo> staDrivingByCar(List<Long> carIds, String startTime, String endTime) {
        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.staDrivingByCar(params);
    }

    /**
     * @param
     * @return
     */
//    private AlarmDrivingStaVo getAllCarDriveOverView(Long userId, String startTime, String endTime, Boolean subFlag) {
//        subFlag = subFlag == null ? Boolean.FALSE : subFlag;
//        Map<String, Object> params = new HashMap<>(8);
//
//        if (subFlag) {
//            //获取父级的层级索引字段
//            String indexParentLinkStr = userService.getIndexParentLinkStr(userId);
//            params.put(QueryConstant.PARENT_LINK,indexParentLinkStr);
//        } else {
//            params.put("userId", userId);
//        }
//        params.put("startTime", startTime);
//        params.put("endTime", endTime);
//        List<Long> carIds = deviceService.getCarIdsByUserAndLink(userId, subFlag);
//        List<String> inLists = new ArrayList<>();
//        //因为使用in条件查询，需要限制一下长度
//        if(CollUtil.isNotEmpty(carIds)){
//            int intervel = 1000;
//            if(carIds.size()< intervel){
//                inLists.add(CollUtil.join(carIds,","));
//            }else {
//                int size = carIds.size();
//                //循环次数
//                int circle =size/intervel;
//                if(carIds.size()%intervel>0){
//                    circle=circle+1;
//                }
//                //切分循环
//                for(int i=0;i<circle;i++){
//                    int start= i*intervel;
//                    int end= (i+1)*intervel;
//                    if(end>=size){
//                        end=size;
//                    }
//                    List<Long> subList = carIds.subList(start, end);
//                    inLists.add(CollUtil.join(subList,","));
//                }
//            }
//        }
//        params.put("inLists",inLists);
//        List<AlarmCarStaVo> carStas = machineAlarmMapper.staDrivingByUser(params);
//        AlarmDrivingStaVo sta = new AlarmDrivingStaVo(0,0,0);
//        handleAlarmCount(sta, carStas);
//        return sta;
//    }

    private void handleAlarmCount(AlarmDrivingStaVo sta, List<AlarmCarStaVo> alarmCarStas) {
        for (AlarmCarStaVo alarmCarSta : alarmCarStas) {
            if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION.equals(alarmCarSta.getAlarmType()) ) {
                sta.setAccelerationCount(sta.getAccelerationCount() + alarmCarSta.getAlarmCount());
                continue;
            }
            if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN.equals(alarmCarSta.getAlarmType())) {
                sta.setSharpturnCount(sta.getSharpturnCount() + alarmCarSta.getAlarmCount());
                continue;
            }
            if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN.equals(alarmCarSta.getAlarmType())) {
                sta.setSlowdownCount(sta.getSlowdownCount() + alarmCarSta.getAlarmCount());
            }
        }
    }


    @Override
    public JsonResult<List<AlarmDrivingStaVo>> getDriveStaByPage(DriveOverViewDto req) {
        //分页获取车辆的报警状态
//        Boolean subFlag = req.getSubFlag() == null ? Boolean.FALSE :  req.getSubFlag();
//        List<RemoteCarResDto> remoteCarResDtoList = deviceService.queryCarBasePage(user.getUserId(), subFlag, Boolean.TRUE, req.getPageSize(), req.getOffset());
        // 版本校验 SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_BEHAVIOR
        List<Long> versionIds = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_BEHAVIOR);
        JsonResult<List<CarVo>> cars = deviceService.queryByEntIdAndGroupIdAndVersionIdsPage(req.getEntId(),req.getGroupId(),req.getPageSize(),req.getPageIndex(), versionIds);
        // 版本检查
        if (CollectionUtils.isEmpty(cars.getData())) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
//        JsonResult<List<CarVo>> cars = deviceService.queryByEntIdAndGroupIdPage(req.getEntId(),req.getGroupId(),req.getPageSize(),req.getPageIndex());
        List<CarBaseVo> carList = JSONArray.parseArray(JSONObject.toJSONString(cars.getData()),CarBaseVo.class);
        List<Long> carIds = carList.stream().map(CarBaseVo::getCarId).collect(Collectors.toList());
        List<AlarmDrivingStaVo> data =  getDriveSta(carIds, req.getStartTime(), req.getEndTime());
        if (CollectionUtils.isNotEmpty(data) && Objects.nonNull(req.getPageIndex()) && Objects.nonNull(req.getPageSize())){
            int start = (req.getPageIndex() - 1) * req.getPageSize();
            int end = Math.min(start + req.getPageSize(), data.size());
            data = data.stream().skip(start).limit(req.getPageSize()).collect(Collectors.toList());
        }
        return JsonResponseUtil.succ(data, cars.getTotal());
    }

    /**
     * 查询设备列表指定时间的驾驶行为统计信息
     * @param carList
     * @param startTimeStr
     * @param endTimeStr
     * @return
     */
    private List<AlarmDrivingStaVo> getAlarmDrivingStaList(List<CarBaseVo> carList, String startTimeStr, String endTimeStr) {
        if (CollectionUtils.isEmpty(carList)){
            return Collections.EMPTY_LIST;
        }
        Map<Long, CarBaseVo> carBaseVoMap = carList.stream()
                .collect(Collectors.toMap(CarBaseVo::getCarId, Function.identity(), (oldVal, newVal) -> oldVal));
        List<Long> carIds = new ArrayList<>(carBaseVoMap.keySet());

        List<DrivingAlarmStatistics> drivingAlarmStatisticsList = doGetDrivingAlarmStatisticsList(carIds, startTimeStr, endTimeStr);

        // 类型转换及整合
        Map<Long, AlarmDrivingStaVo> alarmDrivingStaVoMap = new HashMap<>(carIds.size());
        drivingAlarmStatisticsList.forEach(statistics -> alarmDrivingStaVoMap.compute(statistics.getCarId(), (carId, oldVal) -> {
            if (Objects.isNull(oldVal)) {
                CarBaseVo carBaseVo = carBaseVoMap.get(carId);
                return new AlarmDrivingStaVo(carId, carBaseVo.getImei(), carBaseVo.getEntName(), carBaseVo.getMachineName(),
                        statistics.getAccelerationCount(), statistics.getSlowdownCount(), statistics.getSharpTurnCount());
            }
            oldVal.setAccelerationCount(oldVal.getAccelerationCount() + statistics.getAccelerationCount());
            oldVal.setSlowdownCount(oldVal.getSlowdownCount() + statistics.getSlowdownCount());
            oldVal.setSharpturnCount(oldVal.getSharpturnCount() + statistics.getSharpTurnCount());
            return oldVal;
        }));
        return new ArrayList<>(alarmDrivingStaVoMap.values());
    }


    private List<DrivingAlarmStatistics> doGetDrivingAlarmStatisticsList(List<Long> carIds, String startTimeStr, String endTimeStr) {
        // 已归档时间点
        Date staticsThreshold = DateUtils.addHours(DateUtils.truncate(DateTimeUtil.getUTCDate(), Calendar.HOUR_OF_DAY), 1);

        Date startTime = DateTimeUtil.StringToDateTime(startTimeStr);
        Date ceilingStartTime = DateUtils.ceiling(startTime, Calendar.HOUR_OF_DAY);
        Date endTime = DateTimeUtil.StringToDateTime(endTimeStr);
        Date truncateEndTime = DateUtils.truncate(endTime, Calendar.HOUR_OF_DAY);

        List<DrivingAlarmStatistics> drivingAlarmStatisticsList = new ArrayList<>(carIds.size());

        // 无需查已归档数据的情况 (开始和结束时间差值在一小时内 || 已归档时间不晚于开始时间)
        if (!truncateEndTime.after(ceilingStartTime) || !staticsThreshold.after(startTime)) {
            drivingAlarmStatisticsList.addAll(calDrivingAlarmStatistics(carIds, startTimeStr, endTimeStr));
        } else {
            /*
                剩余两种情况
                1.已归档时间点位于staticsStartTime和staticsEndTime之间：
                 实时统计[开始时间-ceilingStartTime] 归档数据[ceilingStartTime-已归档时间点] 实时统计[已归档时间点-结束时间]
                2.已归档时间点位于staticsEndTime之后：
                 实时统计[开始时间-ceilingStartTime] 归档数据[ceilingStartTime-truncateEndTime] 实时统计[truncateEndTime-结束时间]
             */
            Date staticsEndTime = staticsThreshold.before(truncateEndTime) ? staticsThreshold : truncateEndTime;
            drivingAlarmStatisticsList.addAll(calDrivingAlarmStatistics(carIds, startTimeStr, DateTimeUtil.DateTimeToString(ceilingStartTime)));
            drivingAlarmStatisticsList.addAll(drivingAlarmStatisticsMapper.getByCars(carIds, DateTimeUtil.DateTimeToString(ceilingStartTime), DateTimeUtil.DateTimeToString(staticsEndTime)));
            drivingAlarmStatisticsList.addAll(calDrivingAlarmStatistics(carIds, DateTimeUtil.DateTimeToString(staticsEndTime), endTimeStr));
        }
        return drivingAlarmStatisticsList;
    }

    private List<DrivingAlarmStatistics> calDrivingAlarmStatistics(List<Long> carIds, String startTimeStr, String endTimeStr) {
        List<AlarmCarStaVo> alarmCarStaVoList = staDrivingAlarmTypeByCar(carIds, startTimeStr, endTimeStr);
        return toDrivitongAlarmStatisticsList(alarmCarStaVoList, startTimeStr, endTimeStr);
    }

    private static List<DrivingAlarmStatistics> toDrivitongAlarmStatisticsList(List<AlarmCarStaVo> alarmCarStaVoList, String startTimeStr, String endTimeStr) {
        Map<Long, DrivingAlarmStatistics> drivingAlarmStatisticsMap = new HashMap<>(alarmCarStaVoList.size());
        alarmCarStaVoList.forEach(alarmCarSta -> drivingAlarmStatisticsMap.compute(alarmCarSta.getCarId(), (carId, oldVal) -> {
            DrivingAlarmStatistics newVal = Objects.isNull(oldVal) ? DrivingAlarmStatistics.getDrivingAlarmStatistics(carId, startTimeStr, endTimeStr) : oldVal;
            if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION == alarmCarSta.getAlarmType()) {
                newVal.setAccelerationCount(alarmCarSta.getAlarmCount());
            }else if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN == alarmCarSta.getAlarmType()) {
                newVal.setSharpTurnCount(alarmCarSta.getAlarmCount());
            }else if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN == alarmCarSta.getAlarmType()) {
                newVal.setSlowdownCount(alarmCarSta.getAlarmCount());
            }
            return newVal;
        }));
        ArrayList<DrivingAlarmStatistics> drivingAlarmStatistics = new ArrayList<>(drivingAlarmStatisticsMap.values());
        drivingAlarmStatistics.forEach(statistics -> {
            if (Objects.isNull(statistics.getAccelerationCount())) {
                statistics.setAccelerationCount(0);
            }
            if (Objects.isNull(statistics.getSlowdownCount())) {
                statistics.setSlowdownCount(0);
            }
            if (Objects.isNull(statistics.getSharpTurnCount())) {
                statistics.setSharpTurnCount(0);
            }
        });
        return drivingAlarmStatistics;
    }

    private List<AlarmCarStaVo> staDrivingAlarmTypeByCar(List<Long> carIds, String startTime, String endTime) {
        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("alarmTypes", StringUtil.getListString(AlarmTypeConstant.DRIVING_ALARM_TYPES));
        return machineAlarmMapper.staGroupAlarmTypeByCar(params);
    }

    @Override
    public void drivingStatistics(DrivingStatisticsMsgDto drivingStatisticsMsgDto) {
        String endStr = drivingStatisticsMsgDto.getStatisticsTime();
        ZonedDateTime endTime = LocalDateTime.parse(endStr, com.swd.ljdw.commons.util.DateTimeUtil.FULL_DATE_TIME_FORMATTER)
                .atOffset(ZoneOffset.of("+8"))
                .atZoneSameInstant(ZoneOffset.UTC);
        ZonedDateTime startTime = endTime.minusHours(1);
        endStr = endTime.format(com.swd.ljdw.commons.util.DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        String startStr = startTime.format(com.swd.ljdw.commons.util.DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        List<DrivingAlarmStatistics> drivingAlarmStatistics = calDrivingAlarmStatistics(drivingStatisticsMsgDto.getCarIds(), startStr, endStr);
        if (CollUtil.isEmpty(drivingAlarmStatistics)) {
            return;
        }
        drivingAlarmStatisticsMapper.insertBatch(drivingAlarmStatistics);
    }

//    @Override
//    public List<AlarmDrivingStaVo> getDriveSta(List<Long> carIds,String startTime,String endTime) {
////        List<Long> carIds = StringUtil.getNonRepeatLongList(req.getCarIds());
//        if (carIds.isEmpty()) {
//            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//        }
//        //check auth
////        for (Long carId : carIds) {
////            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId, user.getParentId());
////        }
//
//        //get name
//        List<List<Long>> nameCarIdList = ListUtil.partition(carIds, 1000);
//        List<CarBaseVo> carBaseVos = new ArrayList<>(carIds.size());
//        for (List<Long> nameCarIds : nameCarIdList) {
//            carBaseVos.addAll(getCarUserByCarIds(nameCarIds));
//        }
//
//        //分组获取设备的驾驶行为报警数量
//        List<List<CarBaseVo>> subCarList = ListUtil.partition(carBaseVos, 100);
//        List<AlarmDrivingStaVo> alarmDrivingStaVoList = new ArrayList<>(carIds.size());
//        for (List<CarBaseVo> carList : subCarList) {
//            alarmDrivingStaVoList.addAll(getAlarmDrivingStaList(carList, startTime, endTime));
//        }
//        return alarmDrivingStaVoList;
//    }

    @Override
    public List<AlarmDrivingStaVo> getDriveSta(List<Long> carIds, String startTime, String endTime) {
        if (CollectionUtils.isEmpty(carIds)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //check auth
//        for (Long carId : carIds) {
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId, user.getParentId());
//        }
        Map<Long, AlarmDrivingStaVo> drivingStaMap = new HashMap<>((int)(carIds.size()/0.75) + 1);
        for (Long carId : carIds) {
            drivingStaMap.put(carId, new AlarmDrivingStaVo(carId, 0, 0, 0));
        }
        //get name
        List<List<Long>> nameCarIdList = ListUtil.partition(carIds, 1000);
        List<CarBaseVo> carBaseVos = new ArrayList<>(carIds.size());
        for (List<Long> nameCarIds : nameCarIdList) {
            carBaseVos.addAll(getCarUserByCarIds(nameCarIds));
        }

        //分组获取设备的驾驶行为报警数量
        List<List<CarBaseVo>> subCarList = ListUtil.partition(carBaseVos, 100);
        List<Integer> alarmTypes = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        List<StaGroupAlarmTypeByCarsVo> alarmCarStas = new ArrayList<>(carIds.size());
        for (List<CarBaseVo> cars : subCarList) {
            StaGroupAlarmTypeByCarsDto staGroupAlarmTypeByCarsDto = new StaGroupAlarmTypeByCarsDto();
            staGroupAlarmTypeByCarsDto.setAlarmTypes(alarmTypes);
            staGroupAlarmTypeByCarsDto.setCarIds(cars.stream().map(CarBaseVo::getCarId).collect(Collectors.toList()));
            staGroupAlarmTypeByCarsDto.setStartTime(startTime);
            staGroupAlarmTypeByCarsDto.setEndTime(endTime);
            alarmCarStas.addAll(staGroupAlarmTypeByCars(staGroupAlarmTypeByCarsDto));
        }

        if (!alarmCarStas.isEmpty()) {
            for (StaGroupAlarmTypeByCarsVo alarmCarSta : alarmCarStas) {
                Long carId = alarmCarSta.getCarId();
                if (!drivingStaMap.containsKey(carId)) {
                    continue;
                }
                handleAlarmCount(drivingStaMap.get(carId), alarmCarSta);
            }
        }
        ArrayList<AlarmDrivingStaVo> alarmDrivingStaVos = new ArrayList<>(drivingStaMap.values());
        if (CollectionUtils.isNotEmpty(alarmDrivingStaVos)){
            List<CarVo> carVoList = deviceService.getByCarIds(carIds);
            Map<Long, CarVo> carBaseVoMap = carVoList.stream()
                    .collect(Collectors.toMap(
                            CarVo::getCarId,
                            carBaseVo -> carBaseVo,
                            (existing, replacement) -> existing  // 或者选择 replacement
                    ));

            alarmDrivingStaVos.forEach(item->{
                CarVo carVo = carBaseVoMap.get(item.getCarId());
                if (Objects.nonNull(carVo)){
                    item.setImei(carVo.getImei());
                    item.setMachineName(carVo.getMachineName());
                }
            });
        }
        return new ArrayList<>(drivingStaMap.values());
    }

    private void handleAlarmCount(AlarmDrivingStaVo sta, StaGroupAlarmTypeByCarsVo alarmCarSta) {
        if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION == alarmCarSta.getAlarmType()) {
            sta.setAccelerationCount(sta.getAccelerationCount() + alarmCarSta.getAlarmCount());
        }else if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN == alarmCarSta.getAlarmType()) {
            sta.setSharpturnCount(sta.getSharpturnCount() + alarmCarSta.getAlarmCount());
        }else if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN == alarmCarSta.getAlarmType()) {
            sta.setSlowdownCount(sta.getSlowdownCount() + alarmCarSta.getAlarmCount());
        }
    }

    private List<CarBaseVo> getCarUserByCarIds(List<Long> carIds) {
        List<RemoteCarResDto> remoteCarResDtoList = deviceService.getBaseByCarIds(carIds);
        List<Long> entIds = remoteCarResDtoList.stream()
                .map(RemoteCarResDto::getEntId)
                .collect(Collectors.toList());
        List<RemoteEnterpriseDto> enterpriseDtos = enterpriseService.getEntListByEntIds(entIds).getData();
        Map<Long, String> entIdNameMap = enterpriseDtos.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (oldValue, newValue) -> oldValue));
        return remoteCarResDtoList.stream()
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarBaseVo)
                .peek(carBaseVo -> carBaseVo.setEntName(entIdNameMap.get(carBaseVo.getEntId())))
                .collect(Collectors.toList());
    }


    @Override
    public void getDriveStaExport(DrivingBehaviorDto req, TokenUser userToken, HttpServletResponse response) {
        Integer type = req.getType() == null ? 2 : req.getType();
        List<AlarmDrivingStaVo> alarmDrivingStas = new ArrayList<>();
        //获取登录用户的语言环境
        TokenUser user = req.getTargetUserId() == null
                ? userToken : UserConvertor.INSTANCE.fromVo(userService.getByUserId(req.getTargetUserId()));

        if (type == 1) {
            Boolean subFlag = req.getSubFlag() == null ? Boolean.FALSE :  req.getSubFlag();
            List<CarBaseVo> carBaseVos = queryAllCarBase(user.getEntId(), subFlag, Boolean.TRUE);
            if (CollectionUtil.isNotEmpty(carBaseVos)) {
                //分页获取所有车辆的驾驶行为
                List<List<CarBaseVo>> subList = ListUtil.partition(carBaseVos, BatchLimitConstant.MAX_COUNT_500);
                for (List<CarBaseVo> vos : subList) {
                    alarmDrivingStas.addAll(getAlarmDrivingStaList(vos, req.getStartTime(), req.getEndTime()));
                }
            } else {
                // 抛出版本异常
                throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
            }
        } else {
            //暂时先注释，按道理还需要改造3.19
            if (CollectionUtils.isEmpty(req.getCarIds())){
                Boolean subFlag = req.getSubFlag() == null ? Boolean.FALSE :  req.getSubFlag();
                List<CarBaseVo> carBaseVos = queryAllCarBase(req.getEntId()<= 0?user.getEntId():req.getEntId(), subFlag, Boolean.TRUE);
                req.setCarIds(carBaseVos.stream().map(CarBaseVo::getCarId).collect(Collectors.toList()));
            }
            alarmDrivingStas.addAll(getDriveSta(req.getCarIds(), req.getStartTime(), req.getEndTime()));
        }

        //combined data
        List<List<String>> result = new ArrayList<>();
        String tableHeads = excelHeaderBuilderService.getDriveStaExportTableHeaders(user, req.getStartTime(), req.getEndTime());

        int serialNum = 1;
        for (AlarmDrivingStaVo sta : alarmDrivingStas) {
            List<String> paramArray = Lists.newArrayList(String.valueOf(serialNum++),sta.getMachineName(), sta.getImei(), sta.getSharpturnCount().toString(),
                    sta.getAccelerationCount().toString(), sta.getSlowdownCount().toString());
            result.add(paramArray);
        }

        Integer exportType = req.getExportType() == null ? 1 : req.getExportType();
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        if (exportType == 1) {
            ExportExcelUtils.exportExcelByList(response, tableHeads, DateTimeUtil.getNowTimeyyyyMMdd(), result, false);
        } else {
            ExportPDFUtils.exprotPDFByList(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeads, result, false);
        }

    }

    private List<CarBaseVo> queryAllCarBase(Long entId, Boolean subFlag, Boolean active) {
        RemoteCarsByUserReqDto remoteCarsByUserReqDto = new RemoteCarsByUserReqDto();
        remoteCarsByUserReqDto.setEntId(entId);
        remoteCarsByUserReqDto.setSubFlag(subFlag);
        remoteCarsByUserReqDto.setActive(active);
        List<Long> versionIdList = versionService.getVersionIdListByFunctionId(SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_BEHAVIOR);
        remoteCarsByUserReqDto.setVersionIds(versionIdList);
        List<RemoteCarResDto> remoteCarResDtoList = deviceService.getCarsByUser(remoteCarsByUserReqDto);
        List<Long> entIds = remoteCarResDtoList.stream()
                .map(RemoteCarResDto::getEntId)
                .collect(Collectors.toList());

        List<RemoteEnterpriseDto> remoteUserResDtoList = enterpriseService.getEntListByEntIds(entIds).getData();
        Map<Long, String> userIdNameMap = remoteUserResDtoList.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (oldValue, newValue) -> oldValue));
        return remoteCarResDtoList.stream()
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarBaseVo)
                .peek(carBaseVo -> carBaseVo.setEntName(userIdNameMap.get(carBaseVo.getEntId())))
                .collect(Collectors.toList());
    }

    @Override
    public IPage<MachineAlarm> getByCarIdsAndAlarmTypesPage(List<Long> carIds, List<Integer> alarmTypes, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        Map<String,Object> params=new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("alarmTypes", StringUtil.getListString(alarmTypes));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.getByCarIdsAndAlarmTypesPage(Page.of(pageNO, rowCount), params);
    }

    @Override
    public List<MachineAlarm> getByCarIdsAndAlarmTypes(List<Long> carIds, List<Integer> alarmTypeArray, String startTime, String endTime) {
        Map<String,Object> params=new HashMap<>();
        params.put("carIds", StringUtil.getListStringLong(carIds));
        params.put("alarmTypes", StringUtil.getListString(alarmTypeArray));
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.getByCarIdsAndAlarmTypes(params);
    }

    @Override
    public void add(MachineAlarm machineAlarm) {
        //设置统计用的时间，精确到小时
        Date date = machineAlarm.getAlarmTime();
        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:00:00");
        String format = s.format(date);
        machineAlarm.setStaTime(DateTimeUtil.StringToDateTime(format));
        machineAlarmMapper.add(machineAlarm);
    }

    @Override
    public List<StaGroupAlarmTypeByCarsVo> staGroupAlarmTypeByCars(StaGroupAlarmTypeByCarsDto staGroupAlarmTypeByCarsDto) {
        Map<String, Object> params = new HashMap<>(4);
        params.put("carIds", StringUtil.getListStringLong(staGroupAlarmTypeByCarsDto.getCarIds()));
        params.put("startTime", staGroupAlarmTypeByCarsDto.getStartTime());
        params.put("endTime", staGroupAlarmTypeByCarsDto.getEndTime());
        params.put("alarmTypes", StringUtil.getListString(staGroupAlarmTypeByCarsDto.getAlarmTypes()));
        return machineAlarmMapper.staGroupAlarmTypeByCars(params);
    }

    @Override
    public GetCountByCarIdResDto getCountByCarId(GetCountByCarIdReqDto resDto) {
        return machineAlarmMapper.getCountByCarId(resDto);
    }
    
    @Override
    public JsonResult<List<Long>> getExitCarIds(GetEventListPageDto reqDto) {
        return JsonResponseUtil.succ(machineAlarmMapper.getExitCarIds(reqDto));
    }

    @Override
    public Page<AlarmGroupByCar> queryGroupByCarApi(QueryGroupByCarApiDto queryGroupByCarApiDto) {
        TokenUser user = queryGroupByCarApiDto.getUser();
        List<CarVo> cars = new ArrayList<>();
        Integer count = 1;
        Long carId = null;
        if (user.getUserType() != UserConstant.USER_TYPE_CAR) {
            JsonResult<List<CarVo>> jsonResult = deviceService.queryByEntIdAndGroupIdPage(queryGroupByCarApiDto.getUserId(), queryGroupByCarApiDto.getGroupId(), queryGroupByCarApiDto.getPageSize(), queryGroupByCarApiDto.getPageIndex());
            count = jsonResult.getTotal();
            cars.addAll(jsonResult.getData());
        } else {
            CarVo car = deviceService.getByCarId(queryGroupByCarApiDto.getUserId());
            if (car != null) {
                cars.add(car);
            }
            carId = user.getUserId();
        }

        /**获取用户车辆列表*/
        List<Long> carIds=new ArrayList<>();
        List<AlarmGroupByCar> alarmGroupByCars=new ArrayList<>();

        for(CarVo car:cars){
            String machineName = car.getMachineName();
            carIds.add(car.getCarId());
            alarmGroupByCars.add(new AlarmGroupByCar(car.getCarId(), machineName, new ArrayList<>()));
        }
        if(!carIds.isEmpty() || carId != null){
            long s = System.currentTimeMillis();
            List<AlarmCarStaVo> alarmCarStas=staByCar(user.getEntId(), carId, carIds, queryGroupByCarApiDto.getStartTime(), queryGroupByCarApiDto.getEndTime(), null);
            log.info("查询告警耗时：{}", System.currentTimeMillis() - s);
            if(alarmCarStas.isEmpty()){
                return Page.of(queryGroupByCarApiDto.getPageIndex(), queryGroupByCarApiDto.getPageSize(), count);
            }
            Map<Long, List<AlarmCount>> carIdAlarmMap = new HashMap<>();
            for (AlarmCarStaVo alarmCarSta : alarmCarStas) {
                List<AlarmCount> alarmCounts = carIdAlarmMap.get(alarmCarSta.getCarId());
                if (alarmCounts == null) {
                    alarmCounts = new ArrayList<>();
                }

                alarmCounts.add(new AlarmCount(alarmCarSta.getAlarmType(), alarmCarSta.getAlarmCount()));

                carIdAlarmMap.put(alarmCarSta.getCarId(), alarmCounts);
            }

            Iterator<AlarmGroupByCar> iterator = alarmGroupByCars.iterator();
            AlarmGroupByCar next;
            while (iterator.hasNext()) {
                next = iterator.next();
                next.setAlarmCounts(carIdAlarmMap.get(next.getCarId()));
            }
        }
        Page<AlarmGroupByCar> page = Page.of(queryGroupByCarApiDto.getPageIndex(), queryGroupByCarApiDto.getPageSize(), count);
        page.setRecords(alarmGroupByCars);
        return page;
    }

    @Override
    public Page<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> queryDetailApi(Long carId, List<Integer> alarmTypesArray, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType, String userName) {
        Page<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> page = machineAlarmMapper.queryDetailApi(Page.of(pageNO, rowCount), carId, StringUtil.getListString(alarmTypesArray), startTime, endTime);
        List<com.swd.ljdw.api.pojo.alarm.api.MachineAlarm> machineAlarms = page.getRecords();
        /**校验经纬度*/
        for (com.swd.ljdw.api.pojo.alarm.api.MachineAlarm machineAlarm : machineAlarms) {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(machineAlarm.getAlarmType()) && StringUtil.isNotBlank(machineAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(machineAlarm.getRemark()));
                machineAlarm.setRemark(pathName);
            }
            if (machineAlarm.getLat() != null && machineAlarm.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(machineAlarm.getLat(), machineAlarm.getLon(), mapType);
                machineAlarm.setLatc(coor.getLatc());
                machineAlarm.setLonc(coor.getLonc());
                machineAlarm.setUserName(userName);
            }
            //有附件的报警则查询相关附件
            if(machineAlarm.getAttachmentBatchId() != null){
                List<AttachmentVo> byAttachBatchId = multimediaService.getByAttachBatchId(machineAlarm.getAttachmentBatchId());
                if(!Objects.isNull(byAttachBatchId)){
                    for (int i = 0; i < byAttachBatchId.size(); i++) {
                        AttachmentVo attachment = byAttachBatchId.get(i);
                        //文件名称为.bin结尾
                        boolean binFlag = StringUtil.isNotEmpty(attachment.getPictureName()) && attachment.getPictureName().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN);
                        boolean binUrlFlag = StringUtil.isNotEmpty(attachment.getUrl()) && attachment.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN);
                        boolean urlFlag = StringUtil.isEmpty(attachment.getUrl());
                        //过滤bin文件和url为空的文件
                        if(binFlag || binUrlFlag || urlFlag){
                            byAttachBatchId.remove(i);
                            i--;
                        }
                    }
                    //视频文件排前面
                    Collections.sort(byAttachBatchId, (a1, a2) -> {
                        String url1 = a1.getUrl();
                        String url2 = a2.getUrl();
                        if(StringUtil.isEmpty(url1) || StringUtil.isEmpty(url2)){
                            return 1;
                        }
                        String suffix1 = url1.substring(url1.lastIndexOf(".") + 1);
                        String suffix2 = url2.substring(url2.lastIndexOf(".") + 1);

                        if (suffix1.equals(suffix2)) {
                            return 0;
                        } else if (suffix1.equals("mp4")) {
                            return -1;
                        } else {
                            return 1;
                        }
                    });
                    machineAlarm.setAttachmentList(AttachmentConvertor.INSTANCE.attachmentVoListToAttachmentList(byAttachBatchId));
                }
            }
        }

        return page;
    }
    
    @Override
    public List<MachineAlarmVo> staMachineAlarmByCarsAndType(StaGroupAlarmTypeByCarsDto staGroupAlarmTypeByCarsDto) {
        if (CollectionUtils.isEmpty(staGroupAlarmTypeByCarsDto.getCarIds()) || CollectionUtils.isEmpty(staGroupAlarmTypeByCarsDto.getAlarmTypes())) {
            return new ArrayList<>();
        }
        Map<String, Object> params = new HashMap<>(4);
        params.put("carIds", StringUtil.getListStringLong(staGroupAlarmTypeByCarsDto.getCarIds()));
        params.put("startTime", staGroupAlarmTypeByCarsDto.getStartTime());
        params.put("endTime", staGroupAlarmTypeByCarsDto.getEndTime());
        params.put("alarmTypes", StringUtil.getListString(staGroupAlarmTypeByCarsDto.getAlarmTypes()));
        return machineAlarmMapper.staMachineAlarmByCarsAndType(params);
    }

    @Override
    public List<AlarmCarStaVo> staDrivingByCar(Long carId, String startTime, String endTime) {
        Map<String,Object> params= new HashMap<>();
        params.put("carId", carId);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return machineAlarmMapper.staDrivingByCarId(params);
    }

    @Override
    public List<MachineAlarm> getByCarIdAndTime(Long carId, String startTime, String endTime) {
        return machineAlarmMapper.getByCarIdAndTime(carId, startTime, endTime);
    }
}
