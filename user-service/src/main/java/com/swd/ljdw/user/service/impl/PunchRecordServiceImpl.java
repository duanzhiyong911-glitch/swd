package com.swd.ljdw.user.service.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.PunchRecordConstant;
import com.swd.ljdw.user.convertor.PunchRecordConvertor;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.Point;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import com.swd.ljdw.user.entity.pojo.vo.WorkTimeVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.PunchRecordDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.ListUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;


/**
 *
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
@Slf4j
@Service("punchRecordService")
public class PunchRecordServiceImpl implements PunchRecordService {

    @Autowired
    private PunchRecordDao punchRecordDao;

    @Autowired
    private CarService carService;

    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private MapService mapService;

    @Autowired
    private UserService userService;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private PunchTimeRuleService punchTimeRuleService;

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-01 14:51:46
     * @param params
     * @param subFlag
     * @param name
     */
    @Override
    public List<PunchRecord> getList(Map<String, Object> params, Boolean addressFlag, Integer mapType, Boolean subFlag, String name, TokenUser user){
        List<PunchRecord> list = punchRecordDao.getList(params);
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        Set<String> imeis = new HashSet<>();
        list.forEach(item -> imeis.add(item.getImei()));
        List<CarDto> carDtos = carService.getByImeis(new ArrayList<>(imeis));
        Map<String, String> carNameMap = new HashMap<>();
        Map<String, Long> imeiCarIdMap = new HashMap<>();
        Map<Long, Long> carIdEntIdMap = new HashMap<>();
        Set<Long> entIds = Sets.newHashSet();
        Map<Long, String> entNameMap = new HashMap<>();
        carDtos.forEach(car -> {
            carNameMap.put(car.getImei(), car.getMachineName());
            imeiCarIdMap.put(car.getImei(), car.getCarId());
            entIds.add(car.getEntId());
            carIdEntIdMap.put(car.getCarId(), car.getEntId());
        });
        mapType = mapType == null ? MapConstant.MAP_BAIDU : mapType;
        addressFlag = addressFlag == null ? Boolean.FALSE : addressFlag;
        this.calibrateOffSet(list, mapType);
        List<Enterprise> enpterpriseList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(entIds)){
            enpterpriseList = enterpriseService.getEnterpriseList(new ArrayList<>(entIds));
        }
        entNameMap = enpterpriseList.stream().collect(Collectors.toMap(Enterprise::getEntId, Enterprise::getEntName));
        
        if (list.size() > 2000) {
            list = getByMulti(list, addressFlag, carNameMap, imeiCarIdMap, carIdEntIdMap, entNameMap, user.getLang());
        } else {
            Map<String, String> addRessMap = new HashMap<>((int)(list.size()/0.75 +1));
            fillRecordInfo(addressFlag, carNameMap, imeiCarIdMap, carIdEntIdMap, entNameMap, addRessMap, list, user.getLang());
        }
        // TODO 需求不明确，打卡状态纠正
//        List<PunchTimeRule> timeRules = punchTimeRuleService.getByImeis(imeis);
//        Map<String, List<PunchTimeRule>> punchMap = timeRules.stream()
//                .collect(Collectors.groupingBy(PunchTimeRule::getImei));
//        list.stream().forEach(record->{record.setState(PunchTimeRuleUtils.getPunchStatus(punchMap.get(record.getImei()), record.getPunchTime()));});
        return list;
    }

    private List<PunchRecord> getByMulti(List<PunchRecord> list, Boolean addressFlag, Map<String, String> carNameMap, Map<String, Long> imeiCarIdMap, Map<Long, Long> carIdEntIdMap, Map<Long, String> entNameMap, String lang) {
        Map<String, String> addRessMap = new ConcurrentHashMap<>((int) (list.size() / 0.75 + 1));
        int threadNums = getThreadNums(list.size());
        int count = list.size() / threadNums;
        List<List<PunchRecord>> subList = ListUtils.subList(list, count);
        CountDownLatch countDownLatch = new CountDownLatch(subList.size());
        for (List<PunchRecord> records : subList) {
            new Thread(() -> {
                log.info("逆向地址解析线程 = {} 启动", Thread.currentThread().getName());
                fillRecordInfo(addressFlag, carNameMap, imeiCarIdMap, carIdEntIdMap, entNameMap, addRessMap, records, lang);
                countDownLatch.countDown();
            }).start();
        }
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.error("--------- 分批处理打卡统计逆向地址解析失败 ---------");
            e.printStackTrace();
        }
        list = new ArrayList<>(list.size());
        for (List<PunchRecord> records : subList) {
            list.addAll(records);
        }
        return list;
    }
    
    private void fillRecordInfo(Boolean addressFlag, Map<String, String> carNameMap, Map<String, Long> imeiCarIdMap, Map<Long, Long> carIdEntIdMap, Map<Long, String> entNameMap, Map<String, String> addRessMap, List<PunchRecord> records, String lang) {
        for (PunchRecord record : records) {
            if (addressFlag) {
                getAddress(addRessMap, record);
            } else {
                String address = PlatformConstant.foreignURL + record.getLat() + "," + record.getLon();
                // 增加地址解析结果判断
                if (lang.contains("CN")) {//国内
                    address = PlatformConstant.interiorURL + PlatformConstant.latStr + record.getLat() + "&" + PlatformConstant.lngStr + record.getLon();
                }
                record.setAddress(address);
            }
            record.setMachineName(carNameMap.get(record.getImei()));
            record.setCarId(imeiCarIdMap.get(record.getImei()));
            record.setName(Optional.ofNullable(entNameMap.get(carIdEntIdMap.get(record.getCarId()))).orElse(""));
        }
    }
    
    @Override
    public Integer getListCount(Map<String, Object> params){
        return  punchRecordDao.getListCount(params);
    }

    @Override
    public void update(RemotePunchRecordDto punchRecord){
        punchRecordDao.update(PunchRecordConvertor.INSTANCE.remoteDtoToPo(punchRecord));
    }

    @Override
    public PunchRecord selectById(Long recordId){
        return punchRecordDao.selectById(recordId);
    }

    @Override
    public void insert(RemotePunchRecordDto punchRecord){
         punchRecordDao.insert(PunchRecordConvertor.INSTANCE.remoteDtoToPo(punchRecord));
    }

    @Override
    public void removeByIds(List<Long> recordIds){
         punchRecordDao.removeByIds(recordIds);
    }

    @Override
    public List<PunchRecord> getListByImei(String imei, String startTime, String endTime, Integer timeZoneSecond) {


        Map<String, Object> map = new HashMap<>();
        map.put("imei", imei);
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        map.put("timeZoneSecond", timeZoneSecond);
        return punchRecordDao.getListByImei(map);
    }

    @Override
    public List<PunchRecord> getListByImeiList(List<String> imeiList, String startTime, String endTime, Integer timeZoneSecond) {

        Map<String, Object> map = new HashMap<>();
        map.put("imeiList", imeiList);
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        map.put("timeZoneSecond", timeZoneSecond);
        return punchRecordDao.getListByImeiList(map);
    }

    @Override
    public List<WorkTimeVo> getWorkTimes(String imei, String startTime, String endTime, Integer timeZoneSecond) {

        List<PunchRecord> punchRecords = this.getListByImei(imei, startTime, endTime, timeZoneSecond);
        if (punchRecords.size() < 2) {
            return Collections.emptyList();
        }

        String localStart = DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond);
        String localEnd = DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond);
        List<String> betweenDates = DateTimeUtil.getBetweenDates(localStart, localEnd);
        Map<String, Long> workTime = new HashMap<>((int) (betweenDates.size() / 0.75) + 1);
        betweenDates.forEach(day -> workTime.put(day, 0L));

        String currDay = punchRecords.get(0).getPunchTime().substring(0, 10);
        //按日期切割
        List<List<PunchRecord>> recordList = new ArrayList<>(betweenDates.size());
        List<PunchRecord> recordByDay = new ArrayList<>();
//        int changeCount = 0;
        for (PunchRecord record : punchRecords) {
            String tempDay = record.getPunchTime().substring(0, 10);
            if (currDay.equals(tempDay)) {
                recordByDay.add(record);
            } else {
//                changeCount++;
                currDay = tempDay;
                recordList.add(recordByDay);
                recordByDay = Lists.newArrayList(record);
            }
        }
        //补最后一个
        if (recordByDay.size() > 0) {
            recordList.add(recordByDay);
        }

        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);
        try {
            for (List<PunchRecord> recordDays : recordList) {
                if (recordDays.size() == 1) {
                    continue;
                }

                PunchRecord preRecord = recordDays.get(0);
                PunchRecord currRecord;
                String curDays = preRecord.getPunchTime().substring(0, 10);

                //第一个是否上班卡（缺卡）
                long totalTime = 0;
                long preTime = sdf.parse(preRecord.getPunchTime()).getTime();
                long curTime;
                for (int i = 1; i < recordDays.size(); i++) {
                    currRecord = recordDays.get(i);
                    curTime = sdf.parse(currRecord.getPunchTime()).getTime();
                    //1. 第一个为下班打卡 (早退)
                    if (i == 1 && preRecord.getType() == PunchRecordConstant.workTypeEnum.OFF_WORK.getCode()) {
                        preTime = curTime;
                        preRecord = currRecord;
                        continue;
                    }

                    //2. 连续打卡
                    if (preRecord.getType().equals(currRecord.getType())) {
                        //2.1 连续下班卡 _补时间差
                        if (preRecord.getType() == PunchRecordConstant.workTypeEnum.OFF_WORK.getCode() && totalTime > 0){
                            totalTime += curTime - preTime;
                        }
                        continue;
                    }
                    //正常上下班
                    if (preRecord.getType() == PunchRecordConstant.workTypeEnum.ON_WORK.getCode()
                            && currRecord.getType() == PunchRecordConstant.workTypeEnum.OFF_WORK.getCode()) {
                        totalTime += curTime - preTime;
                        preRecord = currRecord;
                        preTime = curTime;
                        continue;
                    }

                    preRecord = currRecord;
                    preTime = curTime;
                }
                workTime.put(curDays, totalTime);
            }
        } catch (ParseException e) {
            e.printStackTrace();
            throw new BaseException(SourceErrorType.SERVICE);
        }

        List<WorkTimeVo> workTimeVos = new ArrayList<>(betweenDates.size());
        for (Map.Entry<String, Long> entry : workTime.entrySet()) {
            long tempSecond = entry.getValue() / 1000;
            workTimeVos.add(new WorkTimeVo(entry.getKey(), tempSecond));
        }
        if (workTimeVos.size() > 0) {
            Collections.sort(workTimeVos, (o1, o2) -> DateTimeUtil.localDateIsBefore(o1.getWorkDay(), o2.getWorkDay()) ? -1 : 1);
        }
        return workTimeVos;
    }

    @Override
    public List<PunchRecord> getByTop(Integer topSize) {
        List<PunchRecord> list = punchRecordDao.getByTop(topSize);
        Integer mapType = MapConstant.MAP_BAIDU;

        this.calibrateOffSet(list, mapType);

        if (list.size() > 2000) {
            Map<String, String> addRessMap = new ConcurrentHashMap<>((int)(list.size()/0.75 +1));
            int threadNums = getThreadNums(list.size());
            int count = list.size() / threadNums;
            List<List<PunchRecord>> subList = ListUtils.subList(list, count);
            CountDownLatch countDownLatch = new CountDownLatch(subList.size());
            for (List<PunchRecord> records : subList) {
                new Thread(() -> {
                    getAddress(addRessMap, records);
                    countDownLatch.countDown();
                }).start();
            }

            try {
                countDownLatch.await();
            } catch (InterruptedException e) {
                log.error("--------- 分批处理打卡统计逆向地址解析失败 ---------");
                e.printStackTrace();
            }
            List<PunchRecord> result = new ArrayList<>();
            for (List<PunchRecord> records : subList) {
                result.addAll(records);
            }
            return result;
        }

        Map<String, String> addRessMap = new HashMap<>((int)(list.size()/0.75 +1));
        getAddress(addRessMap, list);
        return list;
    }
    
    private void getAddress(Map<String, String> addRessMap, List<PunchRecord> records) {
        for (PunchRecord record : records) {
            getAddress(addRessMap, record);
        }
    }
    
    private void getAddress(Map<String, String> addRessMap, PunchRecord record) {
        String key = record.getLonc() + "_" + record.getLatc();
        if (addRessMap.containsKey(key)) {
            record.setAddress(addRessMap.get(key));
        } else {
            String address = mapService.getAddress(record.getLon(), record.getLat());
            addRessMap.put(key, address == null ? " " : address);
            record.setAddress(address);
        }
    }
    
    @Override
    public List<PunchRecord> getTaskByPage(Map<String, Object> params, TimeRangePageDto page) {
        Map<String, Object> map = new HashMap<>();
        map.put("pageSize", page.getPageSize());
        map.put("offset", page.getOffset());
        params.putAll(map);
        List<PunchRecord> list = punchRecordDao.getTaskByPage(params);
        this.calibrateOffSet(list, MapConstant.MAP_BAIDU);
        return list;
    }

    private int getThreadNums(int size) {
        if (size < 3000) {
            return 6;
        } else if (size < 5000) {
            return 8;
        } else if (size < 10000) {
            return 10;
        } else if (size < 15000) {
            return 12;
        } else if (size > 16000) {
            return 16;
        }
        return 6;
    }


    /**
     * 经纬度校准
     * @author saiuna
     * @Date: 2021/4/2  14:23
     */
    private void calibrateOffSet( List<PunchRecord> punchRecords,  Integer mapType) {
        DecimalFormat df = new DecimalFormat( "#.######");
        for (PunchRecord record : punchRecords) {
            Point p = calibrateService.calibrateOffSet(record.getLon(), record.getLat(), mapType);
            record.setLonc(Double.parseDouble(df.format(p.getX())));
            record.setLatc(Double.parseDouble(df.format(p.getY())));
        }
    }

    @Override
    public RemotePunchRecordVo getLatestRecord(String imei) {
        PunchRecord punchRecord = punchRecordDao.getLatestRecord(imei);
        return PunchRecordConvertor.INSTANCE.poToRemoteVo(punchRecord);
    }


}