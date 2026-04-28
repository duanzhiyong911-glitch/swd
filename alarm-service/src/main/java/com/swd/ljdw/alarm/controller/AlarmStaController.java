package com.swd.ljdw.alarm.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.constant.CarAlarmMessageConstant;
import com.swd.ljdw.alarm.constant.traslate.AlarmStaDayTableHeaders;
import com.swd.ljdw.alarm.convertor.AlarmGroupConvertor;
import com.swd.ljdw.alarm.convertor.AlarmStaConvertor;
import com.swd.ljdw.alarm.convertor.CarConvertor;
import com.swd.ljdw.api.feign.alarm.RemoteAlarmStaService;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.translate.AlarmStaTableHeaders;
import com.swd.ljdw.alarm.constant.CarAlarmMessageConstant;
import com.swd.ljdw.alarm.convertor.MachineAlarmConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.ExportPDFUtils;
import com.swd.ljdw.alarm.util.MapUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemoteAlarmStaService;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.IdlingDetailTableHeaders;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 告警统计
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Api(tags = "告警统计")
@RestController
@Slf4j
@RequestMapping(RemoteAlarmStaService.PATH)
public class AlarmStaController extends AbstractController implements RemoteAlarmStaService {
    @Autowired
    private AlarmStaService alarmStaService;
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private AuthService authService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private UserService userService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CarAlarmTypeService carAlarmTypeService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Resource
    private MileageConvertService mileageConvertService;

    /* 查询详细 */
    @ApiOperation("报警详单")
    @ApiImplicitParam(name = "carAlarmDTO", value = "车辆警告DTO")
    @RequestMapping(value = "/queryDetail", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1037, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<MachineAlarmVo>> queryDetail(CarAlarmDTO carAlarmDTO) {
        IPage<MachineAlarmVo> pageVO = alarmStaService.queryDetail(carAlarmDTO, getTokenUser());
        return JsonResponseUtil.succ(pageVO.getRecords(), Math.toIntExact(pageVO.getTotal()));
    }
    
    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.MachineAlarmVo>> queryDetailFeign(com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO carAlarmDTO) {
        return this.queryDetail(AlarmStaConvertor.INSTANCE.remoteCarAlarmDTOToLocal(carAlarmDTO));
    }

    @Override
    public JsonResult<List<RemoteCarRouteAlarmVo>> routeDetailApi(@RequestBody RemoteCarPathPlanAlarmDTO carPathPlanAlarmDTO) {
        try {
            JsonResult<List<CarRouteAlarmVo>> result = this.routeDetail(BeanUtil.copyProperties(carPathPlanAlarmDTO, CarPathPlanAlarmDTO.class));
            return JsonResponseUtil.succ(BeanUtil.copyToList(result.getData(), RemoteCarRouteAlarmVo.class), result.getTotal(), result.getPageIndex(), result.getPageSize());
        } catch (BaseException e){
            log.error("routeDetailApi error, carPathPlanAlarmDTO:{}", JSON.toJSONString(carPathPlanAlarmDTO), e);
            return JsonResponseUtil.fail(e.getErrorCode(), e.getTransCode(), e.getMessage(), null, null);
        } catch (Exception e){
            log.error("routeDetailApi error, carPathPlanAlarmDTO:{}", JSON.toJSONString(carPathPlanAlarmDTO), e);
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }

    }


    @PostMapping("/routeDetail")
    @ApiOperation(value = "路线详情")
    @ApiImplicitParam(name = "carPathPlanAlarmDTO", value = "车辆路径规划告警DTO", required = true, dataTypeClass = CarPathPlanAlarmDTO.class)
    @FunctionVersionCheck(functionId = 1050, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<CarRouteAlarmVo>> routeDetail(@RequestBody CarPathPlanAlarmDTO carPathPlanAlarmDTO){
        IPage<CarRouteAlarmVo> pageVO = alarmStaService.routeDetail(carPathPlanAlarmDTO, getTokenUser());
        return JsonResponseUtil.succ(pageVO.getRecords(), Math.toIntExact(pageVO.getTotal()));
    }

    @PostMapping("/routeDetailExport")
    @ApiOperation(value = "路径详情导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carPathPlanAlarmDTO", value = "车辆路径信息DTO")
    })
    @CommonRepeatRequestChecker
    public void routeDetailExport(@RequestBody CarPathPlanAlarmDTO carPathPlanAlarmDTO, HttpServletResponse response){
        alarmStaService.routeDetailExport(carPathPlanAlarmDTO, getTokenUser(), response);
    }


    @RequestMapping(value = "/queryDetailExportFeign", method = {RequestMethod.GET})
    public JsonResult<RemoteExportResListDto> queryDetailExportFeign(@RequestParam(value = "carId") Long carId,
                                                                     @RequestParam(value = "startTime") String startTime,
                                                                     @RequestParam(value = "endTime") String endTime,
                                                                     @RequestParam(value = "alarmTypes") String alarmTypes){
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        List<Integer> alarmTypesArray = alarmTypes!=null?StringUtil.getIntegerList(alarmTypes):null;
        /**权限判断*/
        authService.checkDeviceAuth(user, carId);
        List<MachineAlarm> machineAlarms = machineAlarmService.queryDetail(carId, alarmTypesArray, startTime, endTime);
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getAlarmStaTableHeaders(user, deviceService.getByCarId(carId), startTime, endTime, machineAlarms);
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items;
        int xh = 1;
        for (MachineAlarm machineAlarm : machineAlarms) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(machineAlarm.getAlarmTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(carAlarmTypeService.transAlarmType(machineAlarm.getAlarmType(), lang));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(machineAlarm.getPointTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(MileageUtil.getSpeedByPerfence(machineAlarm.getSpeed().toString(), user.getMileageUnit()).getSpeed2String());
            String location = PlatformConstant.foreignURL + machineAlarm.getLat() + "," + machineAlarm.getLon();
            if (lang.contains("CN")) {//国内
                location = PlatformConstant.interiorURL + PlatformConstant.latStr + machineAlarm.getLat() + "&" + PlatformConstant.lngStr + machineAlarm.getLon();
            }
            items.add(location);
            result.add(items);
        }
        RemoteExportResListDto res = RemoteExportResListDto
                .builder()
                .tableHeads(tableHeaders)
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }

    /* 查询详细导出 */
    @ApiOperation(value = "查询详细导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型")
    })
    @RequestMapping(value = "/queryDetailExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void queryDetailExport(Long carId, String startTime, String endTime, String alarmTypes, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        List<Integer> alarmTypesArray = alarmTypes!=null?StringUtil.getIntegerList(alarmTypes):null;
        /**权限判断*/
        authService.checkDeviceAuth(user, carId);
        List<MachineAlarm> machineAlarms = machineAlarmService.queryDetail(carId, alarmTypesArray, startTime, endTime);
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getAlarmStaTableHeaders(user, deviceService.getByCarId(carId), startTime, endTime, machineAlarms);
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items;
        int xh = 1;
        for (MachineAlarm machineAlarm : machineAlarms) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(machineAlarm.getAlarmTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(carAlarmTypeService.transAlarmType(machineAlarm.getAlarmType(), lang));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(machineAlarm.getPointTime(), user.getTimeZone(), user.getTimeScale()));
            items.add(MileageUtil.getSpeedByPerfence(machineAlarm.getSpeed().toString(), user.getMileageUnit()).getSpeed2String());
            String location = PlatformConstant.foreignURL + machineAlarm.getLat() + "," + machineAlarm.getLon();
            if (lang.contains("CN")) {//国内
                location = PlatformConstant.interiorURL + PlatformConstant.latStr + machineAlarm.getLat() + "&" + PlatformConstant.lngStr + machineAlarm.getLon();
            }
            items.add(location);
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }


    @GetMapping(value = "/queryGroupByDayFeign")
    public JsonResult<List<AlarmGroupByDayVo>> queryGroupByDayFeign(@RequestParam(value = "carId") Long carId,
                                                        @RequestParam(value = "startTime") String startTime,
                                                        @RequestParam(value = "endTime") String endTime,
                                                        @RequestParam(value = "pageIndex", required = false, defaultValue = "1") Integer pageIndex,
                                                        @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize){
        return this.queryGroupByDay(carId, startTime, endTime, pageIndex, pageSize);
    }

    /* 按天统计 */
    @ApiOperation("按天统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "pageIndex", value = "页码", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/queryGroupByDay", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1036, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<AlarmGroupByDayVo>> queryGroupByDay(Long carId, String startTime, String endTime,
                                                               @RequestParam(required = false, defaultValue = "1") Integer pageIndex,
                                                               @RequestParam(required = false, defaultValue = "10000") Integer pageSize) {
        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
            CarVo carDB = deviceService.getByCarId(carId);
            Optional.ofNullable(carDB).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        }
        AtomicReference<String> startTimeObj = new AtomicReference<>(startTime);
        AtomicReference<String> endTimeObj = new AtomicReference<>(endTime);
        
        Integer total = this.decompositionTime(startTimeObj, endTimeObj, pageIndex, pageSize, user.getTimeZone());
        List<AlarmGroupByDayVo> alarmGroupByDayVos = machineAlarmService.queryGroupByDay(carId, startTimeObj.get(), endTimeObj.get(), user.getTimeZone());
        return JsonResponseUtil.succ(alarmGroupByDayVos, alarmGroupByDayVos.isEmpty() ? 0 : total);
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
        dates = dates.subList((pageIndex - 1) * pageSize, Math.min(pageIndex * pageSize, dates.size()));
        
        // 替换开始时间和结束时间
        startTime = dates.get(0) + startTimeLocal.substring(10, 19);
        endTime = dates.get(dates.size() - 1) + endTimeLocal.substring(10, 19);
        startTimeObj.set(DateTimeUtil.convertLocalTimeToUTC0(startTime, timeZone));
        endTimeObj.set(DateTimeUtil.convertLocalTimeToUTC0(endTime, timeZone));
        return total;
    }
    
    /* 按用户设备统计每个时间段告警汇总 */
    @ApiOperation(value = "按用户设备统计每个时间段告警汇总")
    @ApiImplicitParam(name = "machineAlarmDto", value = "用户设备告警对象", dataTypeClass = MachineAlarmDto.class)
    @PostMapping("/findMachineAlarmByUserView")
    public JsonResult<List<AlarmCountVo>> findMachineAlarmByUserView(@RequestBody MachineAlarmDto machineAlarmDto) {
//        User user = getUser();
        TokenUser user = getTokenUser();
        Assert.hasLength(machineAlarmDto.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(machineAlarmDto.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        Optional.ofNullable(machineAlarmDto.getAlarmType()).filter(CollectionUtils::isNotEmpty)
                .orElseThrow(() -> new BaseException(DetailedErrorType.PARAM_IS_NULL));
        machineAlarmDto.setEntId(user.getEntId());
        List<AlarmCountVo> alarmCounts = machineAlarmService.findMachineAlarmByUserView(machineAlarmDto);
        return JsonResponseUtil.succ(alarmCounts);
    }

    @RequestMapping(value = "/queryGroupByDayExportFeign", method = {RequestMethod.GET})
    public JsonResult<RemoteExportResDto> queryGroupByDayExportFeign(@RequestParam(value = "carId") Long carId,
                                                                     @RequestParam(value = "startTime") String startTime,
                                                                     @RequestParam(value = "endTime") String endTime,
                                                                     @RequestParam(value = "alarmTypes") String alarmTypes){
        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
            CarVo carDB = deviceService.getByCarId(carId);
            Optional.ofNullable(carDB).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        }

        List<Integer> alarmTypesArray;
        if (alarmTypes != null) {
            alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        } else {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<AlarmGroupByDayVo> alarmGroupByDayVos = machineAlarmService.queryGroupByDay(carId, startTime, endTime, user.getTimeZone());

        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<>();
        translateAlarmType(alarmTypesArray, user, result, AlarmStaTableHeaders.DATE.getTransCode());
        for (AlarmGroupByDayVo alarmGroupByDay : alarmGroupByDayVos) {
            Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByDay);
            ArrayList<String> list = new ArrayList<>();
            list.add(alarmGroupByDay.getDay());
            alarmTypesArray.forEach(alarmType->{
                list.add(alarmMap.get(alarmType) == null ? "0" : alarmMap.get(alarmType));
            });
            //String[] paramArray = {alarmGroupByDay.getDay(), alarmMap.get(1) == null ? "0" : alarmMap.get(1), alarmMap.get(2) == null ? "0" : alarmMap.get(2), alarmMap.get(3) == null ? "0" : alarmMap.get(3), alarmMap.get(4) == null ? "0" : alarmMap.get(4), alarmMap.get(5) == null ? "0" : alarmMap.get(5), alarmMap.get(27) == null ? "0" : alarmMap.get(27), alarmMap.get(7) == null ? "0" : alarmMap.get(7)};
            result.add(list.toArray(new String[list.size()]));
        }
        RemoteExportResDto res = RemoteExportResDto
                .builder()
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }
    /**
     * 按天统计 导出
     */
    @ApiOperation(value = "按天统计 导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型")
    })
    @RequestMapping(value = "/queryGroupByDayExport", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1036, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @CommonRepeatRequestChecker
    public void queryGroupByDayExport(Long carId, String startTime, String endTime, String alarmTypes, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
            CarVo carDB = deviceService.getByCarId(carId);
            Optional.ofNullable(carDB).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        }
        
        List<Integer> alarmTypesArray;
        if (alarmTypes != null) {
            alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        } else {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<AlarmGroupByDayVo> alarmGroupByDayVos = machineAlarmService.queryGroupByDay(carId, startTime, endTime, user.getTimeZone());
        
        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<>();
        translateAlarmType(alarmTypesArray, user, result, AlarmStaTableHeaders.DATE.getTransCode());
        for (AlarmGroupByDayVo alarmGroupByDay : alarmGroupByDayVos) {
            Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByDay);
            ArrayList<String> list = new ArrayList<>();
            list.add(alarmGroupByDay.getDay());
            alarmTypesArray.forEach(alarmType->{
                list.add(alarmMap.get(alarmType) == null ? "0" : alarmMap.get(alarmType));
            });
            //String[] paramArray = {alarmGroupByDay.getDay(), alarmMap.get(1) == null ? "0" : alarmMap.get(1), alarmMap.get(2) == null ? "0" : alarmMap.get(2), alarmMap.get(3) == null ? "0" : alarmMap.get(3), alarmMap.get(4) == null ? "0" : alarmMap.get(4), alarmMap.get(5) == null ? "0" : alarmMap.get(5), alarmMap.get(27) == null ? "0" : alarmMap.get(27), alarmMap.get(7) == null ? "0" : alarmMap.get(7)};
            result.add(list.toArray(new String[list.size()]));
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /* 按车辆统计 */
    @ApiOperation("报警总览(按设备分组统计)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "deptId", value = "部门id", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "pageSize", value = "请求页数（默认第一页）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageIndex", value = "每页显示数量（默认20）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "groupId", value = "组id 默认是 0", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/queryGroupByCar", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<AlarmGroupByCarVo>> queryGroupByCar(Long entId, String startTime, String endTime,
                                      @RequestParam(defaultValue = "20", required = false) Integer pageSize,
                                      @RequestParam(defaultValue = "1", required = false) Integer pageIndex,
                                      @RequestParam(defaultValue = "0", required = false) Long groupId) {
        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
//        List<CarVo> cars = new ArrayList<>();
//        Integer count = getGroupCarCount(entId, pageSize, pageIndex, groupId, user, cars);
        List<CarVo> cars = null;
        Integer count = 0;
        if (user.getUserType() != UserConstant.USER_TYPE_CAR) {
            if (entId == null || entId==0) {
                entId = user.getEntId();
            }
            JsonResult<List<CarVo>> jsonResult = deviceService.queryByEntIdAndGroupIdPage(entId, groupId, pageSize, pageIndex);
            count = jsonResult.getTotal();
            if (count > 0) {
                cars = jsonResult.getData();
            }
        } else {
            CarVo car = deviceService.getByCarId(user.getUserId());
            if (Objects.nonNull(car)) {
                count = 1;
                cars = Collections.singletonList(car);
            }
        }
        Long carId = UserUtils.singleDevice(user) ? user.getUserId() : null;
        return JsonResponseUtil.succ(machineAlarmService.queryGroupByCar(entId, cars, carId, startTime, endTime), count);
    }
    
    @Override
    public JsonResult<List<RemoteAlarmGroupByCarVo>> queryGroupByCarFeign(Long entId, String startTime, String endTime,
                                                                     @RequestParam(defaultValue = "20", required = false) Integer pageSize,
                                                                     @RequestParam(defaultValue = "1", required = false) Integer pageIndex,
                                                                     @RequestParam(defaultValue = "0", required = false) Long groupId) {
        JsonResult<List<AlarmGroupByCarVo>> result = this.queryGroupByCar(entId, startTime, endTime, pageSize, pageIndex, groupId);
        return JsonResponseUtil.succ(AlarmGroupConvertor.INSTANCE.alarmGroupToRemote(result.getData()), result.getTotal());
    }


    @RequestMapping(value = "/queryGroupByCarExportFeign", method = {RequestMethod.GET})
    public JsonResult<RemoteExportResDto> queryGroupByCarExportFeign(@RequestParam(value = "entId") Long entId,
                                                                     @RequestParam(value = "groupId", defaultValue = "0", required = false) Long groupId,
                                                                     @RequestParam(value = "startTime") String startTime,
                                                                     @RequestParam(value = "endTime") String endTime,
                                                                     @RequestParam(value = "alarmTypes") String alarmTypes){
        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        if (entId == null) {
            entId = user.getEntId();
        }
        List<CarVo> cars = new ArrayList<>();
        // 版本校验
//        getGroupCarCount(entId, null, null, groupId, user, cars);
        Long carId = UserUtils.singleDevice(user) ? user.getUserId() : null;
        List<AlarmGroupByCarVo> alarmGroupByCars = machineAlarmService.queryGroupByCar(entId, cars, carId, startTime, endTime);
        List<String[]> result = new ArrayList<>();//导出标题
        Assert.hasLength(alarmTypes, DetailedErrorType.PARAM_IS_NULL);
        String[] types = alarmTypes.split(",");
        // 报警类型国际化
        translateAlarmType(Arrays.stream(types).map(Integer::valueOf).collect(Collectors.toList()), user, result, IdlingDetailTableHeaders.DEVICE_NAME.getTransCode());

        for (AlarmGroupByCarVo alarmGroupByCar : alarmGroupByCars) {
            Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByCar);
            List<String> contentList = new ArrayList<>(types.length + 1);
            contentList.add(alarmGroupByCar.getMachineName());
            for (String type : types) {
                if (StrUtil.isBlank(type)) continue;
                String count = alarmMap.get(Integer.parseInt(type));
                contentList.add(count == null ? "0" : count);
            }
            String[] paramArray = new String[contentList.size()];
            contentList.toArray(paramArray);
            result.add(paramArray);
        }
        RemoteExportResDto res = RemoteExportResDto
                .builder()
                .result(result)
                .build();
        return JsonResponseUtil.succ(res);
    }

    /* 按车辆统计导出 */
    @ApiOperation(value = "按车辆统计导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "用户ID"),
            @ApiImplicitParam(name = "groupId", value = "分组ID"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间")
    })
    @RequestMapping(value = "/queryGroupByCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    @CommonRepeatRequestChecker
    public void queryGroupByCarExport(Long entId,
                                      @RequestParam(defaultValue = "0", required = false) Long groupId,
                                      String startTime, String endTime, HttpServletResponse response,
                                      String alarmTypes) {

        TokenUser user = getTokenUser();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        if (entId == null) {
            entId = user.getEntId();
        }
        List<CarVo> cars = new ArrayList<>();
        getGroupCarCount(entId, groupId, user, cars);
        Long carId = UserUtils.singleDevice(user) ? user.getUserId() : null;
        List<AlarmGroupByCarVo> alarmGroupByCars = machineAlarmService.queryGroupByCar(entId, cars, carId, startTime, endTime);
        //导出标题
        List<String[]> result = new ArrayList<>();
        Assert.hasLength(alarmTypes, DetailedErrorType.PARAM_IS_NULL);
        String[] types = alarmTypes.split(",");
        // 报警类型国际化
        translateAlarmType(Arrays.stream(types).map(Integer::valueOf).collect(Collectors.toList()), user, result, IdlingDetailTableHeaders.DEVICE_NAME.getTransCode());
        for (AlarmGroupByCarVo alarmGroupByCar : alarmGroupByCars) {
            Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByCar);
            List<String> contentList = new ArrayList<>(types.length + 1);
            contentList.add(alarmGroupByCar.getMachineName());
            for (String type : types) {
                if (StrUtil.isBlank(type)) {
                    continue;
                }
                String count;
                int alarmType = Integer.parseInt(type);
                if (AlarmTypeConstant.fatigueDrivingAlarmSet.contains(alarmType)) {
                    int countInt = 0;
                    for (Integer i : AlarmTypeConstant.fatigueDrivingAlarmSet) {
                        String s = alarmMap.get(i);
                        countInt += s == null ? 0 : Integer.parseInt(s);
                    }
                    count = Integer.toString(countInt);
                } else {
                    count = alarmMap.get(alarmType);
                }
                contentList.add(count == null ? "0" : count);
            }
            String[] paramArray = new String[contentList.size()];
            contentList.toArray(paramArray);
            result.add(paramArray);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
    
    /**
     * 获取报警类型翻译
     * @param alarmTypes
     * @param user
     */
    private void translateAlarmType(List<Integer> alarmTypes, TokenUser user, List<String[]> result, Integer firstTransCode) {
        List<Integer> transCodeList = new ArrayList<>();
        List<String> headerList = new ArrayList<>();
        transCodeList.add(firstTransCode);
        alarmTypes.forEach(alarmType -> transCodeList.add(AlarmTypeEnum.convert(alarmType).getTranCode()));
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.ALARM, transCodeList, user.getLang());
        transCodeList.forEach(alarmTypeCode->{
            String transValue = translate.get(alarmTypeCode);
            String valueByCode = StringUtil.isBlank(transValue) ? "Unknown Alarm" : transValue;
            headerList.add(valueByCode);
        });
        result.add(headerList.toArray(new String[headerList.size()]));
    }
    
    /**
     * 根据参数获取版本校验后的车辆总数和车辆列表
     * @param entId
     * @param pageSize
     * @param pageIndex
     * @param groupId
     * @param user
     * @param cars
     * @return
     */
    private void getGroupCarCount(Long entId, Integer pageSize, Integer pageIndex, Long groupId, TokenUser user, List<CarVo> cars) {
        if (user.getUserType() != UserConstant.USER_TYPE_CAR) {
            if (entId == null || entId ==0) {
                entId = user.getEntId();
            }
            // 版本校验
            List<CarDto> carDtos = carFunctionService.listCarByVersion(SaasFunctionIdConstant.SAAS_FUNCTION_ALARM_OVERVIEW, entId, 0, groupId == null ? -1L : groupId).getData();
            if (carDtos.isEmpty()) {
                throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
            }
            // 分页
            if (pageSize != null && pageSize > 0) {
                carDtos = carDtos.subList((pageIndex - 1) * pageSize, Math.min(pageIndex * pageSize, carDtos.size()));
            }
            cars.addAll(CarConvertor.INSTANCE.remoteDtoToVoList(carDtos));
        } else {
            // 版本校验
            List<RemoteValidCarVersionRespDto> invalidCars = carFunctionService.validCarVersion(
                    new RemoteValidCarVersionReqDto(Collections.singletonList(user.getUserId()),
                            SaasFunctionIdConstant.SAAS_FUNCTION_ALARM_OVERVIEW)).getData();
            if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(user.getUserId())) {
                InformationCard informationCard = enterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            CarVo car = deviceService.getByCarId(user.getUserId());
            if (Objects.nonNull(car)) {
                cars.add(car);
            }
        }
    }

    /**
     * 不带版本校验
     * @param entId
     * @param groupId
     * @param user
     * @param cars
     */
    private void getGroupCarCount(Long entId, Long groupId, TokenUser user, List<CarVo> cars) {
        if (user.getUserType() != UserConstant.USER_TYPE_CAR) {
            if (entId == null || entId ==0) {
                entId = user.getEntId();
            }
            cars.addAll(deviceService.queryOnlyMachineNameByUserIdAndGroupIdPage(entId, groupId, null, null, true));
        } else {
            CarVo car = deviceService.getByCarId(user.getUserId());
            if (Objects.nonNull(car)) {
                cars.add(car);
            }
        }
    }

    /* 按天统计 */
    @ApiOperation("报警类型统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "string"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "string"),
            @ApiImplicitParam(name = "entId", value = "组织id", required = false, dataType = "long"),
            @ApiImplicitParam(name = "includeFlag", value = "是否包含下级用户", required = false, dataType = "Boolean")
    })
    @GetMapping("/overview/alarmType")
    public JsonResult<List<AlarmCountVo> > staAlarmType(Long entId, String startTime, String endTime, Boolean includeFlag) {
        TokenUser user = getTokenUser();
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        Long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        entId = Objects.isNull(entId)?user.getEntId():entId;
//        List<Long> carIds = new ArrayList<>();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        /** 判断是否单车用户 */
//        if (Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
//            carIds.add(user.getUserId());
//        } else {
//            // 默认不包含下级用户
//            includeFlag = Objects.isNull(includeFlag)?Boolean.FALSE:includeFlag;
//            if(includeFlag){
//                List<CarVo> carVos = deviceService.getAllDeviceByEntId(entId, 1,1000);
//                if (CollectionUtils.isNotEmpty(carVos)){
//                    carVos.stream().map(CarVo::getCarId).collect(Collectors.toList());
//                }
//            }else{
//                carIds = deviceService.queryAllCarIdsByEntIdAndGroupId(entId,0L);
//            }
//        }
//        if (carIds.size() == 0) {
//            return JsonResponseUtil.succ(Collections.emptyList());
//        }
//        if (carIds.size() > 1000) {
            List<AlarmCountVo> alarmGroupByDay = new ArrayList<>();
//            List<List<Long>> subList = ListUtil.partition(carIds, 1000);
//        List<AlarmCountVo> segmented = machineAlarmService.staByAlaramType(sub, startTime, endTime);
        String parentLink = null;
        if (!UserUtils.singleDevice(user)){
            RemoteEnterpriseBriefInfoDto baseEnt = enterpriseService.getBaseEntById(entId).getData();
            parentLink = baseEnt.getParentLink();
        }
        // 默认不包含下级用户
        includeFlag = Objects.isNull(includeFlag)?Boolean.FALSE:includeFlag;
        List<AlarmCountVo> segmented = machineAlarmService.staBySubFlagAndAlaramType(includeFlag?1:0, UserUtils.singleDevice(user)?user.getUserId():entId, objectDto.getObjectType(), parentLink, startTime, endTime);
//            int threshold = 0;
//            for (List<Long> sub : subList) {
//                List<AlarmCountVo> segmented = machineAlarmService.staByAlaramType(sub, startTime, endTime);
//                if (segmented.size() == 0) {
//                    continue;
//                }
                alarmGroupByDay.addAll(segmented);
//                threshold++;
//            }
//            if (alarmGroupByDay.size() == 0 || threshold == 1) {
//                return JsonResponseUtil.succ(alarmGroupByDay);
//            }
            Map<Integer, Integer> mapType = new HashMap<>();
            alarmGroupByDay.forEach(item -> {
                Integer key = item.getAlarmType();
                if (mapType.containsKey(key)) {
                    mapType.put(key, mapType.get(key) + item.getAlarmCount());
                } else {
                    mapType.put(key, item.getAlarmCount());
                }
            });
            List<AlarmCountVo> finalAlarmGroupByDay = new ArrayList<>();
            mapType.forEach((k, v) -> finalAlarmGroupByDay.add(new AlarmCountVo(k, v)));
            return JsonResponseUtil.succ(finalAlarmGroupByDay);
//        }
//        return JsonResponseUtil.succ(machineAlarmService.staByAlaramType(carIds, startTime, endTime));
    }

    /* 告警排行 */
    @ApiOperation("报警数据排行")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "string"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "string"),
            @ApiImplicitParam(name = "entId", value = "组织id", required = false, dataType = "long"),
            @ApiImplicitParam(name = "rank", value = "top值， 默认100 （min: 1, max:100）", required = false, dataType = "int")
    })

    @GetMapping("/alarmCount/rank")
    public JsonResult alarmCountRank(Long entId, String startTime, String endTime, @RequestParam(defaultValue = "100") Integer rank) {
        TokenUser user = getTokenUser();
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        Long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (entId == null) {
            entId = user.getEntId();
        }

        // 版本校验
        List<CarVo> carVos = new ArrayList<>();
        getGroupCarCount(entId, null, null, 0L, user, carVos);
        if (carVos.isEmpty()) {
            return JsonResponseUtil.succ(Collections.emptyList());
        }
        List<Long> carIds = carVos.stream().map(CarVo::getCarId).collect(Collectors.toList());

        //限制在1~100内
        rank = rank > 100 ? 100 : (rank <= 0 ? 1 : rank);
        List<AlarmCarCountVo> alarmCountRank = new ArrayList<>();
        if (carIds.size() > 1000) {
            List<List<Long>> subList = ListUtil.partition(carIds, 1000);
            int threshold = 0;
            for (List<Long> sub : subList) {
                List<AlarmCarCountVo> segmented = machineAlarmService.getAlarmCountRank(sub, startTime, endTime, rank);
                if (segmented.size() == 0) {
                    continue;
                }
                alarmCountRank.addAll(segmented);
                threshold++;
            }
            if (alarmCountRank.size() == 0) {
                return JsonResponseUtil.succ(alarmCountRank);
            }
            if (threshold > 1) {
                Collections.sort(alarmCountRank, (o1, o2) -> o1.getAlarmCount() - o2.getAlarmCount() > 0 ? 1 : -1);
            }
            if (alarmCountRank.size() > rank) {
                alarmCountRank = alarmCountRank.subList(0, rank);
            }
        } else {
            alarmCountRank = machineAlarmService.getAlarmCountRank(carIds, startTime, endTime, rank);
        }

        if (alarmCountRank.size() == 0) {
            return JsonResponseUtil.succ(alarmCountRank);
        }

        List<Long> alarmCarIds = new ArrayList<>(alarmCountRank.size());
        alarmCountRank.forEach(item -> alarmCarIds.add(item.getCarId()));
        //补充车辆名称
        List<CarVo> byCarIds = deviceService.getByCarIds(alarmCarIds);
        Map<Long, String> carMap = new HashMap<>((int) (alarmCountRank.size() / 0.75) + 1);
        byCarIds.forEach(car -> carMap.put(car.getCarId(), car.getMachineName()));
        alarmCountRank.forEach(alarm -> alarm.setMachineName(carMap.get(alarm.getCarId())));
        return JsonResponseUtil.succ(alarmCountRank);
    }


    /**
     * 获取 按天统计 批量设备的报警数量
     *
     * @author saiuna
     * @Date: 2021/3/5  9:36
     */
    @ApiOperation("日统计-报警数量")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "参数名", value = "说明", required = false, dataType = "类型"),
            @ApiImplicitParam(name = "startTime", value = "开始时间 （utc0时间）", required = true, dataType = "string"),
            @ApiImplicitParam(name = "endTime", value = "结束时间 （utc0时间）", required = true, dataType = "string"),
            @ApiImplicitParam(name = "entId", value = "组织id", required = false, dataType = "long")
    })
    @GetMapping("/getStaCountByDay")
    public JsonResult<Collection<AlarmDayStaVo>> getStaCountByDay(Long entId, String startTime, String endTime) {
        TokenUser user = getTokenUser();
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        Long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (entId == null) {
            entId = user.getEntId();
        }
        // 版本校验
        List<CarVo> carVos = new ArrayList<>();
        getGroupCarCount(entId, null, null, 0L, user, carVos);
        if (carVos.isEmpty()) {
            return JsonResponseUtil.succ(Collections.emptyList());
        }
        List<Long> carIds = carVos.stream().map(CarVo::getCarId).collect(Collectors.toList());
        
        //构建日期范围
        Integer timeZoneSecond = user.getTimeZone();
        String localStart = DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond);
        String localEnd = DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond);
        List<String> betweenDays = DateTimeUtil.getBetweenDates(localStart, localEnd);
        Map<String, AlarmDayStaVo> dayMap = new TreeMap<>();
        betweenDays.forEach(day -> dayMap.put(day, new AlarmDayStaVo(day, 0)));
        List<AlarmDayStaVo> alarmDayStas = new ArrayList<>();
//        if (carIds.size() > 1000) {
        List<List<Long>> subList = ListUtil.partition(carIds, 1000);
        for (List<Long> sub : subList) {
            List<AlarmDayStaVo> segmented = machineAlarmService.staAlarmCountByDay(sub, startTime, endTime, timeZoneSecond);
            if (segmented.size() == 0) {
                continue;
            }
            alarmDayStas.addAll(segmented);
        }
//        } else {
//            alarmDayStas = machineAlarmService.staAlarmCountByDay(carIds, startTime, endTime, timeZoneSecond);
//        }
        if (CollectionUtils.isEmpty(alarmDayStas)) {
            return JsonResponseUtil.succ(dayMap.values());
        }
        alarmDayStas.forEach(alarmDaySta -> {
            if (alarmDaySta.getDay() != null) {
                AlarmDayStaVo sta = dayMap.get(alarmDaySta.getDay());
                if (sta != null) {
                    sta.setAlarmCount(sta.getAlarmCount() + alarmDaySta.getAlarmCount());
                }
            }
        });
        return JsonResponseUtil.succ(dayMap.values());
    }

    /**
     * 获取 按天统计 批量设备的报警数量
     *
     * @author saiuna
     * @Date: 2021/3/5  9:36
     */
    @ApiOperation("报警总数")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = true, dataType = "string"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = true, dataType = "string"),
            @ApiImplicitParam(name = "entId", value = "组织id", required = false, dataType = "long")
    })
    @GetMapping("/getAlarmCount")
    public JsonResult<Integer> getAlarmCount(Long entId, String startTime, String endTime) {
        TokenUser user = getTokenUser();
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        Long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (entId == null) {
            entId = user.getEntId();
        }
        
        // 版本校验
        List<CarVo> carVos = new ArrayList<>();
        getGroupCarCount(entId, null, null, 0L, user, carVos);
        if (carVos.isEmpty()) {
            throw new BaseException(ErrorTranslateCode.VERSION_NOT_SUPPORT, Boolean.TRUE);
        }
        List<Long> carIds = carVos.stream().map(CarVo::getCarId).collect(Collectors.toList());

        Integer count = 0;
        if (carIds.size() > 1000) {
            List<List<Long>> subList = ListUtil.partition(carIds, 1000);
            for (List<Long> sub : subList) {
                count += machineAlarmService.getAlarmCountByCarIds(sub, startTime, endTime);
            }
        } else {
            count = machineAlarmService.getAlarmCountByCarIds(carIds, startTime, endTime);
        }
        return JsonResponseUtil.succ(count);
    }


    //-----------------------------驾驶行为（报表）2021-07-26-----------------------------

    /***
     * 驾驶行为总概览
     * @return
     */
    @ApiOperation("驾驶行为总概览")
    @ApiImplicitParam(name = "req", value = "驾驶行为请求")
    @PostMapping("/getDriveOverView")
    public JsonResult<AlarmDrivingStaVo> getDriveOverView(@RequestBody DriveOverViewDto req) {
        return alarmStaService.getDrivieOverView(req);
    }

    /***
     * 驾驶行为（多设备）概览, 多设备时，一次性返回，
     * @return
     */
    @ApiOperation("驾驶行为（多设备）概览, 多设备时，一次性返回")
    @ApiImplicitParam(name = "req", value = "驾驶行为请求参数")
    @PostMapping("/getDriveSta")
//    @FunctionVersionCheck(functionId = 1044, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    public JsonResult<List<AlarmDrivingStaVo>> getDriveSta(@RequestBody DriveOverViewDto req) {
        //急转弯，急加速，急减速
        return alarmStaService.getDriveSta(req);
    }

    @ApiOperation(value = "驾驶行为数据导出")
    @ApiImplicitParam(name = "req", value = "驾驶行为请求参数")
    @PostMapping("/getDriveStaExport")
//    @FunctionVersionCheck(functionId = 1044, columnKey = "carId", columnKeyType = ColumnKeyType.CARID, includeSingleDevice = true)
    @CommonRepeatRequestChecker
    public void getDriveStaExport(@RequestBody DrivingBehaviorDto req, HttpServletResponse response) {
        alarmStaService.getDriveStaExport(req, response);
    }


    /***
     * 驾驶行为详单-分页
     * @return
     */
    @ApiOperation(value = "驾驶行为详单-分页")
    @ApiImplicitParam(name = "req", value = "驾驶行为请求参数")
    @GetMapping("/getDriveData")
    public JsonResult getById(DrivingBehaviorDto req) {
        //急转弯，急加速，急减速
        TokenUser user = getTokenUser();
        if (req.getCarId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        CarVo car = deviceService.getByCarId(req.getCarId());
        if (car != null) {
            authService.checkDeviceAuth(user, car.getCarId());
        } else {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, req.getCarId(), user.getParentId());
        List<Integer> alarmTypes = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        IPage<MachineAlarm> stasPage =machineAlarmService.queryDetailPage(req.getCarId(), alarmTypes, req.getStartTime(), req.getEndTime(), req.getPageSize(), req.getPageIndex());
        IPage<com.swd.ljdw.api.pojo.alarm.MachineAlarmVo> voPage = stasPage.convert(MachineAlarmConvertor.INSTANCE::toVo);
        List<com.swd.ljdw.api.pojo.alarm.MachineAlarmVo> stas = voPage.getRecords();
        stas.forEach(x -> {
            if (x.getLat() != null && x.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(x.getLat(), x.getLon(), MapConstant.MAP_BAIDU);
                x.setLatc(coor.getLatc());
                x.setLonc(coor.getLonc());
            }
        });
        return JsonResponseUtil.succ(stas, Math.toIntExact(voPage.getTotal()), req);
    }

    /***
     * 驾驶行为详单导出
     * @return
     */
    @ApiOperation(value = "驾驶行为详单导出")
    @ApiImplicitParam(name = "req", value = "驾驶行为请求参数")
    @GetMapping("/getDriveDataExport")
    public void exportById(DrivingBehaviorDto req, HttpServletResponse response) {
        //急转弯，急加速，急减速
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        if (req.getCarId() == null) {
            JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        String lang = user.getLang();
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        if (!userService.checkDeviceAuth(user, req.getCarId())){
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, req.getCarId(), user.getParentId());
        CarVo car = deviceService.getByCarId(req.getCarId());
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Integer> alarmTypes = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        // 获取所有数据
        List<MachineAlarm> stas = machineAlarmService.queryDetail(req.getCarId(), alarmTypes, req.getStartTime(), req.getEndTime());
        // 表格数据行
        List<List<String>> result = new ArrayList<>();
        AlarmDrivingStaVo sta = new AlarmDrivingStaVo(0,0,0);
        AtomicInteger xh = new AtomicInteger(1);
        stas.forEach(x -> {
            handleAlarmCount(sta, x);
            List<String> item = new ArrayList<>();
            item.add(xh.getAndIncrement()+"");
            Integer transCode = AlarmTypeTranslate.getTransCodeByType(x.getAlarmType());
            item.add(languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, transCode, lang));
            item.add(DateTimeUtil.DateTimeToString(x.getAlarmTime()));
            item.add(MileageUtil.getSpeedByPerfence(x.getSpeed().toString(), user.getMileageUnit()).getSpeed2String());
            item.add(MapUtils.getURL(lang,x.getLon(), x.getLat()));
            result.add(item);
        });
        String tableHeaders = excelHeaderBuilderService.getDriveDataTableHeaders(user, car, sta, req);
        if (req.getExportType() == 1) {
            ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        }else {
            ExportPDFUtils.exprotPDFByList(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result, false);
        }
    }

    private void handleAlarmCount(AlarmDrivingStaVo sta, MachineAlarm machineAlarm) {
        if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION.equals(machineAlarm.getAlarmType())) {
            sta.setAccelerationCount(sta.getAccelerationCount() + 1);
        }else if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN.equals(machineAlarm.getAlarmType())) {
            sta.setSharpturnCount(sta.getSharpturnCount() + 1);
        }else if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN.equals(machineAlarm.getAlarmType())) {
            sta.setSlowdownCount(sta.getSlowdownCount() + 1);
        }
    }

    @ApiOperation(value = "告警数量获取接口")
    @GetMapping("/getCountByCarId")
    public JsonResult<GetCountByCarIdResDto> getCountByCarId(GetCountByCarIdReqDto resDto) {
        authService.checkDeviceAuth(getTokenUser(), resDto.getCarId());
        return JsonResponseUtil.succ(alarmStaService.getCountByCarId(resDto));
    }

}