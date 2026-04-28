package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.convertor.AccHistoryConvertor;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.pojo.AccStaRequestDto;
import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.device.entity.pojo.AccTotalTimeRequestDto;
import com.swd.ljdw.device.entity.pojo.statussta.AccGroupByCarState;
import com.swd.ljdw.device.entity.po.AccHistory;
import com.swd.ljdw.device.mapper.core.AccHistoryDao;
import com.swd.ljdw.device.service.AccHistoryService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service("accHistoryService")
public class AccHistoryServiceImpl implements AccHistoryService {
    @Autowired(required = false)
    private AccHistoryDao accHistoryDao;
    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;

    @Override
    public List<AccHistoryDto> query(Long carId, Integer state, String startTime, String endTime, Integer rowCount, Integer pageNO, Long entId) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        List<AccHistory> accList = Lists.newArrayList();
        Map<String, Object> params = new HashMap<>(6);
        params.put("state", state);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        if (Objects.nonNull(rowCount) && Objects.nonNull(pageNO)){
            params.put("rowCount", rowCount);
            params.put("rowIndex", rowCount * (pageNO - 1));
        }
        if (carId != null || UserUtils.singleDevice(tokenUser)){
            if (UserUtils.singleDevice(tokenUser)){
                carId = tokenUser.getUserId();
            }
            String imei = carService.getImei(carId);
            params.put("imei", imei);
            accList = accHistoryDao.query(params);
        } else {
            params.put("entId", Objects.nonNull(entId) ? entId : tokenUser.getEntId());
            accList = accHistoryDao.queryByEntId(params);
        }
        List<AccHistoryDto> accHistoryDtoList = AccHistoryConvertor.INSTANCE.saveDtoFromPo(accList);
        if (accHistoryDtoList == null || accHistoryDtoList.isEmpty()) {
            return accHistoryDtoList;
        }
        AccHistoryDto accHis = accHistoryDtoList.get(0);
        Long pointDtLong = DateTimeUtil.StringToDateTime(accHis.getPointDt()).getTime();
        Long startTimeLong = DateTimeUtil.StringToDateTime(startTime).getTime();
        long intervalTimeLong = (pointDtLong - startTimeLong) / 1000;
        Integer intervalTime = (int) intervalTimeLong;
        if (accHis.getTime() > intervalTime) {
            accHis.setTime(intervalTime);
        }
        return accHistoryDtoList;
    }

    @Override
    public List<AccHistoryDto> queryFeign(Long carId, Integer state, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        String imei = carService.getImei(carId);
        Map<String, Object> params = new HashMap<>(6);
        params.put("imei", imei);
        params.put("state", state);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        List<AccHistory> accList = accHistoryDao.query(params);
        List<AccHistoryDto> accHistoryDtoList = AccHistoryConvertor.INSTANCE.saveDtoFromPo(accList);
        if (accHistoryDtoList == null || accHistoryDtoList.isEmpty()) {
            return accHistoryDtoList;
        }
        AccHistoryDto accHis = accHistoryDtoList.get(0);
        Long pointDtLong = DateTimeUtil.StringToDateTime(accHis.getPointDt()).getTime();
        Long startTimeLong = DateTimeUtil.StringToDateTime(startTime).getTime();
        long intervalTimeLong = (pointDtLong - startTimeLong) / 1000;
        Integer intervalTime = (int) intervalTimeLong;
        if (accHis.getTime() > intervalTime) {
            accHis.setTime(intervalTime);
        }
        return accHistoryDtoList;
    }

    @Override
    public List<AccHistoryDto> query(AccStaRequestDto accStaRequestDto) {
        Long entId = accStaRequestDto.getEntId();
        Integer state = accStaRequestDto.getState();
        String startTime = accStaRequestDto.getStartTime();
        String endTime = accStaRequestDto.getEndTime();
        Long carId = accStaRequestDto.getCarId();
        Integer rowCount = accStaRequestDto.getPageSize();
        Integer pageNO = accStaRequestDto.getPageIndex();
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        List<AccHistory> accList = Lists.newArrayList();
        Map<String, Object> params = new HashMap<>(6);
        params.put("state", state);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        if (Objects.nonNull(rowCount) && Objects.nonNull(pageNO)){
            params.put("rowCount", rowCount);
            params.put("rowIndex", rowCount * (pageNO - 1));
        }
        if (carId != null || UserUtils.singleDevice(tokenUser)){
            if (UserUtils.singleDevice(tokenUser)){
                carId = tokenUser.getUserId();
            }
            String imei = carService.getImei(carId);
            params.put("imei", imei);
            accList = accHistoryDao.query(params);
        } else if (entId != null){
            params.put("entId", entId);
            accList = accHistoryDao.queryByEntId(params);
        } else {
            params.put("entId", tokenUser.getEntId());
            accList = accHistoryDao.queryByEntId(params);
        }
        List<AccHistoryDto> accHistoryDtoList = AccHistoryConvertor.INSTANCE.saveDtoFromPo(accList);
        if (accHistoryDtoList == null || accHistoryDtoList.isEmpty()) {
            return accHistoryDtoList;
        }
        AccHistoryDto accHis = accHistoryDtoList.get(0);
        Long pointDtLong = DateTimeUtil.StringToDateTime(accHis.getPointDt()).getTime();
        Long startTimeLong = DateTimeUtil.StringToDateTime(startTime).getTime();
        long intervalTimeLong = (pointDtLong - startTimeLong) / 1000;
        Integer intervalTime = (int) intervalTimeLong;
        if (accHis.getTime() > intervalTime) {
            accHis.setTime(intervalTime);
        }
        return accHistoryDtoList;
    }

    @Override
    public Integer queryCount(Long carId, Integer state, String startTime, String endTime) {
        String imei = carService.getImei(carId);
        Map<String, Object> params = new HashMap<>(4);
        params.put("imei", imei);
        params.put("state", state);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return accHistoryDao.queryCount(params);
    }

    @Override
    public List<AccGroupByCarSta> staByCars(List<CarDto> carDtoList, String startTime, String endTime) {
        List<AccGroupByCarSta> accGroupByCarStaList = new ArrayList<>();
        Map<String, AccGroupByCarSta> imeiAccStaMap = new HashMap<>(carDtoList.size() + 1);
        List<String> imeiList = new ArrayList<>();
        for (CarDto carDto : carDtoList) {
            AccGroupByCarSta accGroupByCarSta = new AccGroupByCarSta(carDto.getCarId(), carDto.getMachineName(), 0, 0);
            accGroupByCarStaList.add(accGroupByCarSta);
            imeiAccStaMap.put(carDto.getImei(), accGroupByCarSta);
            imeiList.add(carDto.getImei());
        }

        List<AccGroupByCarState> accGroupByCarStates = staByCar(imeiList, startTime, endTime);
        for (AccGroupByCarState accGroupByCarState : accGroupByCarStates) {
            AccGroupByCarSta accGroupByCarSta = imeiAccStaMap.get(accGroupByCarState.getImei());
            if (accGroupByCarSta != null) {
                if (accGroupByCarState.getState() == 1) {
                    accGroupByCarSta.setAccOnCount(accGroupByCarState.getCountTime());
                } else {
                    accGroupByCarSta.setAccOffCount(accGroupByCarState.getCountTime());
                }
            }
        }

        return accGroupByCarStaList;
    }

    @Override
    public List<AccGroupByCarState> staByCar(List<String> imeis, String startTime, String endTime) {
        Map<String, Object> params = new HashMap<>(3);
        params.put("imeis", StringUtil.getArrayListString(imeis));
        params.put("startTime", startTime);
        params.put("endTime", endTime);

        return accHistoryDao.staByCar(params);
    }

    @Override
    public void insertBatch(List<AccHistory> accHisList) {
        Map<String, Object> params = new HashMap<>(1);
        params.put("list", accHisList);
        accHistoryDao.insertBatch(params);
    }

    @Override
    public void accHisProcess() {
        Long size = redisService.listSize(RedisConstant.ACC_HIS_CACHE);
        if (size == null || size == 0) {
            log.info("无acc his cache需要处理");
            return;
        }
        log.info("acc his cache需要处理数据量={}", size);

        int sectionCount = size.intValue() / RedisConstant.BATCH_SIZE_VALUE + 1;
        for (int i = 1; i <= sectionCount; i++) {
            List<AccHistory> accHisList = redisService.popLeftBatch(RedisConstant.ACC_HIS_CACHE, RedisConstant.BATCH_SIZE_VALUE, AccHistory.class);
            if (accHisList == null || accHisList.isEmpty()) {
                break;
            }
            try {
                insertBatch(accHisList);
                log.debug("acc状态历史批量入库数【{}】", accHisList.size());
            } catch (Exception e) {
                log.error("acc状态历史批量入库错误,数据{},异常{}", accHisList, e);
            }
        }
    }

    @Override
    public Long queryAccTotalTime(AccTotalTimeRequestDto requestDto){
        Long entId = 0L;
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        if (requestDto.getCarId() != null|| UserUtils.singleDevice(tokenUser)) {
            if (UserUtils.singleDevice(tokenUser)){
                requestDto.setCarId(tokenUser.getUserId());
            }
            String imei = carService.getImei(requestDto.getCarId());
            List<String> imeiList = new ArrayList<>();
            imeiList.add(imei);
            Map<String,Object> params = new HashMap<>(imeiList.size());
            params.put("imeiList", imeiList);
            // 打火总时长 只统计打火的
            params.put("state", 1);
            params.put("startTime", requestDto.getStartTime());
            params.put("endTime", requestDto.getEndTime());
            return accHistoryDao.sumAccTotalTimeByImeiList(params);
        } else if (requestDto.getEntId() == null){
            entId = tokenUser.getEntId();
        } else {
            entId = requestDto.getEntId();
        }
        Map<String,Object> params = new HashMap<>();
        params.put("entId", entId);
        // 打火总时长 只统计打火的
        params.put("state", 1);
        params.put("startTime", requestDto.getStartTime());
        params.put("endTime", requestDto.getEndTime());
        return accHistoryDao.sumAccTotalTimeByEntId(params);
    }

    @Override
    public Integer queryCountByImeiList(AccStaRequestDto accStaRequestDto) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        if (accStaRequestDto.getCarId() != null|| UserUtils.singleDevice(tokenUser)) {
            if (UserUtils.singleDevice(tokenUser)){
                accStaRequestDto.setCarId(tokenUser.getUserId());
            }
            String imei = carService.getImei(accStaRequestDto.getCarId());
            List<String> imeiList = new ArrayList<>();
            imeiList.add(imei);
            Map<String,Object> params = new HashMap<>(imeiList.size());
            params.put("imeiList", imeiList);
            params.put("state", accStaRequestDto.getState());
            params.put("startTime", accStaRequestDto.getStartTime());
            params.put("endTime", accStaRequestDto.getEndTime());
            return accHistoryDao.queryCountByImeiList(params);
        } else {
            Long entId = Objects.nonNull(accStaRequestDto.getEntId()) ? accStaRequestDto.getEntId() : tokenUser.getEntId();
            Map<String,Object> params = new HashMap<>();
            params.put("entId", entId);
            params.put("state", accStaRequestDto.getState());
            params.put("startTime", accStaRequestDto.getStartTime());
            params.put("endTime", accStaRequestDto.getEndTime());
            return accHistoryDao.queryCountByEntId(params);
        }
    }
}