package com.swd.ljdw.location.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.pojo.BluetoothPosition;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.FuelTankTypeEnum;
import com.swd.ljdw.location.convertor.BluetoothPositionConvertor;
import com.swd.ljdw.location.entity.dto.business.OilVolumeRes;
import com.swd.ljdw.location.entity.dto.mileage.MileageDayStaFullInfoDto;
import com.swd.ljdw.location.entity.dto.mileage.MileageDto;
import com.swd.ljdw.location.entity.po.OilVolumeAnalysis;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.location.entity.vo.TotalFuelConsumption;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.mapper.tdengine.BluetoothPositionTdengineDao;
import com.swd.ljdw.location.mapper.tdengine.PositionTdengineDao;
import com.swd.ljdw.location.service.*;
import com.swd.ljdw.location.util.DistanceStaUtil;
import com.swd.ljdw.location.util.OilStatisticsHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OilVolumeServiceImpl implements OilVolumeService {

    private final OilVolumeAnalysisService oilVolumeAnalysisService;
    private final OilStatisticsHandler oilStatisticsHandler;
    private final RedisService redisService;
    private final RemoteCarBluetoothService remoteCarBluetoothService;
    private final BluetoothPositionTdengineDao bluetoothPositionTdengineDao;
    private final CarService carService;
    private final PositionTdengineDao positionTdengineDao;
    private final CalibrateService calibrateService;

    /**
     * 获取设备总油耗
     *
     * @param imei
     * @param startTime
     * @param endTime
     * @param mapType
     * @return
     */
    @Override
    public TotalFuelConsumption getTotalFuelConsumption(String imei, String startTime, String endTime, Integer mapType) {
        TotalFuelConsumption totalFuelConsumption = new TotalFuelConsumption();

        CarDto car = carService.getByImei(imei);
        mapType = mapType == null ? MapConstant.MAP_BAIDU : mapType;

        Map<String, Object> lastPosParams = new HashMap<>();
        lastPosParams.put("imei", imei);
        lastPosParams.put("endTime", endTime);
        lastPosParams.put("pageSize", 1);
        // 查询最后一个点
        List<Position> findPositions = new ArrayList<>();
        try {
            // 查询最后一个点
            findPositions =  positionTdengineDao.getCertainTimePosition(lastPosParams);
        } catch (Exception e){
            log.error("getCertainTimePosition error,imei:{}", imei, e);
        }

        if (CollectionUtils.isEmpty(findPositions)){
            totalFuelConsumption.setImei(imei);
            totalFuelConsumption.setTotalFuelConsumption(0.0D);
            return totalFuelConsumption;
        }

        Position position = findPositions.get(0);

        // 查询油量归档数据
        LambdaQueryWrapper<OilVolumeAnalysis> queryWrapper = Wrappers.lambdaQuery(OilVolumeAnalysis.class);
        queryWrapper.eq(OilVolumeAnalysis::getCarId, car.getCarId())
                .ge(OilVolumeAnalysis::getPointDt, startTime)
                .le(OilVolumeAnalysis::getPointDt, endTime)
                .orderByAsc(OilVolumeAnalysis::getPointDt);
        List<OilVolumeAnalysis> list = oilVolumeAnalysisService.list(queryWrapper);
        String lastVolumeDt = !list.isEmpty() ? list.get(list.size() - 1).getPointDt() : startTime;

        // 校准当前油量，最新上传点位时间晚于归档最后的时间
        if (DateTimeUtil.compare_date(lastVolumeDt, position.getPointDt())) {
            log.info("查询时间晚于归档时间, 需从tdengine库中寻找剩余点位拼接");
            // 判断是否是蓝牙设备
            Set<String> keys = redisService.members(RedisConstant.getDeviceEnableBluetoothKey(imei));
            boolean isbluetooth = isbluetoothDevices(car, keys);
            // 蓝牙设备数据查询
            if (isbluetooth) {
                List<CarBluetoothDTO> enableBluetoothListByCarIdAndBizTypes = remoteCarBluetoothService.getEnableBluetoothListByCarIdAndBizTypes(car.getCarId(),
                        Arrays.asList(BluetoothBizType.AUXILIARY_FUEL_TANK.getType(), BluetoothBizType.MAIN_FUEL_TANK.getType()));
                List<String> macs = enableBluetoothListByCarIdAndBizTypes.stream().map(CarBluetoothDTO::getMac).collect(Collectors.toList());
                Map<Integer, String> bizTypeMacMap = enableBluetoothListByCarIdAndBizTypes.stream().collect(Collectors.toMap(CarBluetoothDTO::getBizType, CarBluetoothDTO::getMac));
                String auxMac = bizTypeMacMap.get(BluetoothBizType.AUXILIARY_FUEL_TANK.getType());
                String mainMac = bizTypeMacMap.get(BluetoothBizType.MAIN_FUEL_TANK.getType());
                if (CollectionUtils.isNotEmpty(macs)) {
                    HashMap<String, Object> params = new HashMap<>();
                    params.put("macs", getArrayListMacString(macs));
                    params.put("startTime", lastVolumeDt);
                    params.put("endTime", endTime);
                    params.put("mapType", mapType);
                    params.put("imei", car.getImei());
                    List<BluetoothPosition> byMacsAndTime = bluetoothPositionTdengineDao.getByMacsAndTime(params);
                    Map<String, List<BluetoothPosition>> posList = byMacsAndTime.stream()
                            .peek(bluetoothPosition -> {
                                if (bluetoothPosition.getMac().equals(mainMac)) {
                                    bluetoothPosition.setFuelTankType(FuelTankTypeEnum.MAIN_FUEL_TANK.getType());
                                } else {
                                    bluetoothPosition.setFuelTankType(FuelTankTypeEnum.DROP_TANKS.getType());
                                }
                            }).collect(Collectors.groupingBy(BluetoothPosition::getMac));
                    List<BluetoothPosition> auxPositions = posList.get(auxMac);
                    List<BluetoothPosition> mainPositions = posList.get(mainMac);
                    // 蓝牙设备主副油箱数据互补,去重
                    List<BluetoothPosition> mainAndAuxiliaryTanksAreCombined = oilStatisticsHandler.bluetoothMainAndAuxiliaryTanksAreCombined(mainPositions, auxPositions);
                    List<Position> newTrackPositions = BluetoothPositionConvertor.INSTANCE.toPositionList(mainAndAuxiliaryTanksAreCombined);
                    OilVolumeAnalysisRes oilVolumeAnalyses = oilStatisticsHandler.getOilVolumeAnalyses(newTrackPositions, car);
                    List<OilVolumeAnalysis> curCollect = oilVolumeAnalyses.getCurCollect();
                    if (curCollect != null && !curCollect.isEmpty()) {
                        list.addAll(curCollect);
                    }
                }
            } else {
                List<Position> newTrackPositions = getByImeiAndTime(imei, lastVolumeDt, endTime, mapType);
                OilVolumeAnalysisRes oilVolumeAnalyses = oilStatisticsHandler.getOilVolumeAnalyses(newTrackPositions, car);
                List<OilVolumeAnalysis> curCollect = oilVolumeAnalyses.getCurCollect();
                if (curCollect != null && !curCollect.isEmpty()) {
                    list.addAll(curCollect);
                }
            }
        }

        // 过滤油量为 0 的统计记录
        List<OilVolumeAnalysis> volumeAnalyses = list.stream()
                .filter(item -> !Objects.isNull(item.getOil()) && item.getOil() != 0)
                .distinct()
                .map(item -> {
                    // 创建新的 OilVolumeAnalysis 对象并设置转换后的日期
                    OilVolumeAnalysis newItem = new OilVolumeAnalysis();
                    BeanUtils.copyProperties(item, newItem);
                    return newItem;
                })
                .collect(Collectors.toList());

        Map<Integer, List<OilVolumeAnalysis>> groupedByFuelTankType = volumeAnalyses.stream()
                .collect(Collectors.groupingBy(OilVolumeAnalysis::getFuelTankType));
        // 主油箱数据异步任务
        CompletableFuture<OilVolumeRes> mainFuelTankFuture = CompletableFuture.supplyAsync(() -> {
            List<OilVolumeAnalysis> mainFuelTankList = groupedByFuelTankType
                    .getOrDefault(FuelTankTypeEnum.MAIN_FUEL_TANK.getType(), Collections.emptyList());
            return oilStatisticsHandler.getRefuelingIntervalRes(mainFuelTankList);
        });

        // 副油箱数据异步任务
        CompletableFuture<OilVolumeRes> dropTanksFuture = CompletableFuture.supplyAsync(() -> {
            List<OilVolumeAnalysis> dropTanksList = groupedByFuelTankType
                    .getOrDefault(FuelTankTypeEnum.DROP_TANKS.getType(), Collections.emptyList());
            return oilStatisticsHandler.getRefuelingIntervalRes(dropTanksList);
        });
        // 等待所有异步任务完成
        CompletableFuture<?> allOf = CompletableFuture.allOf(mainFuelTankFuture, dropTanksFuture);

        List<List<OilVolumeAnalysis>> stealOilSection = new ArrayList<>();
        try {
            // 等待所有异步任务完成
            allOf.get();
            // 获取主油箱结果
            OilVolumeRes oilStatisticsRes = mainFuelTankFuture.get();
            // 获取副油箱结果（如果副油箱任务存在）
            OilVolumeRes dropTanksStatisticsRes = dropTanksFuture.get();
            // 合并主副油箱减油区间
            stealOilSection.addAll(oilStatisticsRes.getStealOilSection());
            stealOilSection.addAll(dropTanksStatisticsRes.getStealOilSection());
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error while processing oil volume analysis", e);
        }
        // 获取总油耗
        double oilConsumption = oilStatisticsHandler.getOilConsumption(stealOilSection);


        totalFuelConsumption.setImei(imei);
        totalFuelConsumption.setTotalFuelConsumption(oilConsumption);
        return totalFuelConsumption;
    }


    /**
     * 获取每日油耗
     *
     * @param carId
     * @param startTime
     * @param endTime
     * @param timeZoneSecond
     * @return
     */
    @Override
    public Map<String, Double> getDailyFuelConsumption(Long carId, String startTime, String endTime, Integer timeZoneSecond) {

        // 查询油量统计归档表
        LambdaQueryWrapper<OilVolumeAnalysis> queryWrapper = Wrappers.lambdaQuery(OilVolumeAnalysis.class);
        queryWrapper.eq(OilVolumeAnalysis::getCarId, carId)
                .ge(OilVolumeAnalysis::getPointDt, startTime)
                .le(OilVolumeAnalysis::getPointDt, endTime)
                .orderByAsc(OilVolumeAnalysis::getPointDt);
        List<OilVolumeAnalysis> list = oilVolumeAnalysisService.list(queryWrapper);
        // 过滤油量为 0 的统计记录
        List<OilVolumeAnalysis> volumeAnalyses = list.stream()
                .filter(item -> !Objects.isNull(item.getOil()) && item.getOil() != 0)
                .collect(Collectors.toList());

        Map<Integer, List<OilVolumeAnalysis>> groupedByFuelTankType = volumeAnalyses.stream()
                .collect(Collectors.groupingBy(OilVolumeAnalysis::getFuelTankType));

        // 主油箱数据异步任务
        CompletableFuture<OilVolumeRes> mainFuelTankFuture = CompletableFuture.supplyAsync(() -> {
            List<OilVolumeAnalysis> mainFuelTankList = groupedByFuelTankType
                    .getOrDefault(FuelTankTypeEnum.MAIN_FUEL_TANK.getType(), Collections.emptyList());
            return oilStatisticsHandler.getRefuelingIntervalRes(mainFuelTankList);
        });

        // 副油箱数据异步任务
        CompletableFuture<OilVolumeRes> dropTanksFuture = CompletableFuture.supplyAsync(() -> {
            List<OilVolumeAnalysis> dropTanksList = groupedByFuelTankType
                    .getOrDefault(FuelTankTypeEnum.DROP_TANKS.getType(), Collections.emptyList());
            return oilStatisticsHandler.getRefuelingIntervalRes(dropTanksList);
        });

        // 等待所有异步任务完成
        CompletableFuture<?> allOf = CompletableFuture.allOf(mainFuelTankFuture, dropTanksFuture);

        List<List<OilVolumeAnalysis>> stealOilSection = new ArrayList<>();
        try {
            // 等待所有异步任务完成
            allOf.get();
            // 获取主油箱结果
            OilVolumeRes oilStatisticsRes = mainFuelTankFuture.get();
            // 获取副油箱结果（如果副油箱任务存在）
            OilVolumeRes dropTanksStatisticsRes = dropTanksFuture.get();
            // 合并主副油箱减油区间
            stealOilSection.addAll(oilStatisticsRes.getStealOilSection());
            stealOilSection.addAll(dropTanksStatisticsRes.getStealOilSection());
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Error while processing oil volume analysis", e);
        }

        Map<String, Double> oils = new HashMap<>();
        stealOilSection.forEach(stealOil -> {
            for (int i = 0; i < stealOil.size(); i++) {
                try {
                    if (i == 0) {
                        continue;
                    }
                    OilVolumeAnalysis lastOilVolumeAnalysis = stealOil.get(i);
                    OilVolumeAnalysis nextOilVolumeAnalysis = stealOil.get(i - 1);
                    double oilDiff = 0.0;
                    if (lastOilVolumeAnalysis.getFuelTankType().equals(FuelTankTypeEnum.MAIN_FUEL_TANK.getType())) {
                        // 获取两者之前的油量差
                        oilDiff = nextOilVolumeAnalysis.getOil() - lastOilVolumeAnalysis.getOil();
                    } else {
                        oilDiff = nextOilVolumeAnalysis.getOil1() - lastOilVolumeAnalysis.getOil1();
                    }
                    final String date = DateTimeUtil.converUtC0ToLoaclTime(lastOilVolumeAnalysis.getPointDt(), timeZoneSecond).substring(0, 10);
                    if (oils.get(date) == null) {
                        oils.put(date, oilDiff);
                    } else {
                        final Double lastOil = oils.get(date);
                        oils.put(date, oilDiff + lastOil);
                    }
                } catch (Exception e) {
                    log.error("calculate oil Exception", e);
                }
            }
        });
        return oils;
    }

    @Override
    public Map<String, Double> getOldVersionDailyFuelConsumption(List<Position> positions, MileageDto mileageDto, List<MileageDayStaFullInfoDto> mileageDayStaFullInfos) {
        return DistanceStaUtil.getOldVersionDailyFuelConsumption(positions, mileageDto, mileageDayStaFullInfos);
    }

    private static boolean isbluetoothDevices(CarDto car, Set<String> keys) {
        return MachineTypeID.BLUETOOTH_MACHINE_TYPE.contains(car.getMachineType())
                && keys.size() > 0
                && (keys.contains(BluetoothBizType.AUXILIARY_FUEL_TANK.getType().toString())
                || keys.contains(BluetoothBizType.MAIN_FUEL_TANK.getType().toString()));
    }

    /**
     * 构造字符串
     */
    private String getArrayListMacString(List<String> paramList) {
        StringBuffer result = new StringBuffer();
        for (int i = 0, length = paramList.size(); i < length; i++) {
            result.append("'" + "mac_bluetooth_" + paramList.get(i).toLowerCase() + "'");
            if (i != (length - 1)) {
                result.append(",");
            }
        }
        return result.toString();
    }

    public List<Position> getByImeiAndTime(String imei, String startTime, String endTime, Integer mapType) {
        Map<String,Object> params=new HashMap<>();
        params.put("imei", imei);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        List<Position> positions = Collections.emptyList();
        try {
            positions = positionTdengineDao.getByImeiAndTime(params);
        } catch (Exception ex) {
            log.warn("TDengine getByImeiAndTime error params:{}", JSON.toJSONString(params), ex);
        }
        if(CollectionUtils.isNotEmpty(positions) && Objects.nonNull(mapType)){
            //轨迹校准
            calibrateService.calPosition(positions, mapType);
        }
        return positions;
    }
}
