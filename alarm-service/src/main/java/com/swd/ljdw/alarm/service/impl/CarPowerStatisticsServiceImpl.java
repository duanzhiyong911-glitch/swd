package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.constant.*;
import com.swd.ljdw.alarm.convertor.CarConvertor;
import com.swd.ljdw.alarm.convertor.CarPowerStatisticsConvertor;
import com.swd.ljdw.alarm.entity.dto.cache.PositionDto;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.req.CarPowerStatisticsDto;
import com.swd.ljdw.alarm.entity.dto.res.CarPowerStatisticsVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.CarPowerStatistics;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.mapper.core.CarPowerStatisticsMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 充电统计serviceImpl
 * @Author ZCone
 * @Since 2023/5/24 9:52
 */
@Service
public class CarPowerStatisticsServiceImpl implements CarPowerStatisticsService {

    @Autowired
    private CarPowerStatisticsMapper carPowerStatisticsMapper;

    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private CarService carService;

    @Override
    public void insert(CarPowerStatistics carPowerStatistics) {
        carPowerStatisticsMapper.insert(carPowerStatistics);
    }

    @Override
    public void update(CarPowerStatistics carPowerStatistics) {
        carPowerStatisticsMapper.update(carPowerStatistics);
    }

    @Override
    public CarPowerStatistics getByImeiLimit(String imei) {
        return carPowerStatisticsMapper.getByImeiLimit(imei);
    }

    @Override
    public JsonResult<List<CarPowerStatisticsVo>> getChargingSta(TokenUser user, CarPowerStatisticsDto carPowerStatisticsDto) {
        JsonResult<List<CarPowerStatisticsVo>> jsonResult = JsonResponseUtil.succ();
        Integer mapType = Optional.ofNullable(carPowerStatisticsDto.getMapType()).orElse(MapConstant.MAP_BAIDU);
        Long carId = carPowerStatisticsDto.getCarId();
        Integer subFlag = Objects.nonNull(carPowerStatisticsDto.getSubFlag()) ? carPowerStatisticsDto.getSubFlag() : 0;

        List<CarVo> cars = new ArrayList<>();
        if (Objects.nonNull(carId)) {
            if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_CHARGING_STATISTICS)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            cars.add(Optional.ofNullable(deviceService.getByCarId(carId)).orElse(null));
        } else{
            List<Integer> machineTypeIds = Arrays.asList(MachineTypeID.S711L, MachineTypeID.S722L, MachineTypeID.R58L);
            //限制最多3000，版本校验
            List<CarDto> result = carFunctionService.listCarByVersionByActive(SaasFunctionIdConstant.SAAS_FUNCTION_CHARGING_STATISTICS, carPowerStatisticsDto.getEntId(), subFlag, -1L, true, machineTypeIds).getData();
            cars.addAll(CarConvertor.INSTANCE.remoteDtoToVoList(result.subList(0, Math.min(result.size(), 3000))));
        }
        if (CollectionUtils.isEmpty(cars)) {
            jsonResult.setData(new ArrayList<>());
            jsonResult.setTotal(0);
            return jsonResult;
        }
        // 这个设备型号过滤，上面版本型号过滤已经加了，这里应该不用加了，多余
        Map<String, String> map = cars.stream()
                .filter(car -> Objects.equals(car.getMachineType(), MachineTypeID.S711L)
                        || Objects.equals(car.getMachineType(), MachineTypeID.S722L)
                        || Objects.equals(car.getMachineType(), MachineTypeID.R58L))
                .collect(Collectors.toMap(CarVo::getImei, CarVo::getMachineName));
        if (map.isEmpty()) {
            jsonResult.setData(new ArrayList<>());
            jsonResult.setTotal(0);
            return jsonResult;
        }
        List<String>imeis = new ArrayList<>(map.keySet());
        int offset = (carPowerStatisticsDto.getPageIndex()-1)*carPowerStatisticsDto.getPageSize();
        Page<CarPowerStatistics> page = Page.of(PageUtils.toCurrentPage(offset, carPowerStatisticsDto.getPageSize()), carPowerStatisticsDto.getPageSize());
        IPage<CarPowerStatistics> carPowerStatisticsPage = carPowerStatisticsMapper.getList(page, carPowerStatisticsDto.getStartTime(),carPowerStatisticsDto.getEndTime(),imeis);

        List<CarPowerStatisticsVo> carPowerStatisticsVos = CarPowerStatisticsConvertor.INSTANCE.toVoList(carPowerStatisticsPage.getRecords());
        // 补充设备在充电中的结束时间和结束点
        suppleChargingEnd(carPowerStatisticsVos);
        // 计算累计充电电量和充电时间
        calcAccumCharging(carPowerStatisticsVos, map, mapType);
        jsonResult.setData(carPowerStatisticsVos);
        jsonResult.setTotal(Math.toIntExact(carPowerStatisticsPage.getTotal()));
        return jsonResult;
    }


    @Override
    public void getChargingStaExport(CarPowerStatisticsDto carPowerStatisticsDto, HttpServletResponse response, TokenUser user) {
        JsonResult<List<CarPowerStatisticsVo>> jsonResult = getChargingSta(user, carPowerStatisticsDto);
        List<CarPowerStatisticsVo> carPowerStatisticsVos = jsonResult.getData();
        Map<String, String> map = carPowerStatisticsVos.stream()
                .collect(Collectors.toMap(
                        CarPowerStatisticsVo::getImei,
                        CarPowerStatisticsVo::getMachineName,
                        (existing, replacement) -> replacement // 如果键已存在，用新值替换旧值
                ));

        //导出表头
        String tableHeaders = excelHeaderBuilderService.getCarChargingStaTableHeaders(user);

        //导出标题,国际化
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();

        List<String> items;
        int xh = 1;
        for (CarPowerStatisticsVo vo : carPowerStatisticsVos) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(vo.getMachineName());
            items.add(vo.getImei());
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(vo.getChargingStartTime()), user.getTimeZone(), user.getTimeScale()));
            items.add(String.valueOf(vo.getStartPowerPercent()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.DateTimeToString(vo.getChargingEndTime()), user.getTimeZone(), user.getTimeScale()));
            items.add(String.valueOf(vo.getEndPowerPercent()));
            items.add(String.valueOf(vo.getAccumPowerPercent()));
            items.add(String.valueOf(vo.getAccumChargingTime()));
            String lonLat = PlatformConstant.foreignURL + vo.getLat() + "," + vo.getLon();
            if (lang.contains("CN")) { //国内
                lonLat = PlatformConstant.interiorURL + PlatformConstant.latStr + vo.getLat() + "&" + PlatformConstant.lngStr + vo.getLon();
            }
            items.add(lonLat);
            result.add(items);
        }
        if (!CollectionUtils.isEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public List<CarPowerStatisticsVo> getCarPowerStatisticsByImei(Long carId, String startTime, String endTime, Integer mapType) {
        mapType = Optional.ofNullable(mapType).orElse(MapConstant.MAP_BAIDU);
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)
                || (!Objects.equals(car.getMachineType(), MachineTypeID.S711L)
                && !Objects.equals(car.getMachineType(), MachineTypeID.S722L)
                && !Objects.equals(car.getMachineType(), MachineTypeID.R58L))) {
            return Collections.emptyList();
        }
        String imei = car.getImei();
        Map<String, String> map = new HashMap<>();
        map.put(imei, car.getMachineName());
        List<CarPowerStatistics> carPowerStatisticsList = carPowerStatisticsMapper.getByImei(imei, startTime, endTime);
        List<CarPowerStatisticsVo> carPowerStatisticsVos = CarPowerStatisticsConvertor.INSTANCE.toVoList(carPowerStatisticsList);
        // 补充设备在充电中的结束时间和结束点
        suppleChargingEnd(carPowerStatisticsVos);
        // 计算累计充电电量和充电时间
        calcAccumCharging(carPowerStatisticsVos, map, mapType);
        return carPowerStatisticsVos;
    }

    private void suppleChargingEnd(List<CarPowerStatisticsVo> carPowerStatisticsVos) {
        Date suppleChargingEndTime = DateTimeUtil.getUTCDate();
        carPowerStatisticsVos.stream()
                .filter(val -> Objects.isNull(val.getEndPowerPercent()))
                .forEach(vo -> {
                    String terHashId = RedisConstant.getTerHashId(vo.getImei());
                    String positionString = redisUtils.hget(terHashId, RedisConstant.REDIS_TER_LAST_POS);
                    String heartTimeString = redisUtils.hget(terHashId, RedisConstant.REDIS_TER_LAST_PKGDT);
                    if (StringUtils.isNotBlank(positionString) && StringUtils.isNotBlank(heartTimeString)) {
                        PositionDto position = JSONObject.parseObject(positionString, PositionDto.class);
                        if (Objects.nonNull(position) && position.getExDataMap().containsKey(LocationEumDef.EXT_VEHICLE_POWER_PERCENT)) {
                            String vehiclePowerPercent = position.getExDataMap().get(LocationEumDef.EXT_VEHICLE_POWER_PERCENT);
                            vo.setEndPowerPercent(StringUtils.isNotBlank(vehiclePowerPercent) ? Integer.parseInt(vehiclePowerPercent) : 0);
                            vo.setChargingEndTime(suppleChargingEndTime);
                            int accumPowerPercent = vo.getEndPowerPercent() - vo.getStartPowerPercent();
                            vo.setAccumPowerPercent(Math.max(accumPowerPercent, 0));
                            long between = DateUtil.between(vo.getChargingStartTime(), vo.getChargingEndTime(), DateUnit.MINUTE);
                            vo.setAccumChargingTime((int) between);
                            vo.setLon(position.getLon());
                            vo.setLat(position.getLat());
                        }
                    }
                });
    }

    private void calcAccumCharging(List<CarPowerStatisticsVo> carPowerStatisticsVos, Map<String, String> map, Integer mapType) {
        for (CarPowerStatisticsVo vo : carPowerStatisticsVos) {
            vo.setMachineName(map.get(vo.getImei()));
            Integer accumPowerPercent = vo.getEndPowerPercent() - vo.getStartPowerPercent();
            vo.setAccumPowerPercent(accumPowerPercent >= 0 ? accumPowerPercent : 0);
            long between = DateUtil.between(vo.getChargingStartTime(), vo.getChargingEndTime(), DateUnit.MINUTE);
            vo.setAccumChargingTime((int) between);
            //经纬度校准
            Coordinate coordinate = calibrateService.calCoordinate(vo.getLat(), vo.getLon(), mapType);
            vo.setLonc(coordinate.getLonc());
            vo.setLatc(coordinate.getLatc());
        }
    }

}
