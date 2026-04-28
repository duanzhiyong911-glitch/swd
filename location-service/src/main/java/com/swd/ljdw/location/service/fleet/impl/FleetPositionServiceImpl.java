package com.swd.ljdw.location.service.fleet.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.BetweenFormatter;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.api.pojo.location.position.RemoteMileageAnalysisResp;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.FleetCarStateTableHeaders;
import com.swd.ljdw.commons.pojo.translate.MileageStatisticsTableHeaders;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.location.constant.FleetTeamSpeedIntervalConstant;
import com.swd.ljdw.location.constant.FleetTeamSpeedIntervalEnum;
import com.swd.ljdw.location.entity.dto.third.Coordinate;
import com.swd.ljdw.location.entity.fleet.*;
import com.swd.ljdw.location.entity.po.*;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.EnterpriseService;
import com.swd.ljdw.location.service.*;
import com.swd.ljdw.location.service.fleet.CarSpeedMileageArchiveService;
import com.swd.ljdw.location.service.fleet.CarStatusStatisticsReportService;
import com.swd.ljdw.location.service.fleet.CarTravelStatisticsArchiveService;
import com.swd.ljdw.location.service.fleet.IFleetPositionService;
import com.swd.ljdw.location.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FleetPositionServiceImpl implements IFleetPositionService {

    @Autowired
    private CarService carService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private HistoryFilterWebUtil historyFilterWebUtil;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private CarStatusStatisticsReportService carStatusStatisticsReportService;
    @Autowired
    private CarStatusStatisticsJobHandler carStatusStatisticsJobHandler;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CarSpeedMileageArchiveService carSpeedMileageArchiveService;
    @Autowired
    private CarTravelStatisticsArchiveService carTravelStatisticsArchiveService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;


    @Override
    public List<FleetTrackSharingResp> queryHistory(FleetTrackSharingReq req, TokenUser user) {
        if (req.getMapType() == null) {
            req.setMapType(MapConstant.MAP_BAIDU);
        }
        CarDto car = carService.getByCarId(req.getCarId());
        String endTime = req.getEndTime();
        String startTime = req.getStartTime();
        Integer mapType = req.getMapType();
//        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        String imei = car.getImei();
        //查询轨迹
        List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime, mapType);
        positions = HistoryFilterUtil.filterPositionByPointType(positions, req.getPointType());
        List<Position> trackPositions = historyFilterWebUtil.filterPosition(true, car, positions, req.getInterval(), false);
        if (CollectionUtils.isEmpty(trackPositions)) {
            return Collections.emptyList();
        }
        //S13-B需要把GPS定位显示为北斗定位
        pointTypeCustom(trackPositions, car.getMachineType());
        //S116-B过滤连续速度为0的定位点，只保留第一个
        PositionBusinessUtil.filterStillPosition(trackPositions, car.getMachineType());
        return BeanUtil.copyToList(trackPositions, FleetTrackSharingResp.class);
    }

    @Override
    public FleetMileageAnalysisResp analysisCarInfo(FleetMileageAnalysisReq req, TokenUser tokenUser) {
        Long carId = req.getCarId();
        CarDto car = carService.getByCarId(carId);
        FleetMileageAnalysisResp fleetMileageAnalysisVO = new FleetMileageAnalysisResp();
        RemoteMileageAnalysisResp fleetMileageAnalysis = positionService.getTodayFleetMileageAnalysis(car, tokenUser.getTimeZone());
        // 今日里程
//        MileageDaySta todayMileage = positionService.getTodayMileage(car, user.getTimeZoneSecond());
        int todayMileages = fleetMileageAnalysis.getTodayMileages();
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        int totalMileages = positionTotalArchive == null ? todayMileages : (todayMileages + positionTotalArchive.getMileages());
        fleetMileageAnalysisVO.setTodayMileages(todayMileages);
        fleetMileageAnalysisVO.setTotalMileages(totalMileages);
        fleetMileageAnalysisVO.setCarId(car.getCarId());
        fleetMileageAnalysisVO.setCurrentMileages(fleetMileageAnalysis.getCurrentMileages());
        fleetMileageAnalysisVO.setCurrentDuration(fleetMileageAnalysis.getCurrentDuration());
        fleetMileageAnalysisVO.setAllDuration(fleetMileageAnalysis.getAllDuration());
        return fleetMileageAnalysisVO;
    }

    @Override
    public void downLoadPosition(TokenUser user, FleetTrackSharingReq req, HttpServletResponse response) {
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        positionService.queryFleetHistoryAndExport(req, user, response);
    }

    @Override
    public JsonResult<List<FleetCarStatementResp>> stateStatistics(FleetCarStatementReq fleetCarStatementDTO, TokenUser user) {
        CarDto car = carService.getByCarId(fleetCarStatementDTO.getCarId());
        LambdaQueryWrapper<CarStatusStatisticsReport> queryWrapper = Wrappers.lambdaQuery(CarStatusStatisticsReport.class);
        queryWrapper.eq(CarStatusStatisticsReport::getCarId, fleetCarStatementDTO.getCarId())
                .ge(CarStatusStatisticsReport::getStartTime, fleetCarStatementDTO.getStartTime())
                .le(CarStatusStatisticsReport::getEndTime, fleetCarStatementDTO.getEndTime())
                .in(CarStatusStatisticsReport::getType, fleetCarStatementDTO.getTypes());
        // 创建分页对象
        Page<CarStatusStatisticsReport> page = new Page<>(fleetCarStatementDTO.getPageIndex(), fleetCarStatementDTO.getPageSize());
        Page<CarStatusStatisticsReport> pageRes = carStatusStatisticsReportService.page(page, queryWrapper);
        List<CarStatusStatisticsReport> list = pageRes.getRecords();
        if (list.size() < fleetCarStatementDTO.getPageSize()) {
            // 获取当天的日期，格式化为 "yyyy-MM-dd"
            String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (fleetCarStatementDTO.getStartTime().contains(today)
                    || fleetCarStatementDTO.getEndTime().contains(today)) {
                String queryStartTime = today + " 00:00:00";
                // 获取点位数据
                List<Position> positions = positionService.getByImeiAndTime(car.getImei(), queryStartTime,
                        fleetCarStatementDTO.getEndTime(),
                        fleetCarStatementDTO.getMapType());
                FleetStatusStatisticsDto statusStatisticsDto = FleetStatusStatisticsDto.builder()
                        .startTime(queryStartTime)
                        .endTime(fleetCarStatementDTO.getEndTime())
                        .types(fleetCarStatementDTO.getTypes())
                        .build();
                List<CarStatusStatisticsReport> tcarStatusStatisticsReports = carStatusStatisticsJobHandler.doCarStatusStatistics(positions, car, statusStatisticsDto);
                int total = tcarStatusStatisticsReports.size() + list.size();
                page.setTotal(total);
                if (CollectionUtils.isNotEmpty(tcarStatusStatisticsReports)) {
                    Integer count = fleetCarStatementDTO.getPageSize() - list.size();
                    List<CarStatusStatisticsReport> curList = tcarStatusStatisticsReports.stream().limit(count).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(list)) {
                        list = new ArrayList<>();
                    }
                    list.addAll(curList);
                }
            }
        }
        List<FleetCarStatementResp> fleetCarStatementVOS = new ArrayList<>();
        list.forEach(item -> {
            FleetCarStatementResp fleetCarStatementVO = new FleetCarStatementResp();
            String location = item.getLocation();
            FleetCarLocationVO fleetCarLocationVO = getFleetCarLocationVO(location, fleetCarStatementDTO.getMapType());
            BeanUtils.copyProperties(item, fleetCarStatementVO);
            fleetCarStatementVO.setFleetCarLocationVO(fleetCarLocationVO);
            fleetCarStatementVO.setDuration(Long.valueOf(item.getDuration()));
            fleetCarStatementVO.setCreateTime(DateTimeUtil.dateTimeToString(item.getCreateTime()));
            fleetCarStatementVO.setStartTime(DateTimeUtil.dateTimeToString(item.getStartTime()));
            fleetCarStatementVO.setEndTime(DateTimeUtil.dateTimeToString(item.getEndTime()));
            fleetCarStatementVO.setMileage(String.valueOf(item.getMileage()));
            fleetCarStatementVO.setOil(String.valueOf(item.getOil()));
            fleetCarStatementVOS.add(fleetCarStatementVO);
        });
        return JsonResponseUtil.succ(fleetCarStatementVOS, (int) page.getTotal());
    }

    @Override
    public void statusStatisticsDownload(FleetCarStatementDownloadReq req, TokenUser user, HttpServletResponse response, String lang) {
        CarDto car = carService.getByCarId(req.getCarId());
        LambdaQueryWrapper<CarStatusStatisticsReport> queryWrapper = Wrappers.lambdaQuery(CarStatusStatisticsReport.class);
        queryWrapper.eq(CarStatusStatisticsReport::getCarId, req.getCarId())
                .ge(CarStatusStatisticsReport::getStartTime, req.getStartTime())
                .le(CarStatusStatisticsReport::getStartTime, req.getEndTime())
                .in(CarStatusStatisticsReport::getType, req.getTypes());
        List<CarStatusStatisticsReport> list = carStatusStatisticsReportService.list(queryWrapper);
        // 获取当天的日期，格式化为 "yyyy-MM-dd"
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        if (req.getStartTime().contains(today)
                || req.getEndTime().contains(today)) {
            String queryStartTime = today + " 00:00:00";
            // 获取点位数据
            List<Position> positions = positionService.getByImeiAndTime(car.getImei(), queryStartTime,
                    req.getEndTime(),
                    req.getMapType());
            FleetStatusStatisticsDto statusStatisticsDto = FleetStatusStatisticsDto.builder()
                    .startTime(queryStartTime)
                    .endTime(req.getEndTime())
                    .types(req.getTypes())
                    .build();
            List<CarStatusStatisticsReport> tcarStatusStatisticsReports = carStatusStatisticsJobHandler.doCarStatusStatistics(positions, car, statusStatisticsDto);
            if (!org.springframework.util.CollectionUtils.isEmpty(tcarStatusStatisticsReports)) {
                List<CarStatusStatisticsReport> curList = tcarStatusStatisticsReports.stream().collect(Collectors.toList());
                list.addAll(curList);
            }
        }
        List<FleetCarStatementResp> fleetCarStatementVOS = new ArrayList<>();
        list.forEach(item -> {
            FleetCarStatementResp fleetCarStatementVO = new FleetCarStatementResp();
            String location = item.getLocation();
            FleetCarLocationVO fleetCarLocationVO = getFleetCarLocationVO(location, req.getMapType());
            BeanUtils.copyProperties(item, fleetCarStatementVO);
            fleetCarStatementVO.setFleetCarLocationVO(fleetCarLocationVO);
            fleetCarStatementVO.setDuration(NumberUtils.toLong(item.getDuration(), 0));
            fleetCarStatementVO.setStartTime(DateTimeUtil.dateTimeToString(item.getStartTime()));
            fleetCarStatementVO.setEndTime(DateTimeUtil.dateTimeToString(item.getEndTime()));
            fleetCarStatementVO.setMileage(String.valueOf(item.getMileage()));
            fleetCarStatementVO.setOil(String.valueOf(item.getOil()));
            fleetCarStatementVOS.add(fleetCarStatementVO);
        });
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, FleetCarStateTableHeaders.getEnLists(), lang, FleetCarStateTableHeaders.TRANS_CODE_LIST);
        // 获取表头
        String tableHeaders = excelHeaderBuilderService.getStatusStatisticsTableHeader(car, req, lang, user);
        // 表格数据行
        List<List<String>> result = new ArrayList<>();
        Integer i = 1;
        for (int j = 0; j < fleetCarStatementVOS.size(); j++) {
            FleetCarStatementResp item = fleetCarStatementVOS.get(j);
            List<String> rowData = new ArrayList<>();
            rowData.add(String.valueOf(i++));
            String en = FleetCarStateTableHeaders.getEnByStatusType(item.getType());
            rowData.add(String.valueOf(translate.get(en)));
            rowData.add(DateTimeUtil.convertUtc0ToLocalTime(String.valueOf(item.getStartTime()), user.getTimeZone()));
            FleetLocationVO startLocation = item.getFleetCarLocationVO().getStartLocation();
            if (Objects.nonNull(startLocation)) {
                rowData.add(startLocation.getLonc() + "," + startLocation.getLatc());
            } else {
                rowData.add("--");
            }
            rowData.add(DateTimeUtil.convertUtc0ToLocalTime(String.valueOf(item.getEndTime()), user.getTimeZone()));
            FleetLocationVO endLocation = item.getFleetCarLocationVO().getEndLocation();
            if (Objects.nonNull(endLocation)) {
                rowData.add(endLocation.getLonc() + "," + endLocation.getLatc());
            } else {
                rowData.add(startLocation.getLonc() + "," + startLocation.getLatc());
            }
            String mileage = "0";
            if (StringUtil.isNotEmpty(item.getMileage())) {
                mileage = new BigDecimal(item.getMileage()).divide(new BigDecimal("1000")).setScale(2, RoundingMode.HALF_UP) + "km";
            }
            Long duration = item.getDuration();
            if (!Objects.isNull(duration)) {
                duration = duration * 1000;
            }
            String durationStr = DateUtil.formatBetween(duration, BetweenFormatter.Level.SECOND);
            rowData.add(durationStr);
            rowData.add(mileage);
            rowData.add(item.getOil() + "L");
            result.add(rowData);
        }
        if (ExportTypeConstant.PDF_TYPE.equals(req.getExportType())) {
            ExportPDFUtils.exprotPDFByList2(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result, false);
        } else {
            ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        }
    }

    @Override
    public FleetHistoryPositionResp queryHistoryPosition(FleetHistoryPositionReq req) {
        Date date = DateTimeUtil.stringToDateTime(req.getRequestTime());
        String imei = carService.getImei(req.getCarId());
        // 当前前3分钟
        String startTime = getLatestTime(date, -3);
        // 当前后3分钟
        String endTime = getLatestTime(date, 3);
        List<Position> posLists = positionService.getByImeiAndTime(imei, startTime, endTime, req.getMapType());
        Position closestPositionByTime = findClosestPositionByTime(posLists, date);
        return Optional.ofNullable(closestPositionByTime).map(pos -> {
            String accStatus = ExDataUtil.getKeyValue(pos.getExData(), PositionEumDef.Ext_Acc_Status);
            FleetHistoryPositionResp fleetHistoryPositionVO = BeanUtil.copyToEntity(pos, FleetHistoryPositionResp.class);
            fleetHistoryPositionVO.setPositionTime(pos.getPointDt());
            fleetHistoryPositionVO.setAccStatus(StringUtil.isNotBlank(accStatus) ? Integer.valueOf(accStatus) : PositionEumDef.Ext_Acc_Off);
            return fleetHistoryPositionVO;
        }).orElse(null);
    }

    @Override
    public List<FleetSpeedAndMileageStatisticResp> speedAndMileagesStatistics(FleetSpeedAndMileageStatisticReq req, TokenUser user) {
        CarDto car = carService.getByCarId(req.getCarId());
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        // 查询归档数据
        LambdaQueryWrapper<CarSpeedMileageArchive> queryWrapper = Wrappers.lambdaQuery(CarSpeedMileageArchive.class);
        queryWrapper.eq(CarSpeedMileageArchive::getCarId, req.getCarId())
                .ge(CarSpeedMileageArchive::getCreateTime, req.getStartTime())
                .le(CarSpeedMileageArchive::getCreateTime, req.getEndTime());
        List<CarSpeedMileageArchive> list = carSpeedMileageArchiveService.list(queryWrapper);
        // 获取当天的日期，格式化为 "yyyy-MM-dd"
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern(DateTimeUtil.YMD_FORMAT));
        if (req.getStartTime().contains(today)
                || req.getEndTime().contains(today)) {
            // 获取点位数据
            List<Position> positions = positionService.gainFilterPosition(today + " 00:00:00", endTime, car);
            // 按速度区间切分点位计算里程
            Map<Integer, Integer> speedMileagesMap = splitSpeedMileages(positions);
            for (Map.Entry<Integer, Integer> speedMileages : speedMileagesMap.entrySet()) {
                CarSpeedMileageArchive archive = new CarSpeedMileageArchive();
                archive.setType(speedMileages.getKey());
                archive.setStartTime(DateTimeUtil.stringToDateTime(startTime));
                archive.setEndTime(DateTimeUtil.stringToDateTime(endTime));
                archive.setImei(car.getImei());
                archive.setCarId(car.getCarId());
                archive.setMileage(String.valueOf(speedMileages.getValue()));
                archive.setCreateTime(DateTimeUtil.stringToDateTime(DateTimeUtil.getNowTime()));
                list.add(archive);
            }
        }

        Map<Integer, Double> typeToMileageSum = list.stream()
                .collect(Collectors.groupingBy(
                        CarSpeedMileageArchive::getType, // 按照 type 分组
                        Collectors.summingDouble(entry -> Double.parseDouble(entry.getMileage())) // 对 mileage 求和
                ));
        List<FleetSpeedAndMileageStatisticResp> speedAndMileageVOList = new ArrayList<>();
        typeToMileageSum.forEach((k, v) -> {
            FleetSpeedAndMileageStatisticResp fleetSpeedAndMileageVO = new FleetSpeedAndMileageStatisticResp();
            fleetSpeedAndMileageVO.setCarId(req.getCarId());
            fleetSpeedAndMileageVO.setMileage(v);
            fleetSpeedAndMileageVO.setType(k);
            speedAndMileageVOList.add(fleetSpeedAndMileageVO);
        });
        return speedAndMileageVOList;
    }


    @Override
    public Page<FleetDrivingStatisticsResp> drivingStatisticsList(FleetDrivingStatisticsReq req, TokenUser user) {
        List<Long> objectIds = Lists.newArrayList();
        Integer objectType = -1;
        Boolean subFlag = false;
        if (Objects.nonNull(req.getEntId())){
            subFlag = true;
            objectIds = enterpriseService.getChildEntIdList(req.getEntId(), true);
            objectType = ObjectTypeEnum.ORGANIZATION.getType();
        } else {
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            if (UserUtils.singleDevice(user)){
                objectIds.add(user.getUserId());
            } else {
                subFlag = true;
                objectIds = enterpriseService.getChildEntIdList(user.getEntId(), true);
            }
            objectType = objectDto.getObjectType();
        }
        req.setPageIndex(Objects.isNull(req.getPageIndex())?1:req.getPageIndex());
        req.setPageSize(Objects.isNull(req.getPageSize())?20:req.getPageSize());
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        String searchContent = req.getSearchContent();
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        // 查询条件模糊
        if (StrUtil.isNotBlank(searchContent)) {
            return drivingStatisticsListWithSearch(req, diffDays, objectIds, objectType, subFlag, Objects.nonNull(req.getEntId()) ? req.getEntId() : user.getEntId(),user);
        }
        List<CarDto> cars = new ArrayList<>();
        Integer total = 1;
        if (UserUtils.singleDevice(user)||Objects.nonNull(req.getCarId())) {
            Long carId = UserUtils.singleDevice(user)?user.getUserId():req.getCarId();
            if (!remoteCarFunctionService.checkCarVersion(carId,  SaasFunctionIdConstant.SAAS_FUNCTION_MILEAGE_STATISTICS)){
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            cars.add(carService.getByCarId(carId));
        } else {
            Long entId = Objects.nonNull(req.getEntId()) ? req.getEntId() : user.getEntId();
            JsonResult<List<CarDto>> jsonResult = remoteCarFunctionService.listCarByVersionByMachineTypesPage(
                    SaasFunctionIdConstant.SAAS_FUNCTION_MILEAGE_STATISTICS,
                    entId,
                    subFlag ? 1 : 0,
                    null,
                    true,
                    null,
                    null,
                    req.getPageIndex(),
                    req.getPageSize()
            );
            List<CarDto> carDtoList = jsonResult.getData();
            total = jsonResult.getTotal();
            if (Objects.isNull(total) || total <= 0){
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            cars.addAll(carDtoList);
        }
        Page<FleetDrivingStatisticsResp> page = new Page<>();
        if (CollUtil.isEmpty(cars)) {
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        }
        page.setTotal(total);
        Map<Long, String> carIdAndMachineNameMap = cars.stream().collect(Collectors.toMap(CarDto::getCarId, CarDto::getMachineName));
        // 查询设备对应的里程数
        List<StatusStaOverview> staOverviewData = positionService.getStaOverviewDataV2(user,cars, startTime, endTime, diffDays);
        Map<Long, Integer> carIdAndMileageMap = staOverviewData.stream().collect(Collectors.toMap(StatusStaOverview::getCarId, StatusStaOverview::getMileage));
        // 查询归档数据
        List<Long> carIds = cars.stream().map(CarDto::getCarId).collect(Collectors.toList());
        List<CarTravelStatisticsArchive> list = carTravelStatisticsArchiveService.getCarsSumContinuousStateChangeTime(carIds, DateTimeUtil.StringToDateTime(startTime), DateTimeUtil.StringToDateTime(endTime));
        List<FleetDrivingStatisticsResp> voList = new ArrayList<>();
        if (CollUtil.isEmpty(list) || Objects.isNull(list.get(0))) {
            for (Long carId : carIds) {
                FleetDrivingStatisticsResp vo = new FleetDrivingStatisticsResp();
                vo.setCarId(carId);
                Integer mileage = carIdAndMileageMap.get(carId);
                vo.setAllMileage(Objects.isNull(mileage) ? 0L : (long) mileage);
                vo.setRunTime(0L);
                vo.setIdleTime(0L);
                vo.setStillnessTime(0L);
                vo.setMachineName(carIdAndMachineNameMap.get(carId));
                voList.add(vo);
            }
            page.setRecords(voList);
//            page.setTotal(0);
            return page;
        }
        Map<Long, CarTravelStatisticsArchive> carIdAndObjMap = list.stream().collect(Collectors.toMap(CarTravelStatisticsArchive::getCarId, val -> val));
        for (Long carId : carIds) {
            FleetDrivingStatisticsResp vo = new FleetDrivingStatisticsResp();
            vo.setCarId(carId);
            Integer mileage = carIdAndMileageMap.get(carId);
            vo.setAllMileage(Objects.isNull(mileage) ? 0L : (long) mileage);
            CarTravelStatisticsArchive archive = carIdAndObjMap.get(carId);
            if (Objects.isNull(archive)) {
                vo.setRunTime(0L);
                vo.setIdleTime(0L);
                vo.setStillnessTime(0L);
            } else {
                vo.setRunTime(Optional.ofNullable(archive.getRunTime()).orElse(0L));
                vo.setIdleTime(Optional.ofNullable(archive.getIdleTime()).orElse(0L));
                vo.setStillnessTime(Optional.ofNullable(archive.getStillnessTime()).orElse(0L));
            }
            vo.setMachineName(carIdAndMachineNameMap.get(carId));
            voList.add(vo);
        }
        page.setRecords(voList);
        return page;
    }

    @Override
    public List<FleetMileageStatisticsResp> mileageStatistics(FleetMileageStatisticsReq req, TokenUser user) {
        Long objectId = -1L;
        String searchContent = req.getSearchContent();
        Integer pageSize = req.getPageSize();
        Integer pageIndex = req.getPageIndex();
        if (Objects.nonNull(req.getEntId())){
            objectId = req.getEntId();
        } else {
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            objectId = objectDto.getObjectId();
        }
        List<CarDto> cars = remoteCarFunctionService.listCarByVersionByMachineTypes(
                        SaasFunctionIdConstant.SAAS_FUNCTION_MILEAGE_STATISTICS, objectId, 1,
                        null, null, null, searchContent,
                        pageIndex, pageSize
                )
                .getData();
        if (CollectionUtils.isEmpty(cars)) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    user.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        return getFleetMileageStatisticsVOS(user, cars, req);
    }

    @Override
    public void mileageStatisticsDownload(FleetMileageStatisticsReq req, HttpServletResponse response, TokenUser user) {
        // todo 默认查询最大数量三千台，数量应该没有那么大吧
        req.setPageIndex(1);
        req.setPageSize(3000);
        List<FleetMileageStatisticsResp> fleetMileageStatisticsVOS = this.mileageStatistics(req, user);
//        List<CarDto> cars = carService.queryByObjectTypeAndNameAndImei(objectDto.getObjectId(), objectDto.getObjectType(), req.getSearchContent(), 1, 3000);
//        List<FleetMileageStatisticsResp> fleetMileageStatisticsVOS = getFleetMileageStatisticsVOS(user, cars, req);
        Integer count = 1;
        if (CollectionUtils.isNotEmpty(fleetMileageStatisticsVOS)) {
            count = fleetMileageStatisticsVOS.get(0).getMileageStatistics().size() + 1;
        }
        List<List<String>> result = new ArrayList<>();
        fleetMileageStatisticsVOS.forEach(item -> {
            List<String> rowData = new ArrayList<>();
            // 车辆名称
            rowData.add(item.getMachineName());
            // 日里程
            item.getMileageStatistics().forEach(mileageStatisticsVO -> {
                rowData.add(BigDecimal.valueOf(mileageStatisticsVO.getMileage()).divide(BigDecimal.valueOf(1000)).setScale(2, RoundingMode.HALF_UP) + "KM");
            });
            // 总里程
            rowData.add(BigDecimal.valueOf(item.getAllMileage()).divide(BigDecimal.valueOf(1000)).setScale(2, RoundingMode.HALF_UP) + "KM");
            result.add(rowData);
        });
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        String[] titles = {"Mileage Statistics", "Tabulation time", "Scope of statistics", "Vehicle name", "Total mileage"};
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, Arrays.asList(titles), user.getLang(), MileageStatisticsTableHeaders.TRANS_CODE_LIST);

        tableHeaders.append(translate.get(titles[0]))
                .append("|0," + count + ";")
                .append(translate.get(titles[1])).append(": ").append(DateTimeUtil.getNowTime())
                .append("|0," + count + ";")
                .append(translate.get(titles[2])).append(": ")
                .append(DateTimeUtil.convertUtc0ToLocalTime(req.getStartTime(), user.getTimeZone()))
                .append("~").append(DateTimeUtil.convertUtc0ToLocalTime(req.getEndTime(), user.getTimeZone()))
                .append("|0," + count + ";");

        String startTime = DateTimeUtil.convertUtc0ToLocalTime(req.getStartTime(), user.getTimeZone());
        String endTime = DateTimeUtil.convertUtc0ToLocalTime(req.getEndTime(), user.getTimeZone());
        List<String> dates = DateTimeUtil.getBetweenDates(startTime, endTime);
        // 车辆名称
        tableHeaders.append(translate.get(titles[3])).append("|0,0#");
        AtomicInteger atomicInteger = new AtomicInteger(1);
        // 每日里程
        dates.forEach(date -> {
            tableHeaders.append(date).append("|" + atomicInteger.getAndIncrement() + ",0#");
        });
        // 总里程
        tableHeaders.append(translate.get(titles[4])).append("|" + atomicInteger.get() + ",0#");
        if (ExportTypeConstant.PDF_TYPE.equals(req.getExportType())) {
            ExportPDFUtils.exprotPDFByList2(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders.toString(), result, false);
        } else {
            ExportExcelUtils.exportExcelByList(response, tableHeaders.toString(), DateTimeUtil.getNowTimeyyyyMMdd(), result);
        }
    }

    @Override
    public void drivingStatisticsListDownload(FleetDrivingStatisticsExportReq req, TokenUser user, HttpServletResponse response) {
        Integer exportType = req.getExportType();
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        // 查询数据
        FleetDrivingStatisticsReq dataDto = BeanUtil.copyToEntity(req, FleetDrivingStatisticsReq.class);
        Page<FleetDrivingStatisticsResp> page = this.drivingStatisticsList(dataDto, user);
        List<FleetDrivingStatisticsResp> dataVoList = page.getRecords();
        // 获取用户里程单位
        String mileagePreference = mileageConvertService.getMileagePerfence(user.getUserId());
        String tableHeaders = excelHeaderBuilderService.getFleetDrivingStatisticsTableHeaders(user, startTime, endTime, mileagePreference);
        String lang = user.getLang();
        List<List<String>> result = new ArrayList<>();
        for (FleetDrivingStatisticsResp dataVo : dataVoList) {
            List<String> item = new ArrayList<>();
            item.add(dataVo.getMachineName());
            Long allMileage = Optional.ofNullable(dataVo.getAllMileage()).orElse(0L);
            BigDecimal bigDecimal = BigDecimal.valueOf(allMileage).divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
            item.add(bigDecimal + "km");
            item.add(Objects.isNull(dataVo.getRunTime()) ? "0" : languageTransService.getDateTimeString(dataVo.getRunTime().intValue(), lang));
            item.add(Objects.isNull(dataVo.getIdleTime()) ? "0" : languageTransService.getDateTimeString(dataVo.getIdleTime().intValue(), lang));
            item.add(Objects.isNull(dataVo.getStillnessTime()) ? "0" : languageTransService.getDateTimeString(dataVo.getStillnessTime().intValue(), lang));
            result.add(item);
        }
        if (ExportTypeConstant.PDF_TYPE.equals(exportType)) {
            ExportPDFUtils.exprotPDFByList(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result, false);
        } else {
            ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        }
    }

    @NotNull
    private List<FleetMileageStatisticsResp> getFleetMileageStatisticsVOS(TokenUser user, List<CarDto> cars, FleetMileageStatisticsReq req) {
        String startTime = DateTimeUtil.convertUtc0ToLocalTime(req.getStartTime(), user.getTimeZone());
        String endTime = DateTimeUtil.convertUtc0ToLocalTime(req.getEndTime(), user.getTimeZone());
        List<String> dates = DateTimeUtil.getBetweenDates(startTime, endTime);
        Map<String, Integer> dateMap = new HashMap<>(dates.size());
        for (int i = 0; i < dates.size(); i++) {
            dateMap.put(dates.get(i), i);
        }
        List<FleetMileageStatisticsResp> fleetMileageStatisticsVOS = new ArrayList<>();
        cars.forEach(car -> {
            List<Position> positionDB = positionService.getByImeiAndTime(car.getImei(), req.getStartTime(), req.getEndTime(), null);
            positionDB = HistoryFilterUtil.filterPositionByPointType(positionDB, PointTypeGroupConstant.POINT_TYPE_GROUP_GPS);
            List<Position> trackPositions = historyFilterWebUtil.filterPosition(Boolean.TRUE, car, positionDB, 180L, false);
            //时区
            Integer timeZoneSecond = user.getTimeZone();
            //1. 若设置了百公里油耗则不在计算油量
            List<MileageDaySta> mileageAndStopCountList = DistanceStaUtil.mileageAndStopCountDaySta(trackPositions, timeZoneSecond);
            ArrayList<MileageStatisticsVO> mileageStatisticsVOS = new ArrayList<>();
            AtomicInteger allMileage = new AtomicInteger(0);
            // 设置默认值
            dates.forEach(date -> {
                MileageStatisticsVO mileageStatisticsVO = new MileageStatisticsVO();
                mileageStatisticsVO.setStatisticsTime(date);
                mileageStatisticsVO.setMileage(0);
                mileageStatisticsVOS.add(mileageStatisticsVO);
            });
            mileageAndStopCountList.forEach(mileageDaySta -> {
                MileageStatisticsVO mileageStatisticsVO = new MileageStatisticsVO();
                mileageStatisticsVO.setStatisticsTime(mileageDaySta.getDay());
                mileageStatisticsVO.setMileage(mileageDaySta.getMileage());
                Integer dateIndex = dateMap.get(mileageDaySta.getDay());
                mileageStatisticsVOS.set(dateIndex, mileageStatisticsVO);
                allMileage.getAndAdd(mileageDaySta.getMileage());
            });
            FleetMileageStatisticsResp mileageStatisticsVO = new FleetMileageStatisticsResp();
            mileageStatisticsVO.setCarId(car.getCarId());
            mileageStatisticsVO.setMachineName(car.getMachineName());
            mileageStatisticsVO.setAllMileage(allMileage.get());
            mileageStatisticsVO.setMileageStatistics(mileageStatisticsVOS);
            fleetMileageStatisticsVOS.add(mileageStatisticsVO);
        });
        return fleetMileageStatisticsVOS;
    }

    private Page<FleetDrivingStatisticsResp> drivingStatisticsListWithSearch(FleetDrivingStatisticsReq req, Long diffDays,List<Long> objectIds,Integer objectType, Boolean subFlag, Long entId,TokenUser user) {
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        String searchContent = req.getSearchContent();
        List<CarDto> likeCars = Lists.newArrayList();
        if (subFlag){
            RemoteEnterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
            likeCars = carService.queryBySubFlagAndNameAndImei(entId, searchContent, req.getPageSize(), req.getPageIndex(), 1, enterprise.getParentLink());
        } else {
            likeCars = carService.queryByObjectTypeAndNameAndImei(objectIds, objectType, searchContent, req.getPageSize(), req.getPageIndex());
        }
        Page<FleetDrivingStatisticsResp> page = new Page<>();
        if (CollUtil.isEmpty(likeCars)) {
            page.setRecords(Collections.emptyList());
            page.setTotal(0);
            return page;
        }
        // 版本管控逻辑
        List<Long> carIdList = likeCars.stream().map(CarDto::getCarId).collect(Collectors.toList());
        RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto();
        remoteValidCarVersionReqDto.setCarIds(carIdList);
        remoteValidCarVersionReqDto.setFunctionId(1026L);
        List<Long> functionCarIdList = remoteCarFunctionService.filterCarVersion(remoteValidCarVersionReqDto).getData();
        if (CollectionUtils.isEmpty(functionCarIdList)){
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    user.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_MULTI_DEVICE_APP.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        } else {
            likeCars = likeCars.stream().filter(car->functionCarIdList.contains(car.getCarId())).collect(Collectors.toList());
        }

        page.setTotal(likeCars.size());
        Map<Long, String> carIdAndMachineNameMap = likeCars.stream().collect(Collectors.toMap(CarDto::getCarId, CarDto::getMachineName));
        // 查询设备对应的里程数、停留、超速、总油量
        List<StatusStaOverview> staOverviewData = positionService.getStaOverviewDataV2(user,likeCars, startTime, endTime, diffDays);
        Map<Long, Integer> carIdAndMileageMap = staOverviewData.stream().collect(Collectors.toMap(StatusStaOverview::getCarId, StatusStaOverview::getMileage));
        // 查询归档数据
        List<Long> carIds = likeCars.stream().map(CarDto::getCarId).collect(Collectors.toList());
        // 怠速、运动、静止
        List<CarTravelStatisticsArchive> list = carTravelStatisticsArchiveService.getCarsSumContinuousStateChangeTime(carIds, DateTimeUtil.StringToDateTime(startTime), DateTimeUtil.StringToDateTime(endTime));
        List<FleetDrivingStatisticsResp> voList = new ArrayList<>();
        if (CollUtil.isEmpty(list) || Objects.isNull(list.get(0))) {
            for (Long carId : carIds) {
                FleetDrivingStatisticsResp vo = new FleetDrivingStatisticsResp();
                vo.setCarId(carId);
                Integer mileage = carIdAndMileageMap.get(carId);
                vo.setAllMileage(Objects.isNull(mileage) ? 0L : (long) mileage);
                vo.setRunTime(0L);
                vo.setIdleTime(0L);
                vo.setStillnessTime(0L);
                vo.setMachineName(carIdAndMachineNameMap.get(carId));
                voList.add(vo);
            }
            page.setRecords(voList);
            page.setTotal(0);
            return page;
        }
        Map<Long, CarTravelStatisticsArchive> carIdAndObjMap = list.stream().collect(Collectors.toMap(CarTravelStatisticsArchive::getCarId, val -> val));
        for (Long carId : carIds) {
            FleetDrivingStatisticsResp vo = new FleetDrivingStatisticsResp();
            vo.setCarId(carId);
            Integer mileage = carIdAndMileageMap.get(carId);
            vo.setAllMileage(Objects.isNull(mileage) ? 0L : (long) mileage);
            CarTravelStatisticsArchive archive = carIdAndObjMap.get(carId);
            if (Objects.isNull(archive)) {
                vo.setRunTime(0L);
                vo.setIdleTime(0L);
                vo.setStillnessTime(0L);
            } else {
                vo.setRunTime(Optional.ofNullable(archive.getRunTime()).orElse(0L));
                vo.setIdleTime(Optional.ofNullable(archive.getIdleTime()).orElse(0L));
                vo.setStillnessTime(Optional.ofNullable(archive.getStillnessTime()).orElse(0L));
            }
            vo.setMachineName(carIdAndMachineNameMap.get(carId));
            voList.add(vo);
        }
        page.setRecords(voList);
        return page;
    }

    private Map<Integer, Integer> splitSpeedMileages(List<Position> positions) {
        Map<Integer, Integer> speedMileagesMap = new HashMap<>(4);
        // 数据初始化
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_ZERO_TO_FORTY, 0);
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_FORTY_TO_SIXTY, 0);
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_SIXTY_TO_EIGHTY, 0);
        speedMileagesMap.put(FleetTeamSpeedIntervalConstant.INTERVAL_EIGHTY_TO_MAX, 0);
        if (CollUtil.isEmpty(positions)) {
            return speedMileagesMap;
        }
        for (int i = 0; i < positions.size(); i++) {
            Position curPos = positions.get(i);
            Integer speed = curPos.getSpeed();
            Integer speedInterval = FleetTeamSpeedIntervalEnum.getSpeedInterval(speed);
            Integer mileage = speedMileagesMap.get(speedInterval);
            mileage = mileage + curPos.getSignalMile();
            speedMileagesMap.put(speedInterval, mileage);
        }
        return speedMileagesMap;
    }

    private String getLatestTime(Date requestTime, Integer offset) {
        // 计算开始时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        cal.setTime(requestTime);
        cal.add(Calendar.MINUTE, offset);
        cal.set(Calendar.SECOND, 0);
        Date startTimeDate = cal.getTime();
        return sdf.format(startTimeDate);
    }

    public Position findClosestPositionByTime(List<Position> posLists, Date targetTime) {
        Position closestPosition = null;
        long minDifference = Long.MAX_VALUE;
        for (Position pos : posLists) {
            try {
                Date posDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(pos.getPointDt());
                long timeDifference = Math.abs(posDate.getTime() - targetTime.getTime());
                if (timeDifference < minDifference) {
                    minDifference = timeDifference;
                    closestPosition = pos;
                }
            } catch (ParseException e) {
                // 处理时间格式解析异常
                log.error("findClosestPositionByTime parse time error!!!,pos:{}", JSON.toJSONString(pos), e);
            }
        }
        return closestPosition;
    }

    @NotNull
    private FleetCarLocationVO getFleetCarLocationVO(String location, Integer mapType) {
        FleetCarLocationVO fleetCarLocationVO = new FleetCarLocationVO();
        if (StringUtils.isBlank(location)) {
            return fleetCarLocationVO;
        }
        String[] locationStrArr = location.split("\\|");
        // 开始位置
        if (locationStrArr.length == 1 || locationStrArr.length > 1) {
            String[] locationStr = locationStrArr[0].split(",");
            FleetLocationVO startLocation = new FleetLocationVO();
            startLocation.setLon(Double.parseDouble(locationStr[0]));
            startLocation.setLat(Double.parseDouble(locationStr[1]));
            Coordinate coordinate = calibrateService.calCoordinate(startLocation.getLat(), startLocation.getLon(), mapType);
            startLocation.setLonc(coordinate.getLonc());
            startLocation.setLatc(coordinate.getLatc());
            fleetCarLocationVO.setStartLocation(startLocation);
        }
        // 结束位置
        if (locationStrArr.length == 2) {
            String[] locationStr = locationStrArr[1].split(",");
            FleetLocationVO endLocation = new FleetLocationVO();
            endLocation.setLon(Double.parseDouble(locationStr[0]));
            endLocation.setLat(Double.parseDouble(locationStr[1]));
            Coordinate coordinate = calibrateService.calCoordinate(endLocation.getLat(), endLocation.getLon(), mapType);
            endLocation.setLonc(coordinate.getLonc());
            endLocation.setLatc(coordinate.getLatc());
            fleetCarLocationVO.setEndLocation(endLocation);
        }
        return fleetCarLocationVO;
    }

    private void pointTypeCustom(List<Position> positionList, Integer machineType) {
        if (!Objects.equals(MachineTypeID.S13B, machineType) || CollectionUtils.isEmpty(positionList)) {
            return;
        }
        for (Position position : positionList) {
            String pointTypeDes = PositionBusinessUtil.pointTypeDesCustom(machineType, position.getPointType());
            if (StringUtil.isNotBlank(pointTypeDes)) {
                position.setPointTypeDes(pointTypeDes);
            }
        }
    }





}
