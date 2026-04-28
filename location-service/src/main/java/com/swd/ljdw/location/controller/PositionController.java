package com.swd.ljdw.location.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsDto;
import com.swd.ljdw.api.pojo.alarm.statistics.RemoteCarPowerStatisticsVo;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteGroupByCarSta;
import com.swd.ljdw.api.pojo.device.RemotePositionArchive;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.general.ExportResult;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.general.qimen.RemoteImeiTrail;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarDTO;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarVO;
import com.swd.ljdw.api.pojo.location.business.OverSpeedStaResDto;
import com.swd.ljdw.api.pojo.location.business.RemoteTrancePathDto;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.enums.TrackSegmentStatus;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceResult;
import com.swd.ljdw.api.pojo.location.position.RemotePositionHistoryVO;
import com.swd.ljdw.api.pojo.location.position.RemoteTaskDto;
import com.swd.ljdw.api.pojo.location.position.TrackParamDto;
import com.swd.ljdw.api.pojo.location.position.VoltageAnalysisReqDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteOilOverViewDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteOilOverViewVo;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailVo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.commons.util.TimeStringConverter;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.location.convertor.CarConvertor;
import com.swd.ljdw.location.convertor.GroupByCarStaConvertor;
import com.swd.ljdw.location.convertor.MileageConvertor;
import com.swd.ljdw.location.convertor.PositionArchiveConvertor;
import com.swd.ljdw.location.convertor.PositionConvertor;
import com.swd.ljdw.location.convertor.PositionHistoryConvertor;
import com.swd.ljdw.location.convertor.TaskConvertor;
import com.swd.ljdw.location.entity.dto.business.BussinessDaySta;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsVo;
import com.swd.ljdw.location.entity.dto.business.DrivingAnalysisDto;
import com.swd.ljdw.location.entity.dto.business.OilOverViewDto;
import com.swd.ljdw.location.entity.dto.business.OilOverViewVo;
import com.swd.ljdw.location.entity.dto.business.OilStaBo;
import com.swd.ljdw.location.entity.dto.business.OilStaReq;
import com.swd.ljdw.location.entity.dto.business.OverSpeedDetails;
import com.swd.ljdw.location.entity.dto.business.OverSpeedStaV2VO;
import com.swd.ljdw.location.entity.dto.business.SingleCarAlarmStaDto;
import com.swd.ljdw.location.entity.dto.business.SpeedingDetailsReqDto;
import com.swd.ljdw.location.entity.dto.business.StaBussinessReq;
import com.swd.ljdw.location.entity.dto.mileage.*;
import com.swd.ljdw.location.entity.dto.position.HistoricalTrackSegmentDTO;
import com.swd.ljdw.location.entity.dto.position.HistoryTraceReq;
import com.swd.ljdw.location.entity.dto.position.PositionTempVO;
import com.swd.ljdw.location.entity.dto.position.PositionView;
import com.swd.ljdw.location.entity.dto.position.StatistDriveSpanReq;
import com.swd.ljdw.location.entity.dto.third.CarReq;
import com.swd.ljdw.location.entity.dto.third.Coordinate;
import com.swd.ljdw.location.entity.dto.third.ExcelBaseDto;
import com.swd.ljdw.location.entity.dto.third.GroupByCarSta;
import com.swd.ljdw.location.entity.dto.third.PagableVO;
import com.swd.ljdw.location.entity.po.Position;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import com.swd.ljdw.location.entity.vo.AddressVO;
import com.swd.ljdw.location.entity.vo.OilVolumeAnalysisRes;
import com.swd.ljdw.location.feign.dto.CarGroupReqDto;
import com.swd.ljdw.location.feign.dto.TaskDto;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.feign.service.SpeedDetailsRecordService;
import com.swd.ljdw.location.feign.service.TaskService;
import com.swd.ljdw.location.feign.service.UserService;
import com.swd.ljdw.location.service.AddressConvertFactory;
import com.swd.ljdw.location.service.CalibrateService;
import com.swd.ljdw.location.service.ExcelHeaderBuilderService;
import com.swd.ljdw.location.service.LanguageTransService;
import com.swd.ljdw.location.service.MapService;
import com.swd.ljdw.location.service.MileageConvertService;
import com.swd.ljdw.location.service.MileageService;
import com.swd.ljdw.location.service.PositionArchiveService;
import com.swd.ljdw.location.service.PositionService;
import com.swd.ljdw.location.service.PositionTotalArchiveService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResV2Dto;
import com.swd.ljdw.location.service.tree.AuthService;
import com.swd.ljdw.location.util.CarStatusUtil;
import com.swd.ljdw.location.util.DistanceStaUtil;
import com.swd.ljdw.location.util.ExportPDFUtils;
import com.swd.ljdw.location.util.HistoryFilterUtil;
import com.swd.ljdw.location.util.ListUtils;
import com.swd.ljdw.location.util.LogUtil;
import com.swd.ljdw.location.util.MapUtils;
import com.swd.ljdw.location.util.NumberUtils;
import com.swd.ljdw.location.util.ValidatorUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 位置
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "定位")
@RestController
@RequestMapping("/position")
@Slf4j
public class PositionController extends AbstractController implements RemotePositionService {
    @Autowired
    private PositionService positionService;
    @Autowired
    private CarService carService;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserService userService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private PositionArchiveService positionArchiveService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private SpeedDetailsRecordService speedDetailsRecordService;
    @Autowired
    private MapService mapService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Value("${spring.profiles.active}")
    private String activeProfile;
    @Autowired
    private MileageService mileageService;

    Map<Long, Integer> queryRangeMap = Maps.newHashMap();
    
    public PositionController(){
        queryRangeMap.put(1011L, 7);
        queryRangeMap.put(1012L, 30);
        queryRangeMap.put(1013L, 180);
    }
    
    @Override
    public JsonResult<Boolean> exportNeedAddress(TokenUser userDtoToken) {
        return JsonResponseUtil.succ(positionService.exportNeedAddress(userDtoToken));
    }
    
    @ApiOperation(value = "查询轨迹", notes = "根据条件查询车辆的历史轨迹信息")
    @FunctionVersionCheck(urlMatch = true, functionId = SaasFunctionIdConstant.SAAS_FUNCTION_HISTORY_PLAYBACK,columnKey = "carId" , columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @RequestMapping(value = "/queryHistory", method = {RequestMethod.GET, RequestMethod.POST})
    @Override
    public JsonResult<List<PositionDto>> queryHistory(PositionHistoryReqDto reqDto) {
        List<Position> trackPositions = positionService.queryHistory(reqDto);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(trackPositions));
    }
    
    @Override
    public JsonResult<List<PositionDto>> queryHistoryFeign(PositionHistoryReqDto reqDto) {
        checkHistoryVersion(reqDto.getCarId(), reqDto.getStartTime());
        return queryHistory(reqDto);
    }
    
    
    /**
     * 检查历史轨迹版本（用于API调用）
     * @param carId
     * @param startTime
     */
    private void checkHistoryVersion(Long carId, String startTime) {
        if (Objects.isNull(carId) || carId <= 0L){
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        // 根据carId获取版本，版本如果没有，则去查询是否已经过期的付费版本，有则过期提示，没有则不支持该功能
        String versionId = redisService.get(RedisUtil.getDeviceVersionKey(carId));
        Integer tipTimeRange = 7;
        String nowTime = DateTimeUtil.getNowTime();
        if (StringUtils.isNotBlank(versionId)){
            // 版本并未过期，查看用户到期时间是否过期
            String customExpireTime = remoteCarService.getCustomExpireTimeByCarId(carId).getData();
            Boolean isLife = StringUtils.isBlank(customExpireTime) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, customExpireTime);
            if (isLife){
                Long myMaxFunctionId = 0L;
                String versionKey = RedisUtil.getVersionKey(org.apache.commons.lang3.math.NumberUtils.toLong(versionId, 0L));
                Set<String> functionIdSet = redisService.members(versionKey);
                if (CollectionUtils.isEmpty(functionIdSet) || !functionIdSet.contains(String.valueOf(SaasFunctionIdConstant.SAAS_FUNCTION_HISTORY_PLAYBACK))){
                    throw new BaseException(ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC);
                } else {
                    List<Long> historyFunctionIds = new ArrayList<>(queryRangeMap.keySet());
                    for (String functionIdStr : functionIdSet) {
                        Long functionId = org.apache.commons.lang3.math.NumberUtils.toLong(functionIdStr, 0L);
                        if (historyFunctionIds.contains(functionId) && functionId > myMaxFunctionId){
                            myMaxFunctionId = functionId;
                        }
                    }
                    String endTime = DateTimeUtil.getNowTime();
                    //校验
                    Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
                    Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
                    tipTimeRange = queryRangeMap.get(myMaxFunctionId);
                    endTime = DateTimeUtil.getCorrectTime(endTime);
                    startTime = DateTimeUtil.getCorrectTime(startTime);
                    
                    ValidatorUtils.validTimeSpanApi(startTime, endTime, Boolean.TRUE, tipTimeRange,ErrorTranslateCode.VERSION_CONTRL_SEVEN_DAY_PC);
                }
            } else {
                throw new BaseException(ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC);
            }
        } else {
            RemoteCarResDto carResDto = remoteCarService.getByCarIdFeign(carId).getData();
            if (Objects.isNull(carResDto)){
                throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
            }
            Boolean isLife = StringUtils.isBlank(carResDto.getCustomExpireTime()) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, carResDto.getCustomExpireTime());
            
            if (!isLife){
                throw new BaseException(ErrorTranslateCode.VERSION_CONTRL_EXPIRED_PC);
            }
            long liveTime = DateTimeUtil.diffSeconds(carResDto.getServiceTimeOrigin(), nowTime);
            if (liveTime > 0){
                redisService.setNx(RedisConstant.DEVICE_VERSION_KEY+carId, carResDto.getVersionId().toString(), liveTime , TimeUnit.SECONDS);
            }
        }
    }
    
    @Override
    public JsonResult<List<PositionDto>> queryHistoryForShare(PositionHistoryReqDto reqDto) {
        List<Position> trackPositions = positionService.queryHistory(reqDto);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(trackPositions));
    }
    
    @Override
    public JsonResult<List<DistanceStaResDto>> distanceStaFeign(DistanceStaReqDto distanceStaDto) {
        if (!DateTimeUtil.isValidDate(distanceStaDto.getStartTime()) || !DateTimeUtil.isValidDate(distanceStaDto.getEndTime())) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return this.distanceSta(distanceStaDto);
    }
    
    @Override
    public JsonResult<Void> handleTask(RemoteTaskDto remoteTaskDto) {
        TaskDto taskDto = TaskConvertor.INSTANCE.remoteToLocal(remoteTaskDto);
        taskDto.setTargetEntId(remoteTaskDto.getTargetUserId());
        taskDto.setEntName(remoteTaskDto.getUserName());
        taskDto.setEntId(remoteTaskDto.getUserId());
        taskService.handleTask(taskDto);
        return JsonResponseUtil.succ();
    }
    
    @Override
    public JsonResult<RemoteHistoryTraceResult> queryHistoryData(RemoteHistoryTraceReq historyTraceReq) {
        checkHistoryVersion(historyTraceReq.getCarId(), historyTraceReq.getStartTime());
        TokenUser user = historyTraceReq.getUser();
        List<String[]> result = new ArrayList<>();
        RemoteHistoryTraceResult remoteHistoryTraceResult = new RemoteHistoryTraceResult();
        HistoryTraceReq historyTraceReq1 = new HistoryTraceReq();
        BeanUtils.copyProperties(historyTraceReq, historyTraceReq1);
        remoteHistoryTraceResult.setTableHeads(positionService.queryHistoryData(
                result,
                historyTraceReq1,
                user
        ));
        remoteHistoryTraceResult.setResult(result);
        return JsonResponseUtil.succ(remoteHistoryTraceResult);
    }
    
    @ApiOperation(value = "电压分析", notes = "根据条件查询车辆的电压分析信息")
    @RequestMapping(value = "/voltageAnalysis", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1041, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<PositionDto>> voltageAnalysis(VoltageAnalysisReqDto reqDto) {
        List<Position> trackPositions = positionService.voltageAnalysis(reqDto);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(trackPositions));
    }


    /**
     * 运行概览-获取时间段所有设备的总数据-超时限制
     */
    @ApiOperation("运行概览-获取时间段所有设备的总数据-超时限制")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "entId", value = "目标组织编号(默认自身)", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "groupId", value = "分组，不传则查询所有分组", required = false, dataType = "Long")
    })
    @RequestMapping(value = "/getStaOverviewData", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<DataStatisticDto> getStaOverviewData(Long entId,@RequestParam String startTime,@RequestParam String endTime,Long groupId) {
        TokenUser userDto = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        entId = entId == null ? userDto.getEntId() : entId;
        List<CarDto> cars = new ArrayList<>();
        DataStatisticDto data = new DataStatisticDto();
        Integer count = 0;
        double totalMileage = 0.0;
        long  totalMileageMeter = 0;
        Integer speeds = 0;
        Integer stops = 0;
        if (UserUtils.singleDevice(userDto)) {
            count = 1;
            cars.add(carService.getByCarId(userDto.getUserId()));
        } else {
            JsonResult<List<RemoteCarResDto>> jsonResult = carService.getCarByEntIdAndGroupId(entId, ObjectTypeEnum.ORGANIZATION.getType(), groupId, null);
            count = jsonResult.getTotal();
            cars = Optional.ofNullable(jsonResult).map(JsonResult::getData).map(CarConvertor.INSTANCE::dtoListToVoList).orElse(Collections.emptyList());;
        }
        data.setCount(count);
//        List<List<CarDto>> AllCars = CarStatusUtil.subListByContion(cars, 60);
//        for (List<CarDto> subCars : AllCars) {
//            List<StatusStaOverview> staOverviews = positionService.getStaOverviewData(subCars, startTime, endTime, diffDays);
//            for (StatusStaOverview staOverview : staOverviews) {
//                totalMileage += staOverview.getMileage() / 1000D;
//                totalMileageMeter += staOverview.getMileage();
//                speeds += staOverview.getOverSpeedCount();
//                stops += staOverview.getStopCount();
//            }
//        }

        List<List<CarDto>> allCars = CarStatusUtil.subListByContion(cars, 60);
        List<StatusStaOverview> allStaOverviews = allCars.parallelStream()
                .flatMap(subCars ->
                        positionService.getStaOverviewDataV2(userDto,subCars, startTime, endTime, diffDays).stream()
                )
                .collect(Collectors.toList());
        // 统一处理结果
        for (StatusStaOverview staOverview : allStaOverviews) {
            totalMileage += staOverview.getMileage() / 1000D;
            totalMileageMeter += staOverview.getMileage();
            speeds += staOverview.getOverSpeedCount();
            stops += staOverview.getStopCount();
        }

        data.setSpeeds(speeds);
        data.setStops(stops);
        data.setTotalMileage(totalMileage);
        data.setTotalMileageMeter(totalMileageMeter);
        return JsonResponseUtil.succ(data);
    }

    /* 统计总览 */
    @ApiOperation("统计预览")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "组织ID", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页记录数 默认：20", dataType = "int", paramType = "query", defaultValue = "20"),
            @ApiImplicitParam(name = "pageIndex", value = "当前页数  默认：1", dataType = "int", paramType = "query", defaultValue = "1"),
            @ApiImplicitParam(name = "groupId", value = "分组ID", dataType = "int", paramType = "query"),
    })
    @RequestMapping(value = "/getStaOverview", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<StatusStaOverview>> getStaOverview(Long entId,@RequestParam String startTime,@RequestParam String endTime,
                                                              @RequestParam(defaultValue = "20") Integer pageSize,
                                                              @RequestParam(defaultValue = "1") Integer pageIndex, Long groupId) {
        TokenUser user = getTokenUser();
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        entId = Objects.isNull(entId)?user.getEntId():entId;
        List<CarDto> cars = new ArrayList<>();
        int count;
        if (UserUtils.singleDevice(user)) {
            count = 1;
            cars.add(carService.getByCarId(user.getUserId()));
        } else {
            JsonResult<List<RemoteCarResDto>> result = carService.queryAllImeisByEntIdAndGroupId(entId,groupId,pageIndex,pageSize);
            cars  = CarConvertor.INSTANCE.dtoListToVoList(result.getData());
            count = result.getTotal();
        }
        //modify by saiuna
        return JsonResponseUtil.succ(positionService.getStaOverviewDataV2(user,cars, startTime, endTime, diffDays), count);
    }
    
    @Override
    public JsonResult<List<StatusStaOverview>> getStaOverviewFeign(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "startTime") String startTime,
            @RequestParam(value = "endTime") String endTime,
            @RequestParam(value = "rowCount", required = false) Integer rowCount,
            @RequestParam(value = "pageNO", required = false) Integer pageNO,
            @RequestParam(value = "groupId", required = false) Integer groupId){
        rowCount = rowCount == null ? 20 : rowCount;
        pageNO = pageNO == null ? 1 : pageNO;
        return this.getStaOverview(userId, startTime, endTime, rowCount, pageNO, groupId == null ? null : groupId.longValue());
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.OilStaBo> getStaOilFeign(com.swd.ljdw.api.pojo.device.OilStaReq req, Integer timeZoneSecond) {
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        CarDto car = carService.getByCarId(req.getCarId());
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Integer machineType = car.getMachineType();
        req.setFilterRepeat(req.getFilterRepeat() == null || req.getFilterRepeat());
        // 后续只需要user的时区，所以只用插入时区即可
        TokenUser userDto = new TokenUser();
        userDto.setTimeZone(timeZoneSecond);
        OilStaBo staOil = null;
        if (MachineTypeID.oilStatisticMachineType.contains(machineType)) {
            staOil = positionService.getStaOilStatistics(BeanUtil.copyProperties(req, OilStaReq.class), userDto, car);
        }else if (MachineTypeID.supportOilStatisticMachineType.contains(machineType)){
            staOil = positionService.getStaOil(BeanUtil.copyProperties(req, OilStaReq.class), userDto);
        }
        return JsonResponseUtil.succ(BeanUtil.copyProperties(staOil, com.swd.ljdw.api.pojo.device.OilStaBo.class));
    }

    @Override
    public JsonResult<List<RemoteGroupByCarSta>> getMileageImeiStaFeign(List<String> imeis, String afterArchiveStart, String afterArchiveEnd) {
        List<GroupByCarSta> mileageImeiSta = positionService.getMileageImeiSta(imeis, afterArchiveStart, afterArchiveEnd);
        return JsonResponseUtil.succ(GroupByCarStaConvertor.INSTANCE.localList2Remote(mileageImeiSta));
    }

    @Override
    public JsonResult<List<RemoteGroupByCarSta>> getOverSpeedGroupByImeiFeign(List<String> imeis, String afterArchiveStart, String afterArchiveEnd) {
        List<GroupByCarSta> mileageImeiSta = positionService.getOverSpeedGroupByImei(imeis, afterArchiveStart, afterArchiveEnd);
        return JsonResponseUtil.succ(GroupByCarStaConvertor.INSTANCE.localList2Remote(mileageImeiSta));
    }

    @Override
    public JsonResult<List<RemotePositionArchive>> getArchiveByImeisFeign(List<String> imeis, String afterArchiveStart, String afterArchiveEnd) {
        List<PositionArchive> positionArchive = positionArchiveService.getByImeis(afterArchiveStart, afterArchiveEnd, imeis);
        return JsonResponseUtil.succ(PositionArchiveConvertor.INSTANCE.localList2Remote(positionArchive));
    }

    @Override
    public JsonResult<List<PositionDto>> getByMapWithTimeOut5Feign(Map<String, Object> params) {
        List<Position> positionList = positionService.getByMapWithTimeOut5Batch(params);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(positionList));
    }

    @Override
    public JsonResult<List<RemoteGroupByCarSta>> mileageImeiStaFeign(List<PositionDto> positionsDB) {
        List<GroupByCarSta> groupByCarStas = DistanceStaUtil.mileageImeiSta(PositionConvertor.INSTANCE.toLocalList(positionsDB));
        return JsonResponseUtil.succ(GroupByCarStaConvertor.INSTANCE.localList2Remote(groupByCarStas));
    }

    @Override
    public JsonResult<Integer> getByImeiAndTimeCountFeign(String imei, String startTime, String endTime, Integer mapType) {
        return JsonResponseUtil.succ(positionService.getByImeiAndTimeCount(imei, startTime, endTime, mapType));
    }

    @Override
    public JsonResult<List<PositionDto>> getSeqPageByImeiAndTimeFeign(String imei, String startTime, String endTime, Integer mapType, Integer offset, Integer pageSize) {
        Map<String, Object> params = new HashMap<>();
        params.put("imei", imei);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("offset", offset);
        params.put("pageSize", pageSize);

        List<Position> positions = positionService.getSeqPageByImeiAndTime(params);
        if (positions.size() > 0 && mapType != null) {
            //轨迹校准
            calibrateService.calPosition(positions, mapType);
        }
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(positions));
    }


    @GetMapping(value = "/getStaOverviewExportFeign")
    public JsonResult<RemoteExportResListDto> getStaOverviewExportFeign(@RequestParam(value = "entId") Long entId,
                                                                        @RequestParam(value = "groupId", defaultValue = "0") Long groupId,
                                                                        @RequestParam(value = "startTime") String startTime,
                                                                        @RequestParam(value = "endTime") String endTime){
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        if(entId==null||entId==0){
            entId = userDtoToken.getEntId();
        }
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
//        userId = userId == null ? userDtoToken.getUserId() : userId;
        //权限判断
//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), userDtoToken.getUserType(), userId);
        List<CarDto> cars = new ArrayList<>();
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            CarDto car = carService.getByCarId(userDtoToken.getUserId());
            if (car != null) {
                cars.add(car);
            }
        } else {
            List<Long> carIds = carService.queryAllCarIdsByDeptIdAndGroupId(entId,groupId);
            if(CollectionUtils.isNotEmpty(carIds)){
                cars = carService.getCarUserByCarIds(carIds);
            }
        }
        // 获取当前用户里程设置
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE_LOWER : MileageConstant.MILE_LOWER;
        /*导出标题,国际化*/
        int serialNum = 1;
        String tableHeaders = excelHeaderBuilderService.getStaOverviewTableHeaders(userDtoToken.getLang(), mileageUnit);
        List<List<String>> result = new ArrayList<>();
        ListUtils sUtil = new ListUtils();
        List<List<CarDto>> AllCars = sUtil.subListByContion(cars, 20);
        for (List<CarDto> subCars : AllCars) {
            List<StatusStaOverview> statusStaOverviews = positionService.getStaOverviewDataV2(userDtoToken,subCars, startTime, endTime, diffDays);
            for (StatusStaOverview statusStaOverview : statusStaOverviews) {
                List<String> items = new ArrayList<>();
                items.add(String.valueOf(serialNum++));
                items.add(statusStaOverview.getMachineName());
                // 换算成公里
                BigDecimal mileage = NumberUtil.div(BigDecimal.valueOf(statusStaOverview.getMileage()), 1000, 2);
                items.add(MileageUtil.getMileageByPerfence(mileage.toString(), userDtoToken.getMileageUnit()).getMileage2String());
                items.add(String.valueOf(statusStaOverview.getOverSpeedCount()));
                items.add(String.valueOf(statusStaOverview.getStopCount()));
                result.add(items);
            }
        }
        RemoteExportResListDto res = RemoteExportResListDto
                .builder()
                .tableHeads(tableHeaders)
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }
    /* 统计总览导出 */
    @ApiOperation("统计总览导出")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "entId", value = "目标组织", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "groupId", value = "分组，不传则查询所有分组", required = false, dataType = "integer")
    })
    @RequestMapping(value = "/getStaOverviewExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void getStaOverviewExport(Long entId, Long groupId,@RequestParam String startTime,@RequestParam String endTime, HttpServletResponse response) {
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        if(entId==null||entId==0){
            entId = userDtoToken.getEntId();
        }
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        List<CarDto> cars = new ArrayList<>();
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            CarDto car = carService.getByCarId(userDtoToken.getUserId());
            if (car != null) {
                cars.add(car);
            }
        } else {
            List<Long> carIds = carService.queryAllCarIdsByDeptIdAndGroupId(entId,groupId);
            if(CollectionUtils.isNotEmpty(carIds)){
                cars = carService.getCarUserByCarIds(carIds);
            }
        }
        // 获取当前用户里程设置
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE_LOWER : MileageConstant.MILE_LOWER;
        /*导出标题,国际化*/
        AtomicInteger serialNum = new AtomicInteger(1);
        String tableHeaders = excelHeaderBuilderService.getStaOverviewTableHeaders(userDtoToken.getLang(), mileageUnit);
//        List<List<String>> result = new ArrayList<>();
        ListUtils sUtil = new ListUtils();
        List<List<CarDto>> AllCars = sUtil.subListByContion(cars, 20);
//        for (List<CarDto> subCars : AllCars) {
//            List<StatusStaOverview> statusStaOverviews = positionService.getStaOverviewData(subCars, startTime, endTime, diffDays);
//            for (StatusStaOverview statusStaOverview : statusStaOverviews) {
//                List<String> items = new ArrayList<>();
//                items.add(statusStaOverview.getMachineName());
//                // 换算成公里
//                BigDecimal mileage = NumberUtil.div(BigDecimal.valueOf(statusStaOverview.getMileage()), 1000, 2);
//                items.add(MileageUtil.getMileageByPerfence(mileage.toString(), userDtoToken.getMileageUnit()).getMileage2String());
//                items.add(String.valueOf(statusStaOverview.getOverSpeedCount()));
//                items.add(String.valueOf(statusStaOverview.getStopCount()));
//                result.add(items);
//            }
//        }
        // 1. 并行收集所有StatusStaOverview对象
        List<StatusStaOverview> allStatus = AllCars.parallelStream()
                .flatMap(subCars -> positionService.getStaOverviewDataV2(userDtoToken,subCars, startTime, endTime, diffDays).stream())
                .collect(Collectors.toList()); // 自动线程安全合并

        // 2. 单线程统一处理结果（无需同步）
        List<List<String>> result = allStatus.stream()
                .map(status -> {
                    List<String> items = new ArrayList<>();
                    items.add(String.valueOf(serialNum.getAndIncrement()));
                    items.add(status.getMachineName());
                    BigDecimal mileage = NumberUtil.div(BigDecimal.valueOf(status.getMileage()), 1000, 2);
                    items.add(MileageUtil.getMileageByPerfence(mileage.toString(),
                            userDtoToken.getMileageUnit()).getMileage2String());
                    items.add(String.valueOf(status.getOverSpeedCount()));
                    items.add(String.valueOf(status.getStopCount()));
                    return items;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000) {
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /**
     * 统计总览导出
     */
    @ApiOperation(value = "统计总览")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "groupId", value = "分组ID")
    })
    @RequestMapping(value = "/back/getStaOverviewData", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<DataStatisticDto> getStaOverviewData_backhand(String token, Long userId,@RequestParam String startTime,@RequestParam String endTime,@RequestParam(defaultValue = "0") Long groupId) {
//        UserDto userDtoToken = getUser();
        TokenUser userDtoToken = getTokenUser();
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        userId = userId==null?userDtoToken.getUserId():userId;
        //权限判断
        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), userDtoToken.getUserType(), userId);
        List<CarDto> cars = new ArrayList<>();
        DataStatisticDto data = new DataStatisticDto();
        Integer count = 0;
        double totalMileage = 0.0;
        Integer speeds = 0;
        Integer stops = 0;
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            CarDto car = carService.getByCarId(userId);
            if (car != null) {
                count = 1;
                cars.add(car);
            }
        } else {
            cars.addAll(carService.queryByUserIdAndGroupIdPage(userId, groupId));
        }
        data.setCount(count);
        List<List<CarDto>> AllCars = CarStatusUtil.subListByContion(cars, 20);
        for (List<CarDto> subCars : AllCars) {
            List<StatusStaOverview> staOverviews = positionService.getStaOverview(subCars, startTime, endTime);
            for (StatusStaOverview staOverview : staOverviews) {
                totalMileage += staOverview.getMileage() / 1000D;
                speeds += staOverview.getOverSpeedCount();
                stops += staOverview.getStopCount();
            }
        }
        data.setSpeeds(speeds);
        data.setStops(stops);
        data.setTotalMileage(totalMileage);
        JsonResult<DataStatisticDto> result = JsonResponseUtil.succ(data);
        return result;
    }

    /**
     * -导出概览数据
     */
    @ApiOperation(value = "导出概览数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "groupId", value = "分组ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间")
    })
    @RequestMapping(value = "/back/getStaOverviewExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void getStaOverviewExport_backhand(String token, Long userId,@RequestParam(defaultValue = "0") Long groupId,@RequestParam String startTime,@RequestParam String endTime, HttpServletResponse response) {
//        UserDto userDtoToken = getUser();
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (userId == null) {
            userId = userDtoToken.getUserId();
        }
        //权限判断
        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), userDtoToken.getUserType(), userId);
        List<CarDto> cars = new ArrayList<>();
        Integer count = 0;
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            CarDto car = carService.getByCarId(userId);
            if (car != null) {
                count = 1;
                cars.add(car);
            }
        } else {
            if (count > 0) {
                cars.addAll(carService.queryByUserIdAndGroupIdPage(userId, groupId));
            }
        }
        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<>();
        String lang = userDtoToken.getLang().toUpperCase();
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
        if (lang.contains("CN")) {
            String[] titiles = {"设备名称", "里程（" + mileageUnit +"）", "超速", "停留（次）"};
            result.add(titiles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titiles = {"設備名稱", "里程（" + mileageUnit +"）", "超速", "停留（次）"};
            result.add(titiles);
        } else {
            String[] titiles = {"Target", "Mileage(" + mileageUnit +")", "Overspeed", "Stay(Times)"};
            result.add(titiles);
        }
        List<List<CarDto>> AllCars = CarStatusUtil.subListByContion(cars, 20);
        for (List<CarDto> subCars : AllCars) {
            List<StatusStaOverview> statusStaOverviews = positionService.getStaOverview(subCars, startTime, endTime);
            DecimalFormat df = new DecimalFormat("#.##");
            for (StatusStaOverview statusStaOverview : statusStaOverviews) {
                String mileage2String = MileageUtil.getMileageByPerfence(Double.toString(statusStaOverview.getMileage() / 1000D), userDtoToken.getMileageUnit()).getMileage2String();
                String[] paramArray = {statusStaOverview.getMachineName(), mileage2String, String.valueOf(statusStaOverview.getOverSpeedCount()),
                        String.valueOf(statusStaOverview.getStopCount())};//String.valueOf(statusStaOverview.getFuelConsumptionSum())
                result.add(paramArray);
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }


    public JsonResult<List<MileageDaySta>> getStaOverviewExport_backhand(Long entId, Long groupId,@RequestParam String startTime,@RequestParam String endTime) {
        TokenUser userDto = getTokenUser();
        entId = entId == null ? userDto.getEntId() : entId;
        Long objectId = entId;
        int objectType = UserConstant.USER_TYPE_SAAS;
        if (UserConstant.USER_TYPE_CAR == userDto.getUserType()) {
            objectId = userDto.getUserId();
            objectType = UserConstant.USER_TYPE_CAR;
        }
        
        Integer timeZoneSecond = userDto.getTimeZone();
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /*if (targetUserId == null) {
            targetUserId = userDto.getUserId();
        } else if (!targetUserId.equals(userDto.getUserId()) && !userDto.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
            //权限判断 todo
            authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId);
        }*/
        /**初始化数据*/
        /**时间转换为客户本地时间*/
        String localStart = DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond);
        String localEnd = DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond);
        List<String> dates = DateTimeUtil.getBetweenDates(localStart, localEnd);
        Map<String, MileageDaySta> dateMap = new HashMap<>((int) (dates.size() / 0.75) + 1);
        dates.forEach(item -> dateMap.put(item, new MileageDaySta(item, 0, 0, 0)));
        List<CarDto> carList = carService.getCarByUserAndGroupId(objectId, objectType, groupId, null);
        if (CollUtil.isEmpty(carList)) {
            return JsonResponseUtil.succ(new ArrayList<>(dateMap.values()));
        }
        List<CarDto> cars = new ArrayList<>(carList.size());
        carList.forEach(car -> {
            if (car.getActiveTime() != null) {
                cars.add(car);
            }
        });
        List<List<CarDto>> AllCars = CarStatusUtil.subListByContion(cars, 78);
        List<MileageDaySta> mileageDayStas = new ArrayList<>((int) (cars.size() * diffDays * 3));
        for (List<CarDto> subCars : AllCars) {
            mileageDayStas.addAll(positionService.getStaOverViewByDay(subCars, startTime, endTime, diffDays, timeZoneSecond, diffDays));
        }
        for (MileageDaySta daySta : mileageDayStas) {
            String day = daySta.getDay();
            MileageDaySta sta = dateMap.get(day);
            if (sta == null) {
                continue;
            }
            if (daySta.getMileage() != null) {
                sta.setMileage(sta.getMileage() + daySta.getMileage());
            }
            if (daySta.getStopCount() != null) {
                sta.setStopCount(sta.getStopCount() + daySta.getStopCount());
            }
            if (daySta.getOverSpeedCount() != null) {
                sta.setOverSpeedCount(sta.getOverSpeedCount() + daySta.getOverSpeedCount());
            }
        }
        List<MileageDaySta> result = new ArrayList<>(dateMap.size());
        dateMap.forEach((k, v) -> {
            result.add(v);
        });
        Collections.sort(result, (o1, o2) -> DateTimeUtil.localDateIsBefore(o1.getDay(), o2.getDay()) ? -1 : 1);
        return JsonResponseUtil.succ(result);
    }

    /**
     * 运行统计 日累计 图表
     *
     * @author saiuna
     * @Date: 2021/3/1  17:51
     */
    @ApiOperation("运行总览总数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "组织id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = true, dataType = "String"),
            @ApiImplicitParam(name = "groupId", value = "分组ID，不传则查询所有分组", required = false, dataType = "Long")
    })
    @GetMapping("/getStaOverViewByDay")
    public JsonResult<List<MileageDaySta>> getStaOverviewExport_backhandV2(Long entId, Long groupId,@RequestParam String startTime,@RequestParam String endTime) {
        TokenUser userDto = getTokenUser();
        entId = entId == null ? userDto.getEntId() : entId;
        Long objectId = entId;
        int objectType = UserConstant.USER_TYPE_SAAS;
        if (UserConstant.USER_TYPE_CAR == userDto.getUserType()) {
            objectId = userDto.getUserId();
            objectType = UserConstant.USER_TYPE_CAR;
        }

        Integer timeZoneSecond = userDto.getTimeZone();
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        // 时间转换为客户本地时间
        String localStart = DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond);
        String localEnd = DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond);
        List<String> dates = DateTimeUtil.getBetweenDates(localStart, localEnd);
        Map<String, MileageDaySta> dateMap = new HashMap<>((int) (dates.size() / 0.75) + 1);
        dates.forEach(item -> dateMap.put(item, new MileageDaySta(item, 0, 0, 0)));

        List<CarDto> carList = carService.getCarByUserAndGroupId(objectId, objectType, groupId, null);
        List<String> imeis = carList.stream().map(CarDto::getImei).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(imeis)) {
            return JsonResponseUtil.succ(new ArrayList<>(dateMap.values()));
        }
        List<MileageDayStaFullInfoDto> multiCarDataOverview = mileageService.getMultiCarDataOverviewByDay(imeis, startTime, endTime,userDto.getTimeZone(),true);

        for (MileageDayStaFullInfoDto daySta : multiCarDataOverview) {
            String day = daySta.getDay();
            MileageDaySta sta = dateMap.get(day);
            if (sta == null) {
                continue;
            }
            if (daySta.getMileage() != null) {
                sta.setMileage(sta.getMileage() + daySta.getMileage());
            }
            if (daySta.getStopCount() != null) {
                sta.setStopCount(sta.getStopCount() + daySta.getStopCount());
            }
            if (daySta.getOverSpeedCount() != null) {
                sta.setOverSpeedCount(sta.getOverSpeedCount() + daySta.getOverSpeedCount());
            }
        }
        List<MileageDaySta> result = new ArrayList<>(dateMap.size());
        dateMap.forEach((k, v) -> {
            result.add(v);
        });
        Collections.sort(result, (o1, o2) -> DateTimeUtil.localDateIsBefore(o1.getDay(), o2.getDay()) ? -1 : 1);

        return JsonResponseUtil.succ(result);
    }

    /**
     * 里程统计总览数据
     */
    @ApiOperation(value = "里程统计总览数据", notes = "获取里程统计总览数据")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "登录凭证", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query")
    })
    @RequestMapping(value = "/mileageStaData", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1026, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<MileageData> mileageStaData(Long carId,@RequestParam String startTime,@RequestParam String endTime) {
        TokenUser userDto = getTokenUser();
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        //时间格式校验
        DateTimeUtil.stringToDateTime(startTime);
        DateTimeUtil.stringToDateTime(endTime);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDto.getUserType())) {
            carId = userDto.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        return JsonResponseUtil.succ(positionService.mileageStaData(carId, startTime, endTime, userDto));
    }

    @Override
    public JsonResult<MileageData> mileageStaDataForApi(Long carId, String startTime, String endTime) {
        TokenUser userDto = UserContextHolder.getCurrentUser().get();
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        //时间格式校验
        DateTimeUtil.stringToDateTime(startTime);
        DateTimeUtil.stringToDateTime(endTime);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDto.getUserType())) {
            carId = userDto.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        return JsonResponseUtil.succ(positionService.mileageStaData(carId, startTime, endTime, userDto));
    }

    /**
     * 里程统计详情
     */
    @ApiOperation(value = "里程统计", notes = "里程统计")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "访问令牌", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "设备id", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "imei", value = "设备IMEI号", required = false, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "pageIndex", value = "分页页码", required = false, dataTypeClass = Integer.class, defaultValue = "1", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页数据", required = false, dataTypeClass = Integer.class, defaultValue = "20", paramType = "query")
    })
    @RequestMapping(value = "/mileageStaByDay", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1026, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<MileageDaySta>> mileageStaByDay(Long carId,
                                                           String imei,
                                                           @RequestParam String startTime,
                                                           @RequestParam String endTime,
                                                           @RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                           @RequestParam(required = false, defaultValue = "10000") Integer pageSize
    ) {
        TokenUser userDtoToken = getTokenUser();
        //权限判断
//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        
        // 校验时间分页
        AtomicReference<String> startTimeObj = new AtomicReference<>(startTime);
        AtomicReference<String> endTimeObj = new AtomicReference<>(endTime);
        Integer total = this.decompositionTime(startTimeObj, endTimeObj, pageIndex, pageSize, userDtoToken.getTimeZone());
        
        //时间格式校验
        DateTimeUtil.stringToDateTime(startTimeObj.get());
        DateTimeUtil.stringToDateTime(endTimeObj.get());
        Long carId1 = getCarId(carId, imei);
        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId1, startTimeObj.get(), endTimeObj.get(), userDtoToken.getTimeZone());
        return JsonResponseUtil.succ(mileageDayStas, mileageDayStas.isEmpty() ? 0 : total);
    }

    /**
     * 里程详情批量浏览
     */
//	@RequiresPermissions("device:report:run:mileage")
    @ApiOperation(value = "里程详情批量浏览")
    @ApiImplicitParam(name = "req", value = "车辆请求参数")
    @RequestMapping(value = "/mileageStaByDayBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<MileageDaySta>> mileageStaByDayBatch(MileageStaReq req) {
        TokenUser userDtoToken = getTokenUser();
        String lang = userDtoToken.getLang();
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        Long carId = req.getCarId();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        
        // 校验时间分页
        AtomicReference<String> startTimeObj = new AtomicReference<>(req.getStartTime());
        AtomicReference<String> endTimeObj = new AtomicReference<>(req.getEndTime());
        Integer total = this.decompositionTime(startTimeObj, endTimeObj, req.getPageIndex(), req.getPageSize(), userDtoToken.getTimeZone());
        
        //时间格式校验
        DateTimeUtil.stringToDateTime(startTimeObj.get());
        DateTimeUtil.stringToDateTime(endTimeObj.get());
        /** 判断是否单车用户 */
        if (UserConstant.ACCOUNT_CAR.equals(userDtoToken.getUserType())) {
            carId = userDtoToken.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId, startTimeObj.get(), endTimeObj.get(), userDtoToken.getTimeZone());
        return JsonResponseUtil.succ(mileageDayStas, mileageDayStas.isEmpty() ? 0 : total);
    }

    @GetMapping(value = "/mileageStaByDayExportFeign")
    public JsonResult<RemoteExportResListDto> mileageStaByDayExportFeign(@RequestParam(value = "token",required = false) String token,
                                                                         @RequestParam(value = "carId") Long carId,
                                                                         @RequestParam(value = "startTime") String startTime,
                                                                         @RequestParam(value = "endTime") String endTime){
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        //校验
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == userDtoToken.getUserType()) {
            carId = userDtoToken.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        // 设置速度单位km/h
        String speedUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        // 设置里程单位km
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE.toLowerCase() : MileageConstant.MILE.toLowerCase();
        CarDto carDto = carService.getByCarId(carId);
        if (carDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId, startTime, endTime, userDtoToken.getTimeZone());
        String mileageStaTableHeaders = excelHeaderBuilderService.getMileageStaTableHeaders(userDtoToken, speedUnit, mileageUnit, carDto, startTime, endTime);
        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<>();
        for (MileageDaySta mileageDaySta : mileageDayStas) {
            List<String> items = new ArrayList<>();
            items.add(mileageDaySta.getMachineName());
            items.add(mileageDaySta.getImei());
            items.add(mileageDaySta.getDay());
            items.add(MileageUtil.getMileageByPerfence(Double.toString(mileageDaySta.getMileage() / 1000D), userDtoToken.getMileageUnit()).getMileage2String());
            items.add(mileageDaySta.getOverSpeedCount() + "");
            items.add(mileageDaySta.getOverSpeedValue() + "");
            items.add(mileageDaySta.getStopCount() + "");
            String fuleConsume = "-";
            if (mileageDaySta.getFuelConsumptionSum() != null && mileageDaySta.getFuelConsumptionSum() >= 0) {
                fuleConsume = MileageUtil.getSpeedByPerfence(Double.toString(mileageDaySta.getFuelConsumptionSum()), userDtoToken.getMileageUnit()).getSpeed2String();
            }
            items.add(fuleConsume);
            result.add(items);
        }
        RemoteExportResListDto res = RemoteExportResListDto
                .builder()
                .tableHeads(mileageStaTableHeaders)
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }
    /* 里程详情导出 */
    @ApiOperation(value = "里程统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)")
    })
    @GetMapping(value = "/mileageStaByDayExport")
    @CommonRepeatRequestChecker
    public void mileageStaByDayExport(String token, Long carId, String startTime, String endTime, HttpServletResponse response) {
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        //校验
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserUtils.singleDevice(userDtoToken)) {
            carId = userDtoToken.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        // 设置速度单位km/h
        String speedUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        // 设置里程单位km
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETRE.toLowerCase() : MileageConstant.MILE.toLowerCase();
        CarDto carDto = carService.getByCarId(carId);
        if (carDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<MileageDaySta> mileageDayStas = positionService.mileageStaByDay(carId, startTime, endTime, userDtoToken.getTimeZone());
        String mileageStaTableHeaders = excelHeaderBuilderService.getMileageStaTableHeaders(userDtoToken, speedUnit, mileageUnit, carDto, startTime, endTime);
        /*导出标题,国际化*/
        int serialNum = 1;
        List<List<String>> result = new ArrayList<>();
        for (MileageDaySta mileageDaySta : mileageDayStas) {
            List<String> items = new ArrayList<>();
            items.add(String.valueOf(serialNum++));
            items.add(mileageDaySta.getMachineName());
            items.add(mileageDaySta.getImei());
            items.add(mileageDaySta.getDay());
            items.add(MileageUtil.getMileageByPerfence(Double.toString(mileageDaySta.getMileage() / 1000D), userDtoToken.getMileageUnit()).getMileage2String());
            items.add(mileageDaySta.getOverSpeedCount() + "");
            items.add(mileageDaySta.getOverSpeedValue() + "");
            items.add(mileageDaySta.getStopCount() + "");
            String fuleConsume = "-";
            if (mileageDaySta.getFuelConsumptionSum() != null && mileageDaySta.getFuelConsumptionSum() >= 0) {
                fuleConsume = MileageUtil.getSpeedByPerfence(Double.toString(mileageDaySta.getFuelConsumptionSum()), userDtoToken.getMileageUnit()).getSpeed2String();
            }
            items.add(fuleConsume);
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, mileageStaTableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @ApiOperation(value = "超速详情", notes = "获取车辆在指定时间段内的超速详情")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "用户token", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆id", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页数量", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "pageIndex", value = "当前页数", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "entId", value = "目标组织id", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "组id", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "duration", value = "统计时长", dataTypeClass = Long.class, paramType = "query")
    })
    @RequestMapping(value = "/getOverSpeed", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<OverSpeedDetails>> getOverSpeed(Long carId, @RequestParam String startTime, @RequestParam String endTime,
                                                           @RequestParam(defaultValue = "20") Integer pageSize,
                                                           @RequestParam(defaultValue = "1") Integer pageIndex,
                                                           @RequestParam(defaultValue = "1", required = false) Integer mapType,
                                                           Long entId, Integer groupId, Long duration) {
        TokenUser userDto = getTokenUser();
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //判断是否是单车用户
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDto.getUserType())) {
            carId = userDto.getUserId();
        }

        if (Objects.nonNull(carId)){
            //权限判断
            authService.checkDeviceAuth(userDto, carId);
            //版本判断
            if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_OVER_SPEED_DETAIL)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        userDto.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }

            // 如果有操作权限，则查询这个设备的归属用户是谁，给targetUserId赋值
            CarDto car = carService.getByCarId(carId);
            entId = car.getEntId();
            groupId = car.getCarGroupId();
        }

        if (Objects.isNull(entId)){
            entId = userDto.getEntId();
        }
        if (Objects.isNull(groupId)) {
            groupId = 0;
        }
        SpeedingDetailsReqDto speedingDetailsReqDto = new SpeedingDetailsReqDto();
        speedingDetailsReqDto.setCarId(carId);
        speedingDetailsReqDto.setEntId(entId);
        speedingDetailsReqDto.setPageSize(pageSize);
        speedingDetailsReqDto.setStartTime(startTime);
        speedingDetailsReqDto.setEndTime(endTime);
        speedingDetailsReqDto.setPageIndex(pageSize * (pageIndex - 1));
        speedingDetailsReqDto.setMapType(mapType);
        speedingDetailsReqDto.setCarGroupId(groupId);
        speedingDetailsReqDto.setDuration(duration);

        OverSpeedStaV2VO overSpeedSta = positionService.getOverSpeedV2(speedingDetailsReqDto);
        return JsonResponseUtil.succ(overSpeedSta.getSpeedPositions(), overSpeedSta.getCount());
    }

    @Override
    public JsonResult<List<PositionDto>> getOverSpeedForApi(Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType) {
        TokenUser userDto = UserContextHolder.getCurrentUser().get();
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //判断是否是单车用户
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDto.getUserType())) {
            carId = userDto.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }

        //权限判断
        authService.checkDeviceAuth(userDto, carId);
        OverSpeedStaResDto overSpeedStaResDto = positionService.getOverSpeed(carId, startTime, endTime, rowCount, pageNO, mapType);
        return JsonResponseUtil.succ(overSpeedStaResDto.getSpeedPositions(), overSpeedStaResDto.getCount());
    }


    @GetMapping(value = "/getOverSpeedDetailFeign")
    public JsonResult<List<com.swd.ljdw.api.pojo.location.api.Position>> getOverSpeedDetailFeign(@RequestParam(value = "token",required = false) String token,
                                                                                                 @RequestParam(value = "carId") Long carId,
                                                                                                 @RequestParam(value = "startTime") String startTime,
                                                                                                 @RequestParam(value = "endTime") String endTime,
                                                                                                 @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize,
                                                                                                 @RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                                                                 @RequestParam(value = "mapType", defaultValue = "1") Integer mapType){
        List<com.swd.ljdw.api.pojo.location.api.Position> positions = Collections.emptyList();
        JsonResult<List<Position>> overSpeedDetail = this.getOverSpeedDetail(token, carId, startTime, endTime, pageSize, pageIndex, mapType);
        if (CollectionUtils.isNotEmpty(overSpeedDetail.getData())){
            positions = BeanUtil.copyToList(overSpeedDetail.getData(), com.swd.ljdw.api.pojo.location.api.Position.class);
        }
        return JsonResponseUtil.succ(positions);
    }

    /* 超速详情 */
    @ApiOperation(value = "获取超速详情", notes = "根据车辆id和时间范围获取超速详情")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", dataType = "Integer", paramType = "query", defaultValue = "20"),
            @ApiImplicitParam(name = "pageIndex", value = "页码", dataType = "Integer", paramType = "query", defaultValue = "1"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", paramType = "query", defaultValue = "1")
    })
    @RequestMapping(value = "/getOverSpeedDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<Position>> getOverSpeedDetail(String token, Long carId,@RequestParam String startTime,@RequestParam String endTime,
                                                         @RequestParam(defaultValue = "20") Integer pageSize,@RequestParam(defaultValue = "1") Integer pageIndex,
                                                         @RequestParam(defaultValue = "1") Integer mapType) {

        TokenUser userDtoToken = getTokenUser();
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            carId = userDtoToken.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        authService.checkDeviceAuth(userDtoToken, carId);
        //权限判断
//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        Integer count = positionService.getOverSpeedDetailCount(carId, startTime, endTime);
        List<Position> positions = new ArrayList<Position>();
        if (count > 0) {
            positions.addAll(positionService.getOverSpeedDetail(carId, startTime, endTime, pageSize, pageIndex));
        }
        //校验经纬度
        calibrateService.calPosition(positions, mapType);
        return JsonResponseUtil.succ(positions, count);
    }


    @GetMapping(value = "/getOverSpeedDetailExportFeign")
    public JsonResult<RemoteExportResListDto> getOverSpeedDetailExportFeign(@RequestParam(value = "token",required = false) String token,
                                                                            @RequestParam(value = "carId") Long carId,
                                                                            @RequestParam(value = "startTime") String startTime,
                                                                            @RequestParam(value = "endTime") String endTime,
                                                                            @RequestParam(value = "mapType", defaultValue = "1") Integer mapType){
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            carId = userDtoToken.getUserId();
        }

        Long entId = userDtoToken.getEntId();

        if (Objects.nonNull(carId)){
            //权限判断
            authService.checkDeviceAuth(userDtoToken, carId);
            // 如果有操作权限，则查询这个设备的归属用户是谁，给targetUserId赋值
            CarDto car = carService.getByCarId(carId);
            entId = car.getEntId();
        }

        SpeedingDetailsReqDto speedingDetailsReqDto = new SpeedingDetailsReqDto();
        speedingDetailsReqDto.setCarId(carId);
        speedingDetailsReqDto.setEntId(entId);
        speedingDetailsReqDto.setStartTime(startTime);
        speedingDetailsReqDto.setEndTime(endTime);
        speedingDetailsReqDto.setMapType(mapType);
        List<SpeedingDetailsRecord> speedPositions = speedDetailsRecordService.getOverSpeed(speedingDetailsReqDto);

        // 批量解析地址
        List<AddressVO> addressVOS = AddressConvertFactory.covertToAddressVOs(speedPositions,
                SpeedingDetailsRecord::getStartLon, SpeedingDetailsRecord::getStartLat);
        Map<String, String> addressParseMap = mapService.parseAddressBatch(addressVOS, userDtoToken.getEntId(), userDtoToken.getLang());

        String speedUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getOverSpeedDetailTableHeaders(userDtoToken, null, startTime, endTime, null, speedUnit);

        List<List<String>> result = getResultLists(speedPositions, speedUnit, userDtoToken, addressParseMap);
        RemoteExportResListDto res = RemoteExportResListDto
                .builder()
                .tableHeads(tableHeaders)
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }

    /* 超速详情导出 */
    @ApiOperation(value = "超速详情导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "entId", value = "目标组织id"),
            @ApiImplicitParam(name = "groupId", value = "组id"),
            @ApiImplicitParam(name = "duration", value = "统计时长")
    })
    @RequestMapping(value = "/getOverSpeedDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void getOverSpeedDetailExport(String token, Long carId, @RequestParam String startTime, @RequestParam String endTime,
                                         @RequestParam(defaultValue = "1") Integer mapType, Long entId, Integer groupId, Long duration, HttpServletResponse response) {
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            carId = userDtoToken.getUserId();
        }

        if (Objects.nonNull(carId)){
            //权限判断
            authService.checkDeviceAuth(userDtoToken, carId);
            // 如果有操作权限，则查询这个设备的归属用户是谁，给targetUserId赋值
            CarDto car = carService.getByCarId(carId);
            entId = car.getEntId();
        }

        if (Objects.isNull(entId)){
            entId = userDtoToken.getEntId();
        }
        if (Objects.isNull(groupId)) {
            groupId = 0;
        }
        SpeedingDetailsReqDto speedingDetailsReqDto = new SpeedingDetailsReqDto();
        speedingDetailsReqDto.setCarId(carId);
        speedingDetailsReqDto.setEntId(entId);
        speedingDetailsReqDto.setStartTime(startTime);
        speedingDetailsReqDto.setEndTime(endTime);
        speedingDetailsReqDto.setMapType(mapType);
        speedingDetailsReqDto.setCarGroupId(groupId);
        speedingDetailsReqDto.setDuration(duration);
        List<SpeedingDetailsRecord> speedPositions = speedDetailsRecordService.getOverSpeed(speedingDetailsReqDto);

        String speedUnit = MileageConstant.PREFENCE_KM.equals(userDtoToken.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getOverSpeedDetailTableHeaders(userDtoToken, null, startTime, endTime, null, speedUnit);

        List<List<String>> result = new ArrayList<>();
        int xh = 1;
        List<String> items;
        String lang = userDtoToken.getLang().toUpperCase();
        for (SpeedingDetailsRecord item : speedPositions) {
            startTime = DateTimeUtil.DateTimeToString(item.getStartTime());
            endTime = DateTimeUtil.DateTimeToString(item.getEndTime());
            BigDecimal speed = BigDecimal.valueOf(item.getSpeed());
            BigDecimal speedLimit = BigDecimal.valueOf(item.getSpeedLimit());
            Integer distance = item.getDistance();
            String distanceStr = "0";
            // 如果用户里程设置是英里，速度单位从km/h转换成mph
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
                SpeedConvertDTO speedLimitConvertDTO = mileageConvertService.kmh2Mph(speedLimit);
                speedLimit = speedLimitConvertDTO.getSpeed();

                MileageConvertDTO mileageConvertDTO = mileageConvertService.m2Mi(BigDecimal.valueOf(distance));
                distanceStr = String.valueOf(mileageConvertDTO.getMileage());
            } else {
                MileageConvertDTO mileageConvertDTO = mileageConvertService.m2Km(BigDecimal.valueOf(distance));
                distanceStr = String.valueOf(mileageConvertDTO.getMileage());
            }

            String location = PlatformConstant.foreignURL + item.getStartLat() + "," + item.getStartLon();
            if (lang.contains("CN")) {//国内
                location = PlatformConstant.interiorURL + PlatformConstant.latStr + item.getStartLat() + "&" + PlatformConstant.lngStr + item.getStartLon();
            }

            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(item.getMachineName());
            items.add(DateTimeUtil.convertUtc0ToLocalTime(startTime, userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(endTime, userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
            items.add(speed + "");
            items.add(speedLimit + "");
            items.add(TimeStringConverter.convertToHHMMSS(String.valueOf(item.getDuration())));
            items.add(distanceStr + "");
            items.add(location);
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000) {
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @NotNull
    private List<List<String>> getResultLists(List<SpeedingDetailsRecord> speedPositions, String speedUnit, TokenUser userDtoToken, Map<String, String> addressParseMap) {
        List<List<String>> result=new ArrayList<>();
        int xh = 1;
        List<String> items;
        for(SpeedingDetailsRecord item: speedPositions){
            String startTime = DateTimeUtil.DateTimeToString(item.getStartTime());
            String endTime = DateTimeUtil.DateTimeToString(item.getEndTime());
            BigDecimal speed = BigDecimal.valueOf(item.getSpeed());
            BigDecimal speedLimit = BigDecimal.valueOf(item.getSpeedLimit());
            Integer distance = item.getDistance();
            String distanceStr = "0";
            // 如果用户里程设置是英里，速度单位从km/h转换成mph
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)){
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
                SpeedConvertDTO speedLimitConvertDTO = mileageConvertService.kmh2Mph(speedLimit);
                speedLimit = speedLimitConvertDTO.getSpeed();

                MileageConvertDTO mileageConvertDTO = mileageConvertService.m2Mi(BigDecimal.valueOf(distance));
                distanceStr = String.valueOf(mileageConvertDTO.getMileage());
            } else {
                MileageConvertDTO mileageConvertDTO = mileageConvertService.m2Km(BigDecimal.valueOf(distance));
                distanceStr = String.valueOf(mileageConvertDTO.getMileage());
            }

            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(item.getMachineName());
            items.add(DateTimeUtil.convertUtc0ToLocalTime(startTime, userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(endTime, userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
            items.add(speed + "");
            items.add(speedLimit + "");
            items.add(TimeStringConverter.convertToHHMMSS(String.valueOf(item.getDuration())));
            items.add(distanceStr + "");
            items.add(AddressConvertFactory.getAddressFromMap(addressParseMap, item, SpeedingDetailsRecord::getStartLon, SpeedingDetailsRecord::getStartLat));
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        return result;
    }

    /* 停车详情 */
    @ApiOperation(value = "停车详情", notes = "获取指定车辆在指定时间范围内的停车详情")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token", required = true, dataTypeClass = String.class, paramType = "header"),
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间，格式为yyyy-MM-dd HH:mm:ss", required = true, dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "acc", value = "acc状态", dataTypeClass = Boolean.class, paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "行数", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "pageIndex", value = "页码", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "stopInterval", value = "停车间隔", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataTypeClass = Integer.class, paramType = "query")
    })
    @RequestMapping(value = "/getStopDetail", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1028, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<StopDetail>> getStopDetail(Long carId,@RequestParam String startTime,@RequestParam String endTime, Boolean acc,
                                                      @RequestParam(defaultValue = "20") Integer pageSize,@RequestParam(defaultValue = "1") Integer pageIndex,
                                                      Integer stopInterval,@RequestParam(defaultValue = "1") Integer mapType) {
        TokenUser userDtoToken = getTokenUser();
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            carId = userDtoToken.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        //权限判断
//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        authService.checkDeviceAuth(userDtoToken, carId);
        PagableVO<StopDetail> pagableVO = positionService.getStopDetail(carId, startTime, endTime, acc, pageSize, pageIndex, stopInterval, mapType);
        JsonResult<List<StopDetail>> result = JsonResponseUtil.succ(pagableVO.getData());
        result.setTotal(pagableVO.getTotal());
        return result;
    }

    /* 停车详情导出 */
    @ApiOperation("停车详情导出")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车俩id"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "acc", value = "是否统计acc"),
            @ApiImplicitParam(name = "stopInterval", value = "停留时长"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getStopDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void getStopDetailExport(String token, Long carId, String startTime, String endTime, Boolean acc, HttpServletResponse response, Integer stopInterval, Integer mapType) {
        TokenUser userDtoToken = getTokenUser();
        positionService.getStopDetailExport(token,  carId,  startTime, endTime, acc, response, stopInterval, mapType, userDtoToken);
    }
    
    @Override
    public JsonResult<ExportResult> getStopDetailExportFeign(Long carId, String startTime, String endTime, Boolean acc, Integer stopInterval, Integer mapType, TokenUser user) {
        return JsonResponseUtil.succ(positionService.getStopDetailExportFeign(carId, startTime, endTime, acc, stopInterval, mapType, user));
    }


    /**
     * 行程统计
     */
    @ApiOperation(value = "行程统计", notes = "根据查询条件统计车辆行驶里程")
    @ApiImplicitParam(name = "DistanceStaReqDto", value = "DistanceStaReqDto", required = true, dataTypeClass = DistanceStaReqDto.class)
    @RequestMapping(value = "/distanceSta", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1030, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<DistanceStaResDto>> distanceSta(@RequestBody DistanceStaReqDto distanceStaReqDto) {
        PageVO<DistanceStaResDto> pageVO = positionService.distanceSta(distanceStaReqDto, 31);
        return JsonResponseUtil.succ(pageVO.getData(),(int) pageVO.getTotal());
    }

    /**
     * 行程统计V2
     * 2025.12 按轨迹逻辑走
     */
    @ApiOperation(value = "行程统计V2", notes = "根据查询条件统计车辆行驶里程")
    @ApiImplicitParam(name = "DistanceStaReqV2Dto", value = "DistanceStaReqV2Dto", required = true, dataTypeClass = DistanceStaReqV2Dto.class)
    @RequestMapping(value = "/distanceStaV2", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<DistanceStaResV2Dto>> distanceStaV2(@RequestBody DistanceStaReqV2Dto distanceStaReqDto) {
        Page<DistanceStaResV2Dto> pageVO = positionService.distanceStaV2(distanceStaReqDto, 31);
        return JsonResponseUtil.succ(pageVO.getRecords(),(int) pageVO.getTotal());
    }

    /**
     * 行程统计统计数据
     */
    @ApiOperation(value = "行程统计", notes = "根据查询条件统计车辆行驶里程")
    @ApiImplicitParam(name = "DistanceStaDto", value = "DistanceStaDto", required = true, dataTypeClass = DistanceStaReqDto.class)
    @RequestMapping(value = "/distanceSta/statistics")
    @FunctionVersionCheck(functionId = 1030, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult distanceStaStatistics(@RequestBody DistanceStaReqDto distanceStaDto) {
        //获取全部数据
        distanceStaDto.setPageIndex(-1);
        DistanceStaStatisticsVo distanceStaStatisticsVo = positionService.distanceStaStatistics(distanceStaDto);
        return JsonResponseUtil.succ(distanceStaStatisticsVo);
    }

    @ApiOperation(value = "行程统计总览V2", notes = "根据查询条件统计车辆行驶里程")
    @ApiImplicitParam(name = "DistanceStaReqV2Dto", value = "DistanceStaReqV2Dto", required = true, dataTypeClass = DistanceStaReqV2Dto.class)
    @RequestMapping(value = "/distanceSta/statisticsV2")
    @FunctionVersionCheck(functionId = 1030, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<DistanceStaStatisticsV2Vo> distanceStaStatisticsV2(@RequestBody DistanceStaReqV2Dto distanceStaDto) {
        //获取全部数据
        distanceStaDto.setPageIndex(-1);
        DistanceStaStatisticsV2Vo distanceStaStatisticsVo = positionService.distanceStaStatisticsV2(distanceStaDto);
        return JsonResponseUtil.succ(distanceStaStatisticsVo);
    }

    @RequestMapping(value = "/distanceStaExportFeign", method = {RequestMethod.GET})
    public JsonResult<RemoteExportResListDto> distanceStaExportFeign(@RequestParam(value = "carId") Long carId,
                                                                     @RequestParam(value = "startTime") String startTime,
                                                                     @RequestParam(value = "endTime") String endTime,
                                                                     @RequestParam(value = "intervalTime") Long intervalTime,
                                                                     @RequestParam(value = "mileage") Integer mileage,
                                                                     @RequestParam(value = "driveTime") Integer driveTime){
        TokenUser userDto = getTokenUser();
        setUserPerfence(userDto);
        if (UserUtils.singleDevice(userDto)){
            carId = userDto.getUserId();
        }
        ExcelBaseDto excelBaseDto = positionService.createDistanceStaExportData(userDto, carId, startTime, endTime, intervalTime, mileage, driveTime);
        RemoteExportResListDto res = RemoteExportResListDto
                .builder()
                .tableHeads(excelBaseDto.getTableHeaders())
                .result(excelBaseDto.getRows())
                .build();
        return JsonResponseUtil.succ(res);
    }


    /* 运行统计导出*/
    @ApiOperation("行程统计导出")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, dataType = "String"),
            @ApiImplicitParam(name = "intervalTime", value = "停留时长（单位：秒）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "mileage", value = "里程（单位：公里）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "driveTime", value = "行驶时长（单位：分钟）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/distanceStaExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void distanceStaExport( Long carId, String startTime, String endTime, Long intervalTime,
                                   Integer mileage, Integer driveTime, HttpServletResponse response) {
        TokenUser userDto = getTokenUser();
        setUserPerfence(userDto);
        positionService.distanceStaExport(userDto, carId, startTime, endTime, intervalTime, mileage, driveTime, response);
    }



    /* 运行统计导出V2*/
    @ApiOperation("行程统计导出V2")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, dataType = "String"),
            @ApiImplicitParam(name = "intervalTime", value = "停留时长（单位：秒）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "mileage", value = "里程（单位：公里）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "driveTime", value = "行驶时长（单位：分钟）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "status", value = "行驶状态", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "filter", value = "是否过滤轨迹漂移", required = false, dataType = "Boolean"),

    })
    @RequestMapping(value = "/distanceStaExportV2", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void distanceStaExportV2( Long carId, String startTime, String endTime, Long intervalTime,
                                     Integer mileage, Integer driveTime,Integer status, Boolean filter, HttpServletResponse response) {
        TokenUser userDto = getTokenUser();
        setUserPerfence(userDto);
        DistanceStaReqV2Dto distanceStaReqV2Dto = new DistanceStaReqV2Dto()
                .setCarId(carId)
                .setStartTime(startTime)
                .setEndTime(endTime)
                .setIntervalTime(intervalTime)
                .setDriveTime(driveTime)
                .setMileage(mileage)
                .setPointType(0)
                .setStatus(TrackSegmentStatus.of(status))
                .setFilter(filter);
        distanceStaReqV2Dto.setPageIndex(-1);
        positionService.distanceStaExportV2(userDto, distanceStaReqV2Dto, response);
    }

    /**
     * 怠速统计
     */
    @ApiOperation(value = "怠速统计")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "stopInterval", value = "怠速时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "rowCount", value = "行数"),
            @ApiImplicitParam(name = "pageNO", value = "页码")
    })
    @RequestMapping(value = "/getIdlingDetail", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1032, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<StopDetail>> getIdlingDetail( Long carId, String startTime, String endTime, Integer stopInterval,
                                                         @RequestParam(required = false, defaultValue = "1") Integer mapType,
                                                         @RequestParam(required = false, defaultValue = "20") Integer pageSize,
                                                         @RequestParam(required = false, defaultValue = "1") Integer pageIndex) {
        TokenUser userDto = getTokenUser();
        //校验
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDto.getUserType())) {
            carId = userDto.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        //权限判断
//        authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        Integer totalCount = 0;
        List<StopDetail> stopDetails = new ArrayList<>();
        Integer stopTime = 180;
        if (stopInterval != null && stopInterval > 0) {
            stopTime = stopInterval;
        }
        CarDto carDto = carService.getBasebyCarId(carId);
        if (carDto == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String imei = carDto.getImei();
        List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime, null);
        // TODO 之前这里有一些怠速统计用户的过滤，暂时不知道业务，注释掉,我草，后人改前人写的代码
//        boolean isFilter = IdlingFilterBuffer.getInstance().containsKey(carDto.getUserId().toString());
//        if (isFilter) {
//            totalCount = DistanceStaUtil.getIdlingDetailByPageFilter(positions, carId, stopTime, pageIndex, pageSize, stopDetails);
//        } else {
            totalCount = DistanceStaUtil.getIdlingDetailByPage(positions, carId, stopTime, pageIndex, pageSize, stopDetails);
//        }
        //校验经纬度
        for (StopDetail detail : stopDetails) {
            if (detail.getLat() != null && detail.getLon() != null) {
                Coordinate coordinate = calibrateService.calCoordinate(detail.getLat(), detail.getLon(), mapType);
                detail.setLatc(coordinate.getLatc());
                detail.setLonc(coordinate.getLonc());
            }
        }
        return JsonResponseUtil.succ(stopDetails, totalCount);
    }

    /**
     * 怠速详情导出
     */
    @ApiOperation("怠速详情导出")
    @ApiImplicitParams({
//            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "stopInterval", value = "怠速时间")
    })
    @RequestMapping(value = "/getIdlingDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1032, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @CommonRepeatRequestChecker
    public void getIdlingDetailExport( Long carId, String startTime, String endTime, HttpServletResponse response, Integer stopInterval) {
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        positionService.getIdlingDetailExport(carId, startTime, endTime, response, stopInterval, userDtoToken);
    }

    /**
     * 怠速统计导出PDF
     */
    @ApiOperation(value = "怠速统计导出PDF")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "stopInterval", value = "怠速时间")
    })
    @RequestMapping(value = "/getIdlingDetailPDF", method = {RequestMethod.GET, RequestMethod.POST})
    public void getIdlingDetailPDF(String token, Long carId, String startTime, String endTime, HttpServletResponse response, Integer stopInterval) {
        TokenUser userDtoToken = getTokenUser();
        //校验
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        /** 判断是否单车用户 */
        if (Objects.equals(UserConstant.USER_TYPE_CAR, userDtoToken.getUserType())) {
            carId = userDtoToken.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        //权限判断
//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        List<StopDetail> stopDetails = new ArrayList<StopDetail>();
        Integer stopTime = 180;
        if (stopInterval != null && stopInterval > 0) {
            stopTime = stopInterval;
        }

        String imei = carService.getImei(carId);
        List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime, null);
        DistanceStaUtil.getStopDetailAndAccByPage(positions, carId, true, stopTime, 1, 1000, stopDetails);

        /*导出标题,国际化*/
        List<List<String>> result = new ArrayList<List<String>>();
        String lang = userDtoToken.getLang();
        //导出表头
        String tableHeaders = excelHeaderBuilderService.getIdlingDetailPDFTableHeaders(userDtoToken);

        for (StopDetail stopDetail : stopDetails) {
            if (lang.toUpperCase().contains("CN")) {//国内
                String[] paramArray = {DateTimeUtil.convertUtc0ToLocalTime(stopDetail.getStartTime(), userDtoToken.getTimeZone()), DateTimeUtil.convertUtc0ToLocalTime(stopDetail.getEndTime(), userDtoToken.getTimeZone()), languageTransService.getDateTimeString(stopDetail.getStopTime(), lang), PlatformConstant.interiorURL + PlatformConstant.latStr + stopDetail.getLat() + "&" + PlatformConstant.lngStr + stopDetail.getLon()};
                result.add(Arrays.asList(paramArray));
            } else {
                String[] paramArray = {DateTimeUtil.convertUtc0ToLocalTime(stopDetail.getStartTime(), userDtoToken.getTimeZone()), DateTimeUtil.convertUtc0ToLocalTime(stopDetail.getEndTime(), userDtoToken.getTimeZone()), languageTransService.getDateTimeString(stopDetail.getStopTime(), lang), PlatformConstant.foreignURL + stopDetail.getLat() + "," + stopDetail.getLon()};
                result.add(Arrays.asList(paramArray));
            }
        }
        ExportPDFUtils.exprotPDF(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result);

    }

    /**
     * 油量统计--暂留
     *
     * @author saiuna
     * @Date: 2021/3/8  16:44
     */
    @ApiOperation("油量统计--暂留")
    @ApiImplicitParam(name = "req", value = "OilStaReq")
    @GetMapping(value = "/getStaOil")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_OIL_STATISTICS, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<OilStaBo> getStaOil(OilStaReq req) {
        TokenUser userDto = getTokenUser();
        req.setCarId(UserUtils.singleDevice(userDto)?userDto.getUserId():req.getCarId());
        return getOilStaBoJsonResult(req, userDto);
    }

    @ApiOperation(value = "油量统计url")
    @GetMapping("/getStaOilByUrl")
    public JsonResult<OilStaBo> getStaOilByUrl(OilStaReq req) {
        Long taskId = req.getTaskId();
        if (taskId == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        // 获取任务导出时间
        TaskDto task = taskService.getById(taskId);
        String updateTime = task.getUpdateTime();
        if (updateTime.isEmpty() || !task.getExportDataType().equals(ExportTypeEnum.STA_Export.getType()) || task.getState() != 4) {
            // 更新时间为空，或导出类型不是“统计类型”，或 任务状态不是“已完成”
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        // 校验是否过期
        String nowTime = DateTimeUtil.getNowTime();
        if (DateTimeUtil.compare_date(DateTimeUtil.addDays(updateTime, 30), nowTime)) {
            // 超过一个月，链接过期
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        TokenUser userOnlyNeedTimeZone = new TokenUser();
        userOnlyNeedTimeZone.setTimeZone(Objects.isNull(req.getTimeZoneSecond()) ? 8 * 3600 : req.getTimeZoneSecond());
        JsonResult<OilStaBo> staOil = this.getOilStaBoJsonResult(req, userOnlyNeedTimeZone);
        staOil.getData().setExportTime(updateTime);
        return staOil;
    }

    @NotNull
    private JsonResult<OilStaBo> getOilStaBoJsonResult(OilStaReq req, TokenUser user) {
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        CarDto car = carService.getByCarId(req.getCarId());
        if (car == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        Integer machineType = car.getMachineType();
        req.setFilterRepeat(req.getFilterRepeat() == null || req.getFilterRepeat());
        OilStaBo staOil = null;
        if (Objects.isNull(req.getTimeZoneSecond())){
            req.setTimeZoneSecond(user.getTimeZone());
        }
        if (MachineTypeID.oilStatisticMachineType.contains(machineType)) {
            staOil = positionService.getStaOilStatistics(req, user, car);
        }else if (MachineTypeID.supportOilStatisticMachineType.contains(machineType)){
            staOil = positionService.getStaOil(req, user, car);
        }
        return JsonResponseUtil.succ(staOil);
    }
    
    @ApiOperation("油量统计--暂留")
    @ApiImplicitParam(name = "req", value = "OilStaReq")
    @GetMapping(value = "/getCalibrateTheOilLevel")
    public JsonResult<OilVolumeAnalysisRes> getCalibrateTheOilLevel(OilStaReq req, HttpServletRequest request) {
        TokenUser user = getTokenUser();
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        Assert.notNull(req.getCarId(), ErrorTranslateCode.CAR_ID_ISNULL);
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        CarDto car = carService.getByCarId(req.getCarId());
        if (car == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        Integer machineType = car.getMachineType();
        req.setFilterRepeat(req.getFilterRepeat() == null || req.getFilterRepeat());
        OilVolumeAnalysisRes staOils = null;
        if (MachineTypeID.oilStatisticMachineType.contains(machineType)) {
            staOils = positionService.getCalibrateTheOilLevel(req, car);
        }
        return JsonResponseUtil.succ(staOils);
    }

    /**
     * 油量统计导出
     */
    @ApiOperation(value = "油量统计导出")
    @ApiImplicitParam(name = "req", value = "油量统计请求参数")
    @GetMapping(value = "/getStaOilExport")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_OIL_STATISTICS, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @CommonRepeatRequestChecker
    public void getStaOilExport(OilStaReq req, HttpServletResponse response) {
        TokenUser userDto = getTokenUser();
        setUserPerfence(userDto);
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        req.setFilterRepeat(false);
        req.setTimeZoneSecond(userDto.getTimeZone());
        req.setCarId(UserUtils.singleDevice(userDto)?userDto.getUserId():req.getCarId());
        Assert.notNull(req.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        positionService.getStaOilExport(userDto, req, response);
    }
    
    @ApiOperation("油量明细导出")
    @ApiImplicitParam(name = "req", value = "OilStaReq")
    @GetMapping(value = "/getOilDetailExport")
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_OIL_STATISTICS, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public void getOilDetailExport(OilStaReq req, HttpServletResponse response) {
        req.setFilterRepeat(false);
        OilStaBo oilStaBo = this.getStaOil(req).getData();
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        positionService.getOilDetailExport(user, oilStaBo, req, response);
    }
    
    @ApiOperation(value = "获取油量总览")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "entId", value = "目标组织id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "filter", value = "是否过滤, 默认过滤", required = false, dataType = "Boolean", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "分组id", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageIndex", value = "页码", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页数量", required = false, dataType = "Integer", paramType = "query")
    })
    @GetMapping(value = "/getOilOverView")
    public JsonResult<OilOverViewVo> getOilOverView(OilOverViewDto reqDto) {
        TokenUser user = getTokenUser();
        String startTime = reqDto.getStartTime();
        String endTime = reqDto.getEndTime();
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
        
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        // 校验用户是否拥有查看权限
        // authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_USER, reqDto.getDeptId());
        reqDto.setEntId(reqDto.getEntId() == null ? user.getEntId() : reqDto.getEntId());
        reqDto.setMapType(reqDto.getMapType() == null ? MapConstant.MAP_BAIDU : reqDto.getMapType());
        reqDto.setFilter(reqDto.getFilter() == null || reqDto.getFilter());
        reqDto.setGroupId(reqDto.getGroupId() == null ? 0 : reqDto.getGroupId());
        reqDto.setPageIndex(reqDto.getPageIndex() == null ? 1 : reqDto.getPageIndex());
        reqDto.setPageSize(reqDto.getPageSize() == null ? 20 : reqDto.getPageSize());
        return JsonResponseUtil.succ(positionService.getOilOverView(reqDto, user));
    }
    
    @ApiOperation(value = "导出油量总览")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "deptId", value = "目标用户id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "filter", value = "是否过滤, 默认过滤", required = false, dataType = "Boolean", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "分组id", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageIndex", value = "页码", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageSize", value = "每页数量", required = false, dataType = "Integer", paramType = "query")
    })
    @GetMapping(value = "/getOilOverViewExport")
    @CommonRepeatRequestChecker
    public void getOilOverViewExport(OilOverViewDto reqDto, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        
        String startTime = reqDto.getStartTime();
        String endTime = reqDto.getEndTime();
        Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
        
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        // todo 校验用户是否拥有导出权限
        // authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_USER, reqDto.getTargetUserId());
        reqDto.setEntId(reqDto.getEntId() == null ? user.getEntId() : reqDto.getEntId());
        reqDto.setMapType(reqDto.getMapType() == null ? MapConstant.MAP_BAIDU : reqDto.getMapType());
        reqDto.setFilter(reqDto.getFilter() == null || reqDto.getFilter());
        reqDto.setGroupId(reqDto.getGroupId() == null ? 0 : reqDto.getGroupId());
        positionService.getOilOverViewExport(reqDto, user, response);
    }

    /* 查询温度统计 */
    @ApiOperation(value = "查询温度统计")
    @ApiImplicitParam(name = "positionHistoryReqDto", value = "位置历史信息vo")
    @RequestMapping(value = "/queryTemperature", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<Position>> queryTemperature(PositionHistoryReqDto reqDto) {
        TokenUser userDtoToken = getTokenUser();
        return JsonResponseUtil.succ(positionService.queryTemperature(reqDto, userDtoToken));
    }

    /**
     * 温度统计导出, 可对应多个温度
     *
     * @author: saiuna
     * @Date: 2020/9/17  11:28
     */
    @ApiOperation(value = "温度统计导出, 可对应多个温度")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "interval", value = "间隔时间"),
    })
    @RequestMapping(value = "/tempByImeiExcel", method = {RequestMethod.GET, RequestMethod.POST})
    public void tempByImeiExcel(String token, Long carId, String startTime, String endTime, Integer mapType,
                                Long interval, HttpServletResponse response) {
        List<List<String>> result = positionService.getTempExportData(token, carId, startTime, endTime, mapType, interval);
        ExportExcelUtils.exportExcelByList(response, null, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /**
     * 温度统计导出, 可对应多个温度 PDF
     *
     * @author: saiuna
     * @Date: 2020/9/17  11:28
     */
    @ApiOperation(value = "温度统计导出, 可对应多个温度 PDF")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "interval", value = "间隔时间")
    })
    @RequestMapping(value = "/tempByImeiPDF", method = {RequestMethod.GET, RequestMethod.POST})
    public void tempByImeiPDF(String token, Long carId, String startTime, String endTime, Integer mapType,
                              Long interval, HttpServletResponse response) {
        List<List<String>> result = positionService.getTempExportData(token, carId, startTime, endTime, mapType, interval);
        ExportPDFUtils.exprotPDF(response, result, DateTimeUtil.getNowTimeyyyyMMdd());
    }


    @RequestMapping("/mileageStatisticByCarId")
    public JsonResult<CarMileageSta> mileageStatisticByCarId(String token, Long carId, String currentTimeLocal) {
        UserDto userDtoToken = getUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        //权限判断
        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        CarDto car = carService.getByCarId(carId);
        Integer timeZoneSecond = userDtoToken.getTimeZoneSecond();
        String utcEndTime = DateTimeUtil.getUTCNowTime();
        if (CharSequenceUtil.isNotBlank(currentTimeLocal) && Boolean.TRUE.equals(DateTimeUtil.isValidDate(currentTimeLocal))) {
            utcEndTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.stringToDateTime(currentTimeLocal).getTime());
        }
        String localTime = DateTimeUtil.convertUtc0ToLocalTime(utcEndTime, timeZoneSecond);
        Long dayMileage = null;
        Long monthMileage = null;
        Integer threeDayOilVol = null;
        Double hundredKmOilVol = null;

        //当天里程
        Long dayStart = System.currentTimeMillis();
        String localDayStartTime = new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(DateTimeUtil.stringToDateTime(localTime));
        String utcDayStartTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.stringToDateTime(localDayStartTime).getTime());
        List<Position> dayPositions = positionService.getByImeiAndTime(car.getImei(), utcDayStartTime, utcEndTime, null);
        dayPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), dayPositions, 180L, false);
        GroupByCarSta dayMileageSta = DistanceStaUtil.mileageSumForSingalImei(dayPositions);
        if (dayMileageSta != null) {
            dayMileage = Long.valueOf(dayMileageSta.getMileage());
        }
        Long dayEnd = System.currentTimeMillis();
        log.info("dayMileage耗时=" + (dayEnd - dayStart));
        //当月里程
        Long monthStart = System.currentTimeMillis();
        String localMonthStartTime = new SimpleDateFormat("yyyy-MM-01 00:00:00").format(DateTimeUtil.stringToDateTime(localTime));
        String utcMonthStartTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.stringToDateTime(localMonthStartTime).getTime());
        List<Position> monthPositions = positionService.getByImeiAndTime(car.getImei(), utcMonthStartTime, utcEndTime, null);
        log.info("monthMileage查询耗时=" + (System.currentTimeMillis() - monthStart) + ";数据量" + monthPositions.size());
        monthPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), monthPositions, 180L, false);
        log.info("monthMileage查询过滤耗时=" + (System.currentTimeMillis() - monthStart));
        GroupByCarSta monthMileageSta = DistanceStaUtil.mileageSumForSingalImei(monthPositions);
        if (monthMileageSta != null) {
            monthMileage = Long.valueOf(monthMileageSta.getMileage());
        }
        Long monthEnd = System.currentTimeMillis();
        log.info("monthMileage总耗时=" + (monthEnd - monthStart));
        //近3天里程及百公里油耗
        Long threeDayStart = System.currentTimeMillis();
        String twoDaysAgo = DateTimeUtil.addDays(localTime, -2);
        String threeDayStartTime = new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(DateTimeUtil.stringToDateTime(twoDaysAgo));
        List<Position> threeDayPositions = positionService.getByImeiAndTime(car.getImei(), threeDayStartTime, utcEndTime, null);
        // 油量统计不过滤停留点
        threeDayPositions = HistoryFilterUtil.filterPosition(Boolean.TRUE, car.getMachineType(), threeDayPositions, 180L, true);
        GroupByCarSta threeDayMileageSta = DistanceStaUtil.mileageSumForSingalImei(threeDayPositions);
        if (threeDayMileageSta != null && Long.valueOf(threeDayMileageSta.getMileage()) > 0) {
            Long threeDayMileage = Long.valueOf(threeDayMileageSta.getMileage());
            threeDayOilVol = DistanceStaUtil.oilVolumeSta(threeDayPositions);
            if (threeDayOilVol != null) {
                hundredKmOilVol = threeDayOilVol * 1000 * 100D / threeDayMileage;
                hundredKmOilVol = Double.valueOf(NumberUtils.numFormat(hundredKmOilVol, 2));
            }
        }
        Long threeDayEnd = System.currentTimeMillis();
        log.info("threeDayOilVol耗时=" + (threeDayEnd - threeDayStart));
        //百公里油耗,用户填写的默认值
        if (hundredKmOilVol == null && car.getFuelConsumption() != null) {
            hundredKmOilVol = car.getFuelConsumption() * 1D;
        }
        CarMileageSta carSta = new CarMileageSta(dayMileage, monthMileage, threeDayOilVol, hundredKmOilVol);
        return JsonResponseUtil.succ(carSta);
    }

    /**
     * 获取最后一个有轨迹的点
     */
    @ApiOperation(value = "获取最后一个有轨迹的点", notes = "获取最后一个有轨迹的点")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID", dataTypeClass = Long.class, required = true),
            @ApiImplicitParam(name = "token", value = "用户Token", dataTypeClass = String.class, required = true)
    })
    @RequestMapping(value = "/getLastPoint", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Position> getLatsPoint(@RequestParam Long carId) {
        TokenUser userDto = getTokenUser();
        //权限判断
        //authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        if (!userService.checkDeviceAuth(userDto, carId)){
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        //权限判断
        CarDto car = carService.getByCarId(carId);
        if (car == null || car.getCarId() == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //TODO 待优化，sql 时间倒序差速度过慢
        Position position = positionService.getLastHourPositionByImei(car.getImei());
        return JsonResponseUtil.succ(position);
    }


    private static Semaphore semaphore = new Semaphore(10);

    /* 查询轨迹，UTC时间 */
    //专门给第三方做的
    @ApiOperation(value = "查询轨迹，UTC时间")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "imei", value = "IMEI号"),
            @ApiImplicitParam(name = "starttime", value = "开始时间，UTC时间"),
            @ApiImplicitParam(name = "endtime", value = "结束时间，UTC时间")
    })
    @RequestMapping(value = "/queryHistoryPosition", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<Map<String, Object>>> queryHistoryPosition(String token, String imei, String starttime, String endtime) {
        try {
            UserDto userDtoToken = getUser();

            //校验
            Assert.hasLength(imei, DetailedErrorType.PARAM_IS_NULL);
            Assert.hasLength(starttime, DetailedErrorType.PARAM_IS_NULL);
            Assert.hasLength(endtime, DetailedErrorType.PARAM_IS_NULL);
            Long diffDays = DateTimeUtil.diffDays(endtime, starttime);
            if (diffDays < 0 || diffDays > 31) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            //权限判断
            CarDto car = carService.getByImei(imei);
            if (car == null || car.getCarId() == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
            if (!semaphore.tryAcquire()) {
                return JsonResponseUtil.fail(AbbreviatedErrorType.DISASTER_RECOVERY_ERROR);
            }
            //统一都不做过滤处理
            Boolean filter = false;
            List<PositionView> positions = positionService.getHistoryPosition(imei, starttime, endtime, MapConstant.MAP_ORI, filter, car);

            //转成json进行映射处理
            if (positions == null || positions.isEmpty()) {
                return JsonResponseUtil.succ(Collections.emptyList());
            }
            //数据格式转换
            String[][] mappers = {{"Time", "pointDt"},
                    {"Longitude", "lon"},
                    {"Latitude", "lat"},
                    {"Velocity", "speed"},
                    {"Angle", "dir"},
                    {"Locate", "pointType"},
                    {"ACC", "accStatus"},
                    {"Miles", "signalMile"},
                    {"LevelNum", "voltage"},
                    {"Temperature", "temperature"},//-255
                    {"Oil", "oil"},//-255
                    {"AlarmS", "alarm"},
                    {"Remark", "remark"}};

            Object[][] defaultValues = {{"Time", ""},
                    {"Longitude", ""},
                    {"Latitude", ""},
                    {"Velocity", ""},
                    {"Angle", ""},
                    {"Locate", ""},
                    {"ACC", ""},
                    {"Miles", ""},
                    {"LevelNum", ""},
                    {"Temperature", -255},//-255
                    {"Oil", -255},//-255
                    {"AlarmS", ""},
                    {"Remark", ""}};
            Map<String, Object> defaultValueMap = new HashMap<>();
            for (Object[] defaultValue : defaultValues) {
                defaultValueMap.put(defaultValue[0].toString(), defaultValue[1]);
            }

            List<Map<String, Object>> jsonList = new ArrayList<>(positions.size());
            for (PositionView position : positions) {
                Map<String, Object> resultJO = new HashMap<>();
                Map<String, Object> jsonDB = BeanUtil.beanToMap(position);
                for (int i = 0; i < mappers.length; i++) {
                    String[] mapper = mappers[i];
                    //设置默认值
                    Object defaultValue = defaultValueMap.get(mapper[0]);
                    if (defaultValue != null) {
                        resultJO.put(mapper[0], defaultValue);
                    }
                    if (jsonDB.get(mapper[1]) != null) {
                        if ("voltage".equals(mapper[1])) {
                            jsonDB.put(mapper[1], Long.parseLong(jsonDB.get(mapper[1]).toString()) / 1000D);
                        }
                        resultJO.put(mapper[0], jsonDB.get(mapper[1]));
                    }
                }
                jsonList.add(resultJO);
            }
            return JsonResponseUtil.succ(jsonList);
        } finally {
            semaphore.release();
        }
    }

    @ApiOperation(value = "根据IMEI查询油量信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/queryOilByImei", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<PositionView>> queryOilByImei(String token, Long carId, String startTime, String endTime,
                                                         @RequestParam(defaultValue = "1", required = false) Integer mapType) {

        UserDto userDtoToken = getUser();
        //校验
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //权限判断
        CarDto car = carService.getByCarId(carId);
        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
        List<PositionView> statisDataList = positionService.queryOilByImei(car.getImei(), startTime, endTime);
        //校验经纬度
        for (PositionView pos : statisDataList) {
            if (pos.getLat() != null && pos.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
                pos.setLatc(coor.getLatc());
                pos.setLonc(coor.getLonc());
            }
        }
        return JsonResponseUtil.succ(statisDataList);
    }

    /**
     * 待废弃，字段变更导致！app端不更新不能用，待强制更新APP段时移除
     *
     * @author: saiuna
     * @Date: 2020/9/18  13:48
     * @deprecated
     */
    @ApiOperation(value = "查询温度数据(待废弃)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "interval", value = "时间间隔")
    })
    @RequestMapping(value = "/queryTempByImei", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<PositionView>> queryTempByImei(String token, Long carId, String startTime, String endTime,
                                                          @RequestParam(defaultValue = "1", required = false) Integer mapType, Long interval) {
        UserDto userDtoToken = getUser();
        //校验
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //权限判断
        CarDto car = carService.getByCarId(carId);
        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
        List<PositionView> statisDataList = positionService.queryTempByImei(car.getImei(), startTime, endTime);
        //校验经纬度
        for (PositionView pos : statisDataList) {
            if (pos.getLat() != null && pos.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
                pos.setLatc(coor.getLatc());
                pos.setLonc(coor.getLonc());
            }
        }
        return JsonResponseUtil.succ(statisDataList);
    }

    @ApiOperation(value = "queryTempByImeiFour")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "interval", value = "间隔")
    })
    @PostMapping(value = "/queryTempByImeiFour")
    public JsonResult<List<PositionTempVO>> queryTempByImeiFour(@RequestParam Long carId,@RequestParam String startTime,@RequestParam String endTime,
                                                                @RequestParam(defaultValue = "1", required = false) Integer mapType, Long interval) {
        TokenUser userDtoToken = getTokenUser();
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        //权限判断
        CarDto car = carService.getByCarId(carId);
        //todo 权限校验
        //authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
        List<PositionTempVO> statisDataList = positionService.queryTempByImeiFour(car.getImei(), startTime, endTime);
        //时间间隔为秒
        if (interval != null && interval > 0) {
            statisDataList = timeIntervalFilterVO(statisDataList, interval);
        }
        //校验经纬度
        for (PositionTempVO pos : statisDataList) {
            if (pos.getLat() != null && pos.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
                pos.setLatc(coor.getLatc());
                pos.setLonc(coor.getLonc());
            }
        }
        return JsonResponseUtil.succ(statisDataList);
    }

    private List<PositionTempVO> timeIntervalFilterVO(List<PositionTempVO> positionTempVO, Long interval) {
        if (positionTempVO == null || positionTempVO.isEmpty() || interval == null || interval.equals(0L)) {
            return positionTempVO;
        }
        //查询数据开始结束时间
        SimpleDateFormat sdf = new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT);

        long startTimeQuery = 0;
        long endTimeQuery = 0;
        try {
            startTimeQuery = sdf.parse((positionTempVO.get(0).getPointDt())).getTime() / 1000;
            endTimeQuery = sdf.parse(positionTempVO.get(positionTempVO.size() - 1).getPointDt()).getTime() / 1000;

            long initialCapacity = (endTimeQuery - startTimeQuery) / interval + 2;
            List<Long> timeSpans = new ArrayList<>((int) initialCapacity);
            for (long i = startTimeQuery; i < endTimeQuery; i = i + interval) {
                timeSpans.add(i);
            }
            //按时间间隔进行数据的过滤
            List<PositionTempVO> filterPositions = new ArrayList<>((int) initialCapacity);
            int i = 0;
            for (; i < timeSpans.size() - 1; i++) {
                long spanStart = timeSpans.get(i);
                long spanEnd = timeSpans.get(i + 1);
                int dataIndex = 0;
                for (int j = dataIndex; j < positionTempVO.size(); j++) {
                    long dataTime = sdf.parse(positionTempVO.get(j).getPointDt()).getTime() / 1000;
                    if (dataTime >= spanStart && dataTime < spanEnd) {
                        filterPositions.add(positionTempVO.get(j));
                        dataIndex++;
                        break;
                    }
                }
            }
            return filterPositions;
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }


    /**
     * 温度统计导出
     */
    @ApiOperation(value = "温度统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "interval", value = "间隔时间")
    })
    @RequestMapping(value = "/queryTempByImeiExcel", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryTempByImeiExcel(String token, Long carId, String startTime, String endTime,
                                     @RequestParam(defaultValue = "1", required = false) Integer mapType,
                                     Long interval, HttpServletResponse response) {

//        UserDto userDtoToken = getUser();
////        Integer timeZoneSecond = userDtoToken.getTimeZoneSecond();
//        //校验
//        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
//        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
//        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
//        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
//        //权限判断
//        CarDto car = carService.getByCarId(carId);
//        authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, car.getCarId());
//        List<Position> statisDataList = positionService.getByImeiAndTime(car.getImei(), startTime, endTime, mapType);
//        //时间间隔
//        if (interval != null && interval > 0) {
//            statisDataList = timeIntervalFilterFast(statisDataList, interval);
//        }
//        //校验经纬度
//        for (Position pos : statisDataList) {
//            if (pos.getLat() != null && pos.getLon() != null) {
//                Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
//                pos.setLatc(coor.getLatc());
//                pos.setLonc(coor.getLonc());
//            }
//        }
//        List<String[]> result = new ArrayList<String[]>();
//        String lang = userDtoToken.getLang().toUpperCase();
//        if (lang.contains("CN")) {
//            String[] titles = {"序号", "开始时间", "结束时间", "温度范围", "经纬度"};
//            result.add(titles);
//        } else if (lang.contains("HK") || lang.contains("TW")) {
//            String[] titles = {"序號", "開始時間", "結束時間", "溫度範圍", "經緯度"};
//            result.add(titles);
//        } else {
//            String[] titles = {"Number", "Start time", "End time", "Temperature range", "Longitude and latitude"};
//            result.add(titles);
//        }
//        PositionView startView = ExDataUtil.exDataParse(statisDataList.get(0));
//        startView = startView == null ? new PositionView() : startView;
//        int temp = startView.getTemperature() == null ? 0 : startView.getTemperature();
//        String staTime = statisDataList.get(0).getPointDt();
//        int j = 1;
//        String stime = null, eTime = null, sTem = null, eTem = null, lat = null, lon = null;
//        for (int i = 1; i < statisDataList.size(); i++) {
//            PositionView tempView = ExDataUtil.exDataParse(statisDataList.get(i));
//            tempView = tempView == null ? new PositionView() : tempView;
//            int subTemp = tempView.getTemperature() == null ? 0 : tempView.getTemperature();
//            if (temp != subTemp && Math.abs(subTemp - temp) >= 2) {
//                sTem = temp + "";
//                eTem = subTemp + "";
//                stime = staTime;
//                eTime = statisDataList.get(i).getPointDt();
//                lat = statisDataList.get(i).getLatc() + "";
//                lon = statisDataList.get(i).getLonc() + "";
//                String[] paramArray = {j + "", stime, eTime, sTem + "° To " + eTem + "°", lat + "," + lon};
//                result.add(paramArray);
//
//                temp = subTemp;
//                staTime = eTime;
//                j++;
//            }
//        }
//        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }


    /* 查询轨迹导出*/
    @ApiOperation(value = "轨迹导出")
    @RequestMapping(value = "/queryHistoryExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryHistoryExport(HistoryTraceReq historyTraceReq, HttpServletResponse response) {
//        UserDto userDtoToken = getUser();
        TokenUser userDtoToken = getTokenUser();
        setUserPerfence(userDtoToken);
        //校验
        Assert.notNull(historyTraceReq.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(historyTraceReq.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(historyTraceReq.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        CarDto car = carService.getByCarId(historyTraceReq.getCarId());
        historyTraceReq.setImei(car.getImei());
        historyTraceReq.setMachineName(car.getMachineName());
        Long diffDays = DateTimeUtil.diffDays(historyTraceReq.getEndTime(), historyTraceReq.getStartTime());
        if (diffDays < 0 || diffDays > 7) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        TaskDto taskDto = new TaskDto();
        taskDto.setBusinessType(3);
        taskDto.setExportType(historyTraceReq.getExportType());
        taskDto.setTargetUserId(userDtoToken.getUserId());
        taskDto.setUserId(userDtoToken.getUserId());
        taskDto.setUserName(userDtoToken.getUserName());

        taskDto.setTargetEntId(userDtoToken.getUserId());
        taskDto.setEntId(userDtoToken.getUserId());
        taskDto.setEntName(userDtoToken.getUserName());

        taskDto.setSubflag(Boolean.TRUE);
        taskDto.setBaseParams(JSONUtil.toJsonStr(historyTraceReq));
        taskDto.setStateParams(historyTraceReq.getStateParams());
        taskDto.setUserDtoToken(userDtoToken);
        //国内定制用户采用异步下载方式
        if (Boolean.TRUE.equals(positionService.exportNeedAddress(userDtoToken))) {
            taskService.handleTask(taskDto);
        } else {
            positionService.queryHistoryExport(historyTraceReq, userDtoToken, response);
        }
    }
    
    @PostMapping("/queryHistoryExportFeign")
    public void queryHistoryExportFeign(@RequestBody RemoteHistoryTraceReq historyTraceReq, HttpServletResponse response) {
        this.queryHistoryExport(PositionConvertor.INSTANCE.remoteHisReqToLocal(historyTraceReq), response);
    }

    /**
     * 今日里程+总里程
     */
    @ApiOperation("今日里程+总里程")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "目标用户编号(默认自身)", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "imei", value = "imei设备号")
    })
    @GetMapping("/mileageSta")
    public JsonResult<MileageStaDto> mileageSta(Long carId, String imei) {
        MileageStaDto result = new MileageStaDto();
        TokenUser tokenUser = getTokenUser();
        carId = getCarId(carId, imei);
        // 今日里程
        int todayMileages = mileageService.getTodayMileage(carId, tokenUser.getTimeZone());
        result.setTodayMileages(todayMileages);
        PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carId);
        int totalMileages = positionTotalArchive == null ? todayMileages : (todayMileages + positionTotalArchive.getMileages());
        result.setTotalMileages(totalMileages);
        return JsonResponseUtil.succ(result);
    }
    
    @Override
    public JsonResult<RemoteMileageStaDto> mileageStaFeign(Long carId, String imei) {
        return Optional.ofNullable(mileageSta(carId, imei))
                .map(JsonResult::getData)
                .map(MileageConvertor.INSTANCE::toRemoteDto)
                .map(JsonResponseUtil::succ)
                .orElse(new JsonResult<>(ResponseCode.FAIL));
    }

    @RequestMapping(value = "/statisticDriveSapn", method = {RequestMethod.GET, RequestMethod.POST})
    @ApiOperation(value = "行程统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "timeSpans", value = "时间区间"),
            @ApiImplicitParam(name = "intervalTime", value = "间隔")
    })
    @FunctionVersionCheck(functionId = SaasFunctionIdConstant.SAAS_FUNCTION_TRIP_STATISTICS, columnKey = "carId")
    public JsonResult<List<CarMileageStaMore>> statisticDriveSapn(StatistDriveSpanReq spanReq) {
        TokenUser userDtoToken = getTokenUser();
        Assert.notNull(spanReq.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        //权限判断 todo
        //authService.authUserOperaCar(userDtoToken.getUserType(), userDtoToken.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        List<CarMileageStaMore> staMoreList = JSONUtil.toList(spanReq.getTimeSpans(), CarMileageStaMore.class);
        if (staMoreList == null || staMoreList.isEmpty()) {
            return JsonResponseUtil.succ();
        }
        //时间格式的校验
        for (CarMileageStaMore staMore : staMoreList) {
            DateTimeUtil.stringToDateTime(staMore.getStartTime());
            DateTimeUtil.stringToDateTime(staMore.getEndTime());
        }
        positionService.statisticDriveSapn(spanReq.getCarId(), staMoreList, spanReq.getIntervalTime());
        return JsonResponseUtil.succ(staMoreList);
    }

//    @ApiOperation(value = "充电统计")
//    @ApiImplicitParam(name = "carChargingStaDto", value = "充电统计dto")
//    @GetMapping(value = "/getChargingSta")
//    public JsonResult<List<CarPowerStatisticsVo>> getChargingSta(CarPowerStatisticsDto carPowerStatisticsDto) {
//        TokenUser userDto = getTokenUser();
//        if(carPowerStatisticsDto.getDeptId()==null||carPowerStatisticsDto.getDeptId()==0){
//            carPowerStatisticsDto.setDeptId(userDto.getDeptId());
//        }
//
//        ValidatorUtils.validParmsOfTime(carPowerStatisticsDto.getStartTime(), carPowerStatisticsDto.getEndTime());
//        JsonResult<List<CarPowerStatisticsVo>> jsonResult = positionService.getChargingSta(carPowerStatisticsDto, userDto);
//        jsonResult.setPageIndex(carPowerStatisticsDto.getPageIndex());
//        jsonResult.setPageSize(carPowerStatisticsDto.getPageSize());
//        return jsonResult;
//    }

//    @ApiOperation(value = "充电统计导出")
//    @ApiImplicitParam(name = "carChargingStaDto", value = "充电统计dto")
//    @GetMapping(value = "/getChargingStaExport")
//    public void getChargingStaExport(CarPowerStatisticsDto carPowerStatisticsDto, HttpServletResponse response) {
//        TokenUser userDto = getTokenUser();
//        ValidatorUtils.validParmsOfTime(carPowerStatisticsDto.getStartTime(), carPowerStatisticsDto.getEndTime());
//        positionService.getChargingStaExport(carPowerStatisticsDto, userDto, response);
//    }

    /**------------------------------------------------业务导出报表专用-----------------------------------------------------*/
    /**
     * 导出业务报表 ： 导出批量车辆的 行驶时间，停留时间，里程的日统计报表 以及当天的起始时间及位置
     *
     * @author saiuna
     * @Date: 2021/4/14  10:35
     */
    @ApiOperation(value = "导出业务报表")
    @ApiImplicitParam(name = "req", value = "统计报表业务请求参数")
    @RequestMapping(value = "/export/bussiness", method = {RequestMethod.GET, RequestMethod.POST})
    public void exportBussiness(StaBussinessReq req, HttpServletResponse response) {
        UserDto userDto = getUser();
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        Long userId = userDto.getUserId();
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        if (req.getTargetUserId() != null) {
            authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_AGENT, req.getTargetUserId(), userDto.getParentId());
            userId = req.getTargetUserId();
        }
        if (req.getCarId() != null) {
            authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_CAR, req.getCarId(), userDto.getParentId());
        }
        boolean isSub = req.getSubFlag() != null && req.getSubFlag();

        List<CarDto> cars = new ArrayList<>();
        if (req.getCarId() != null) {
            CarDto car = carService.getBasebyCarId(req.getCarId());
            cars.add(car);
        } else if (isSub) {
            cars.addAll(carService.getCarsWithSub(userId));
        } else {
            CarGroupReqDto carReq = new CarGroupReqDto();
            carReq.setUserId(userId);
            cars.addAll(carService.getCarsByBaseCndition(carReq));
        }

        List<CarDto> activeCar = new ArrayList<>(cars.size());
        //仅查询已激活的设备
        cars.forEach(car -> {
            if (car.getActiveTime() != null) {
                activeCar.add(car);
            }
        });
        List<BussinessDaySta> bussinessDayStas = new ArrayList<>(activeCar.size());
        if (!activeCar.isEmpty()) {
            for (CarDto car : activeCar) {
                bussinessDayStas.addAll(positionService.getBussinessSta(userDto, userId, car, startTime, endTime, req.getTimeZoneSecond(), req.getMapType()));
            }
        }

        String lang = userDto.getLang();
        if (!bussinessDayStas.isEmpty()) {
            Map<Long, String> carIdUserMap = new HashMap<>();
            carIdUserMap.put(userDto.getUserId(), userDto.getName());

            Set<Long> userIdSet = new HashSet<>();
            activeCar.forEach(car -> userIdSet.add(car.getUserId()));
            List<Long> userIds = new ArrayList<>(userIdSet);

            List<UserDto> nameAndUserIdDtos = new ArrayList<>(activeCar.size());
            List<List<Long>> subList = ListUtils.subList(userIds, 1900);
            for (List<Long> sub : subList) {
                nameAndUserIdDtos.addAll(userService.getNameAndUserId(sub));
            }
            nameAndUserIdDtos.forEach(us -> carIdUserMap.put(us.getUserId(), us.getName()));
            bussinessDayStas.forEach(sta -> sta.setUserName(carIdUserMap.get(sta.getUserId())));
        }
        List<String[]> result = new ArrayList<>();
        String[] titles = {"日期", "设备名称", "所属用户", "行驶里程(km)", "行驶时长", "停留时间", "开始时间", "开始位置", "结束时间", "结束位置"};
        result.add(titles);

        for (BussinessDaySta daySta : bussinessDayStas) {
            String[] paramArray = {daySta.getDay(), daySta.getMachineName(), daySta.getUserName(), daySta.getMileage().toString(),
                    languageTransService.getDateTimeString(daySta.getDrivingTime().intValue() / 1000, lang),
                    languageTransService.getDateTimeString(daySta.getStopTime().intValue() / 1000, lang),
                    daySta.getStartTime(), daySta.getStartAddress(), daySta.getEndTime(), daySta.getEndAddress()};
            result.add(paramArray);
        }
        ExportExcelUtils.exportExcel(response, "masaka_", result, true);
    }

    /**
     * 康洁： 导出批量车辆的 行驶时间，停留时间，里程的日统计报表 以及当天的起始时间及位置
     *
     * @author saiuna
     * @Date: 2021/4/14  10:35
     */
    @ApiOperation(value = "康洁导出批量车辆日统计报表", notes = "导出批量车辆的行驶时间、停留时间、里程的日统计报表以及当天的起始时间及位置")
    @ApiImplicitParam(name = "req", value = "统计报表业务请求参数")
    @GetMapping(value = "/kj/bussiness")
    public JsonResult<List<BussinessDaySta>> kangjie(StaBussinessReq req) {
        UserDto userDto = getUser();
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        Long userId = userDto.getUserId();

        ValidatorUtils.validParmsOfTime(startTime, endTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        if (req.getTargetUserId() != null) {
            authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_AGENT, req.getTargetUserId(), userDto.getParentId());
            userId = req.getTargetUserId();
        }

        if (req.getCarId() != null) {
            authService.authUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_CAR, req.getCarId(), userDto.getParentId());
        }

        boolean isSub = req.getSubFlag() != null && req.getSubFlag();

        List<CarDto> cars = new ArrayList<>();
        if (req.getCarId() != null) {
            CarDto car = carService.getBasebyCarId(req.getCarId());
            cars.add(car);
        } else if (isSub) {
            cars.addAll(carService.getCarsWithSub(userId));
        } else {
            CarGroupReqDto carReq = new CarGroupReqDto();
            carReq.setUserId(userId);
            cars.addAll(carService.getCarsByBaseCndition(carReq));
        }

        List<CarDto> activeCar = new ArrayList<>(cars.size());
        //仅查询已激活的设备
        cars.forEach(car -> {
            if (car.getActiveTime() != null) {
                activeCar.add(car);
            }
        });
        List<BussinessDaySta> bussinessDayStas = new ArrayList<>(activeCar.size());
        if (!activeCar.isEmpty()) {

            for (CarDto car : activeCar) {
                bussinessDayStas.addAll(positionService.getBussinessSta(userDto, userId, car, startTime, endTime, req.getTimeZoneSecond(), req.getMapType()));
            }

            if (!bussinessDayStas.isEmpty()) {
                Map<Long, String> carIdUserMap = new HashMap<>();
                carIdUserMap.put(userDto.getUserId(), userDto.getName());

                Set<Long> userIdSet = new HashSet<>();
                activeCar.forEach(car -> userIdSet.add(car.getUserId()));
                List<Long> userIds = new ArrayList<>(userIdSet);

                List<UserDto> nameAndUserIdDtos = new ArrayList<>(activeCar.size());
                List<List<Long>> subList = ListUtils.subList(userIds, 1900);
                for (List<Long> sub : subList) {
                    nameAndUserIdDtos.addAll(userService.getNameAndUserId(sub));
                }
                nameAndUserIdDtos.forEach(us -> carIdUserMap.put(us.getUserId(), us.getName()));
                bussinessDayStas.forEach(sta -> sta.setUserName(carIdUserMap.get(sta.getUserId())));
            }
        }
        JsonResult<List<BussinessDaySta>> succ = JsonResponseUtil.succ();
        succ.setData(bussinessDayStas);
        succ.setTotal(bussinessDayStas.size());
        succ.setPageIndex(req.getPageIndex());
        succ.setPageSize(req.getPageSize());
        return succ;
    }

//	new BussinessDaySta(day, car.getCarId(), car.getUserId(), imei, car.getMachineName()))

    @GetMapping(value = "/test")
    public JsonResult<BussinessDaySta> kangjie() {
        BussinessDaySta sta = new BussinessDaySta("2021-05-31", 11L, 1681L, "imei", "火箭");
        sta.setStartAddress(null);
        sta.setEndAddress(null);
        return JsonResponseUtil.succ(sta);
    }

    @ApiOperation("查询有历史轨迹的区间")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "times", value = "时间区间,多个区间使用逗号隔开,格式yyyy-MM", required = true, dataType = "String")
    })
    @GetMapping(value = "/existsByTime")
    public JsonResult<List<String>> existsByTime(Long carId, String times) {
        TokenUser userDto = getTokenUser();
       List<String> days = positionService.existsByTime(carId, times, userDto);
        return JsonResponseUtil.succ(days);
    }

    @ApiOperation("查询有历史轨迹的区间V2")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "times", value = "时间区间,多个区间使用逗号隔开,格式yyyy-MM", required = true, dataType = "String")
    })
    @GetMapping(value = "/existsByTimeV2")
    public JsonResult<List<HistoricalTrackSegmentDTO>> existsByTimeV2(Long carId, String times) {
        TokenUser userDto = getTokenUser();
        List<HistoricalTrackSegmentDTO> historicalTrackSegmentDTOList = positionService.getHistoricalTrackSegmentDTOListV2(carId, times, userDto);
        return JsonResponseUtil.succ(historicalTrackSegmentDTOList);
    }


    /**
     * 单车概览 >> 获取指定日期范围的里程-报警数量
     *
     * @Date: 2021/2/1  13:54
     */
    @ApiOperation("单车概览 >> 获取指定日期范围的里程-报警数量")
    @ApiImplicitParam(name = "req", value = "CarReq")
    @PostMapping("/singleCar/view")
    public JsonResult<SingleCarAlarmStaDto> getMileageOverViewByCarId(@RequestBody CarReq req) {
        TokenUser userDto = getTokenUser();
        String lang = userDto.getLang();
        req.setUserId(userDto.getUserId());
        req.setUserType(userDto.getUserType());
        Assert.hasLength(req.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(req.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        //IOS 不当人总传奇奇怪怪的日期过来
        String endTime = DateTimeUtil.getCorrectTime(req.getEndTime());
        String startTime = DateTimeUtil.getCorrectTime(req.getStartTime());
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        req.setStartTime(startTime);
        req.setEndTime(endTime);
        CarDto car;
        String machineName = null;
        //单车用户
        if (userDto.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            machineName = userDto.getUserName();
            req.setCarId(userDto.getUserId());
            req.setImei(userDto.getUserName());
            car = carService.getByCarId(req.getCarId());
            if (car == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
        } else {
            ObjectDto objectDto = UserUtils.getObjectDto(userDto);
            if (req.getCarId() == null) {
                car = carService.getNewCarbyObjectId(objectDto.getObjectId(), objectDto.getObjectType());
                if (car == null) {
                    return JsonResponseUtil.succ();
                }
            } else {
                car = carService.getByCarId(req.getCarId());
                if (car == null) {
                    return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
                }
            }
            /*else {
                //todo 权限校验
                Boolean operaCar = authService.AuthUserOperaCar(userDto.getUserType(), userDto.getUserId(), UserConstant.ACCOUNT_CAR, req.getCarId());
                //车辆易主，重新获取默认车辆
                if (!operaCar) {
                    car = carService.getNewCarbyUser(userDto.getUserId());
                    if (car == null) {
                        return JsonResponseUtil.succ();
                    }
                } else {
                    car = carService.getByCarId(req.getCarId());
                    if (car == null) {
                        return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
                    }
                }
            }*/
            req.setCarId(car.getCarId());
            req.setImei(car.getImei());
            machineName = car.getMachineName();
        }
        SpeedingDetailsReqDto speedingDetailsReqDto = new SpeedingDetailsReqDto();
        speedingDetailsReqDto.setCarId(req.getCarId());
        speedingDetailsReqDto.setEntId(car.getEntId());
        speedingDetailsReqDto.setStartTime(startTime);
        speedingDetailsReqDto.setEndTime(endTime);
        Integer overSpeedCount = speedDetailsRecordService.getOverSpeedCount(speedingDetailsReqDto);
        SingleCarAlarmStaDto dto = positionService.getMileageOverViewByCarId(req);
        dto.setCarId(req.getCarId());
        dto.setImei(req.getImei());
        dto.setMachineName(machineName);
        dto.setOverSpeedCount(overSpeedCount);
        dto.setMachineTypeId(car.getMachineType());
        return JsonResponseUtil.succ(dto);
    }

    /**
     * 行程统计 + 驾驶行为 = 驾驶分析
     */
    @ApiOperation(value = "驾驶分析", notes = "驾驶分析")
    @ApiImplicitParam(name = "DrivingAnalysisDto", value = "DrivingAnalysisDto", required = true, dataTypeClass = DrivingAnalysisDto.class)
    @PostMapping(value = "/drivingAnalysis")
//    @FunctionVersionCheck(functionId = 1045, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<DistanceStaResDto>> drivingAnalysis(@RequestBody DrivingAnalysisDto reqDto) {
        TokenUser user = getTokenUser();
        if(reqDto.getEntId()==null || reqDto.getEntId()==0){
            reqDto.setEntId(user.getEntId());
        }
        PageVO<DistanceStaResDto> pageVO = positionService.drivingAnalysisSta(reqDto,user);
        if (pageVO == null) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0, reqDto.getPageIndex(), reqDto.getPageSize());
        }
        return JsonResponseUtil.succ(pageVO.getData(), (int) pageVO.getTotal(), reqDto.getPageIndex(), reqDto.getPageSize());
    }

    /* 驾驶分析报表导出 */
    @ApiOperation(value = "驾驶分析报表导出")
    @RequestMapping(value = "/drivingAnalysisExport", method = {RequestMethod.POST, RequestMethod.GET})
//    @FunctionVersionCheck(functionId = 1045, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @CommonRepeatRequestChecker
    public void getdrivingAnalysisExport(@RequestBody DrivingAnalysisDto drivingAnalysisDto, HttpServletResponse response) {
        //获取用户
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        PageVO<DistanceStaResDto> pageVO = positionService.drivingAnalysisSta(drivingAnalysisDto,user);
        String drivingAnalysisHeaders = excelHeaderBuilderService.getDrivingAnalysisHeaders(user);
        List<DistanceStaResDto> distanceStaResDtoList = pageVO.getData();
        /*导出标题,国际化*/
        int serialNum = 1;
        List<List<String>> result = new ArrayList<>();
        for (DistanceStaResDto d : distanceStaResDtoList) {
            List<String> items = new ArrayList<>();
            items.add(String.valueOf(serialNum++));
            items.add(d.getMachineName());
            items.add(d.getCustormName());
            items.add(d.getImei());
            double aDouble = d.getMileage().doubleValue();
            aDouble = aDouble / 1000;
            items.add(MileageUtil.getMileageByPerfence(Double.toString(aDouble), user.getMileageUnit()).getMileage2String());
            items.add(languageTransService.getDateTimeString(DateTimeUtil.getTime(d.getStartTime(), d.getEndTime()), user.getLang()));
            items.add(d.getSharpturnCount().toString());
            items.add(d.getAccelerationCount().toString());
            items.add(d.getSlowdownCount().toString());
            items.add(Objects.nonNull(d.getStartTime()) ? DateTimeUtil.convertUtc0ToLocalTime(d.getStartTime(), user.getTimeZone(), user.getTimeScale()) : null);
            if (user.getLang().contains("CN") || user.getLang().contains("cn")) {//国内
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + d.getStartLat() + "&" + PlatformConstant.lngStr + d.getStartLon());
            } else {
                items.add(PlatformConstant.foreignURL + d.getStartLat() + "," + d.getStartLon());
            }
            items.add(Objects.nonNull(d.getEndTime()) ? DateTimeUtil.convertUtc0ToLocalTime(d.getEndTime(), user.getTimeZone(), user.getTimeScale()) : null);
            if (user.getLang().contains("CN") || user.getLang().contains("cn")) {//国内
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + d.getEndLat() + "&" + PlatformConstant.lngStr + d.getEndLon());
            } else {
                items.add(PlatformConstant.foreignURL + d.getEndLat() + "," + d.getEndLon());
            }
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response, drivingAnalysisHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }


    @ApiOperation("查询今日里程")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "timeZoneSecond", value = "时区时间【i安逸", required = true, dataType = "Integer"),
    })
    @GetMapping("/getTodayMileage")
    public JsonResult<Integer> getTodayMileage(@RequestParam Long carId, @RequestParam Integer timeZoneSecond) {
        int todayMileages = mileageService.getTodayMileage(carId, timeZoneSecond);
        return JsonResponseUtil.succ(todayMileages);
    }

    @ApiOperation("根据imei删除位置信息")
    @PostMapping("/deleteByImei")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "imei", value = "imei", required = true, dataType = "String"),
    })
    public JsonResult<Integer> deleteByImei(@RequestParam String imei){
        positionService.deleteByImei(imei);
        log.info("删除设备定位数据成功:{}",imei);
        return JsonResponseUtil.succ(1);
    }

    @Override
    @GetMapping("/getByImeiAndTime")
    public JsonResult<List<PositionDto>> getByImeiAndTime(@RequestParam String imei, @RequestParam String startTime, @RequestParam String endTime, @RequestParam(required = false) Integer mapType) {
        List<Position> byImeiAndTime = positionService.getByImeiAndTime(imei, startTime, endTime, mapType);
        List<PositionDto> positionDtos = PositionConvertor.INSTANCE.toDtoList(byImeiAndTime);
        return JsonResponseUtil.succ(positionDtos);
    }

    @Override
    @ApiOperation("轨迹绘制获取线路")
    @PostMapping("/getTracePath")
    public JsonResult<List<PositionDto>> getTracePath(@RequestBody RemoteTrancePathDto remoteTrancePathDto) {
        TokenUser tokenUser = getTokenUser();
        String lang = getLang();
        String startTime = remoteTrancePathDto.getStartTime();
        String endTime = remoteTrancePathDto.getEndTime();
        Integer mapType = remoteTrancePathDto.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        Long carId = UserUtils.singleDevice(tokenUser)?tokenUser.getUserId(): remoteTrancePathDto.getCarId();
        //校验
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        endTime = DateTimeUtil.getCorrectTime(endTime);
        startTime = DateTimeUtil.getCorrectTime(startTime);
        ValidatorUtils.validTimeSpan(startTime, endTime, Boolean.TRUE, 31);
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        TrackParamDto dto = new TrackParamDto();
        CarDto car = carService.getByCarId(carId);
        if (car != null) {
            dto.setImei(car.getImei());
            dto.setMachineType(car.getMachineType());
        }
        dto.setEndTime(endTime);
        dto.setStartTime(startTime);
        dto.setMapType(mapType);
        List<Position> trackPositions = positionService.queryHistory(dto,car);
        if (trackPositions == null || trackPositions.isEmpty()) {
            return JsonResponseUtil.succ(new ArrayList<>(0));
        }
        double threshold = 50;
        List<Position> rarefyPosList = MapUtils.RarefyUseDouglasPeuker(trackPositions, threshold);
        List<PositionDto> positionDtos = PositionConvertor.INSTANCE.toDtoList(rarefyPosList);
        return JsonResponseUtil.succ(positionDtos);
    }


    @Override
    @ApiOperation("超速统计")
    @PostMapping("/overSpeedCountStaByDay")
    public List<MileageDaySta> overSpeedCountStaByDay(String imei, String startTime, String endTime, Integer timeZoneSecond){
        return positionService.overSpeedCountStaByDay(imei, startTime, endTime, timeZoneSecond);

    }

    @Override
    @PostMapping("/mileageStaByDayFeign")
    public JsonResult<List<MileageDaySta>> mileageStaByDayFeign(@RequestBody RemoteMileageStaByDayDto dto) {
        // 校验时间分页
        AtomicReference<String> startTimeObj = new AtomicReference<>(dto.getStartTime());
        AtomicReference<String> endTimeObj = new AtomicReference<>(dto.getEndTime());
        Integer total = this.decompositionTime(startTimeObj, endTimeObj, 1, 10000, dto.getTimeZoneSecond());
        List<MileageDaySta> mileageDayStaList = positionService.mileageStaByDay(dto.getCarId(), dto.getStartTime(), dto.getEndTime(), dto.getTimeZoneSecond());
        return JsonResponseUtil.succ(mileageDayStaList, CollectionUtils.isEmpty(mileageDayStaList) ? 0 : total);
    }
    
    

    @Override
    @PostMapping("/getStopDetailFeign")
    public JsonResult<List<RemoteStopDetailVo>> getStopDetailFeign(@RequestBody RemoteStopDetailDto dto) {
        PagableVO<StopDetail> page = positionService.getStopDetail(dto.getCarId(), dto.getStartTime(), dto.getEndTime(), dto.getAcc(), dto.getRowCount(), dto.getPageNO(), dto.getStopInterval(), dto.getMapType());
        return JsonResponseUtil.succ(BeanUtil.copyToList(page.getData(), RemoteStopDetailVo.class));
    }

    @Override
    @PostMapping("/getStaOverviewDataFeign")
    public JsonResult<List<StatusStaOverview>> getStaOverviewDataFeign(@RequestBody StatusStaOverviewReqDto dto) {
        List<StatusStaOverview> staOverviewData = positionService.getStaOverviewDataV2(dto.getUser(),dto.getCars(), dto.getStartTime(), dto.getEndTime(), dto.getDiffDays());
        return JsonResponseUtil.succ(staOverviewData);
    }

    @Override
    @PostMapping("/getCarPowerStatisticsByImei")
    public JsonResult<List<RemoteCarPowerStatisticsVo>> getCarPowerStatisticsByImei(@RequestBody RemoteCarPowerStatisticsDto dto) {
        List<CarPowerStatisticsVo> voList = positionService.getCarPowerStatisticsByImei(dto.getCarId(), dto.getStartTime(), dto.getEndTime(), dto.getMapType());
        return JsonResponseUtil.succ(BeanUtil.copyToList(voList, RemoteCarPowerStatisticsVo.class));
    }
    
    @Override
    @PostMapping("/queryTemperatureFeign")
    public JsonResult<List<PositionDto>> queryTemperature(@RequestBody RemotePositionHistoryVO positionHistoryVO) {
        PositionHistoryReqDto positionHistoryReqDto = PositionHistoryConvertor.INSTANCE.remote2Dto(positionHistoryVO);
        JsonResult<List<Position>> listJsonResult = this.queryTemperature(positionHistoryReqDto);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(listJsonResult.getData()));
    }

    @Override
    @PostMapping("/getMileageStaByZiSon")
    public List<RemoteZiSonCarVO> getMileageStaByZiSon(@RequestBody RemoteZiSonCarDTO remoteZiSonCarDTO) {
        List<RemoteZiSonCarVO> remoteZiSonCarVOS = positionService.getMileageStaByZiSon(remoteZiSonCarDTO);
        return remoteZiSonCarVOS;
    }
    
    @Override
    public JsonResult<List<MileageDaySta>> mileageDayStaFeign(String imei, String startTime, String endTime, int timeZoneSecond) {
        CarDto car = carService.getByImei(imei);
        MileageDto mileageDto = new MileageDto();
        mileageDto.setImei(imei);
        mileageDto.setStartTime(startTime);
        mileageDto.setEndTime(endTime);
        mileageDto.setTimeZoneSecond(timeZoneSecond);
//        List<MileageDayStaBaseInfoDto> mileageDayStaBaseInfos = mileageService.staMileageBaseInfoByDay(car.getCarId(), startTime, endTime, timeZoneSecond, false);
        List<MileageDayStaFullInfoDto> mileageDayStaBaseInfos = mileageService.getSingleCarDataOverviewByDay(car.getImei(), startTime,
                endTime, null, timeZoneSecond, false);
        return JsonResponseUtil.succ(BeanUtil.copyToList(mileageDayStaBaseInfos, MileageDaySta.class));
    }
    
    @Override
    public JsonResult<List<RemoteImeiTrail>> batchGetImeiTrailFeign(Set<String> imeiList, String startTime, String endTime, Integer mapType, Boolean filter) {
        return JsonResponseUtil.succ(positionService.batchGetImeiTrail(imeiList, startTime, endTime, mapType, filter));
    }
    
    @Override
    public JsonResult<List<PositionDto>> getTaoBaoPositionFegin(String imei, String startTime, String endTime) {
        return JsonResponseUtil.succ(positionService.getTaoBaoPosition(imei, startTime, endTime));
    }
    
    /**
     * 根据时间范围，计算出需要查询的日期
     * @param startTimeObj
     * @param endTimeObj
     * @param pageIndex
     * @param pageSize
     * @param timeZone
     * @return
     */
    private Integer decompositionTime(AtomicReference<String> startTimeObj, AtomicReference<String> endTimeObj, Integer pageIndex, Integer pageSize, Integer timeZone) {
        String startTime = startTimeObj.get();
        String endTime = endTimeObj.get();
        /**初始化数据*/
        /**时间转换为客户本地时间*/
        String startTimeLocal= DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZone);
        String endTimeLocal= DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZone);
        
        List<String> dates= DateTimeUtil.getBetweenDates(startTimeLocal,endTimeLocal);
        int total = dates.size();
        
        // 过滤不需要的时间
        dates = dates .subList(Math.min((pageIndex - 1) * pageSize, dates.size()), Math.min(pageIndex * pageSize, dates.size()));
        
        // 替换开始时间和结束时间
        startTime = dates.get(0) + startTimeLocal.substring(10, 19);
        endTime = dates.get(dates.size() - 1) + endTimeLocal.substring(10, 19);
        startTimeObj.set(DateTimeUtil.convertLocalTimeToUTC0(startTime, timeZone));
        endTimeObj.set(DateTimeUtil.convertLocalTimeToUTC0(endTime, timeZone));
        return total;
    }
    
    /**
     * 清洗设备副油箱开关状态
     */
    @RequestMapping("/updateAuxiliaryFuelTankStatus")
    public String updateAuxiliaryFuelTankStatus() {
        long start = System.currentTimeMillis();
        positionService.updateAuxiliaryFuelTankStatus();
        long end = System.currentTimeMillis();
        LogUtil.info(CharSequenceUtil.format("清洗副油箱开关任务！耗时：{}毫秒",(end-start)));
        return "success";
    }

    @Override
    @GetMapping("/getLoadLastPositionByImeiFeign")
    public JsonResult<PositionDto> getLoadLastPositionByImeiFeign(String imei) {
        Position position = positionService.getLoadLastPositionByImei(imei);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDto(position));
    }

    @Override
    @GetMapping("/getLoadListByImeiAndTimeFeign")
    public JsonResult<List<PositionDto>>  getLoadListByImeiAndTimeFeign(@RequestParam(value = "imei") String imei,
                                                                        @RequestParam(value = "startTime") String startTime,
                                                                        @RequestParam(value = "endTime") String endTime,
                                                                        @RequestParam(value = "mapType") Integer mapType,
                                                                        @RequestParam(value = "offset",required = false) Integer offset,
                                                                        @RequestParam(value = "pageSize",required = false) Integer pageSize) {
        List<Position> positions = positionService.getLoadListByImeiAndTime(imei,startTime,endTime,mapType,offset,pageSize);
        if (positions.size() > 0 && mapType != null) {
            //轨迹校准
            calibrateService.calPosition(positions, mapType);
        }
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(positions));
    }

    @Override
    @GetMapping("/getBluetoothLoadListFeign")
    public JsonResult<List<PositionDto>> getBluetoothLoadListFeign(@RequestParam(value = "imei") String imei,
                                                                   @RequestParam(value = "mac") String mac,
                                                                   @RequestParam(value = "startTime") String startTime,
                                                                   @RequestParam(value = "endTime") String endTime,
                                                                   @RequestParam(value = "mapType") Integer mapType,
                                                                   @RequestParam(value = "offset", required = false) Integer offset,
                                                                   @RequestParam(value = "pageSize", required = false) Integer pageSize) {
        List<Position> positions = positionService.getBluetoothLoadList(imei, mac, startTime, endTime, mapType, offset, pageSize);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDtoList(positions));
    }

    @Override
    @GetMapping("/getCountByImeiAndTimeFeign")
    public JsonResult<Integer> getCountByImeiAndTimeFeign(@RequestParam(value = "imei") String imei,
                                                          @RequestParam(value = "startTime") String startTime,
                                                          @RequestParam(value = "endTime") String endTime,
                                                          @RequestParam(value = "mapType") Integer mapType) {
        Integer count = positionService.getCountByImeiAndTime(imei, startTime, endTime, mapType);
        return JsonResponseUtil.succ(count);
    }

    @Override
    @PostMapping("/getRemoteOilOverView")
    public JsonResult<RemoteOilOverViewVo> getRemoteOilOverView(RemoteOilOverViewDto reqDto) {
        OilOverViewDto oilOverViewDto = new OilOverViewDto();
        BeanUtils.copyProperties(reqDto, oilOverViewDto);
        OilOverViewVo oilOverView = positionService.getOilOverViewVo(oilOverViewDto, reqDto.getUser(), reqDto.getTreeCars());
        return JsonResponseUtil.succ(com.swd.ljdw.location.util.BeanUtil.copyToEntity(oilOverView, RemoteOilOverViewVo.class));
    }

    @Override
    @GetMapping("/getByImeiAndTimeForDistanceSta")
    public JsonResult<List<PositionDistance>> getByImeiAndTimeForDistanceSta(String imei, String startTime, String endTime, Integer mapType, Integer columnType) {
        List<PositionDistance> positionDistances = positionService.getByImeiAndTimeForDistanceSta(imei, startTime, endTime, mapType,columnType);
        return JsonResponseUtil.succ(positionDistances);
    }

    @Override
    @GetMapping("/getOldTimePosition")
    public JsonResult<PositionDto> getOldTimePosition(@RequestParam(value = "imei") String imei){
        Position pos = positionService.getOldTimePosition(imei);
        return JsonResponseUtil.succ(PositionConvertor.INSTANCE.toDto(pos));
    }
}
