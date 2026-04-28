package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.constant.traslate.GeoConstant;
import com.swd.ljdw.alarm.convertor.CarConvertor;
import com.swd.ljdw.alarm.convertor.CarFenceAlarmConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.AlarmPushUserDto;
import com.swd.ljdw.alarm.entity.dto.mid.CarUserDto;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.entity.po.*;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.feign.EnterpriseService;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.CarFenceAlarmMapper;
import com.swd.ljdw.alarm.mapper.core.CarInOutFenceAlarmMapper;
import com.swd.ljdw.alarm.mapper.sharding.CarAlarmMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.PositionUtil;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.InOutFenceAlarmListDto;
import com.swd.ljdw.api.pojo.alarm.InOutFenceIntervalDto;
import com.swd.ljdw.api.pojo.alarm.RemoteCarFenceIdDto;
import com.swd.ljdw.api.pojo.alarm.RemoteFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseEmployeeResDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.commons.util.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CarFenceAlarmServiceImpl implements CarFenceAlarmService {

    private final static Integer EXPORT_MAX = 1000;

    @Autowired
    private TreeService treeService;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarFenceAlarmMapper carFenceAlarmMapper;
    @Autowired
    private CarInOutFenceAlarmMapper carInOutFenceAlarmMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private CarService carService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;

    @Autowired
    private RemoteEmployeeService employeeService;

    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Autowired
    private UserCustomeService userCustomeService;
    @Resource
    private MachineAlarmService machineAlarmService;
    @Resource
    private MileageConvertService mileageConvertService;
    @Resource
    private CarAlarmMapper carAlarmMapper;



    @Override
    public IPage<CarFenceStatisticVo> statistic(CarFenceAlarmStatisticDto statisticDto, TokenUser user) {

        if (UserUtils.singleDevice(user)){
            if (!carFunctionService.checkCarVersion(user.getUserId(), SaasFunctionIdConstant.SAAS_FUNCTION_INOUT_FENCE_STATISTICS)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
        }

        String startTime = statisticDto.getStartTime();
        String endTime = statisticDto.getEndTime();
        checkTime(user, startTime, endTime);
        IPage<CarFenceStatisticVo> page = null;
        if(statisticDto.getPageIndex() == -1){
            page = Page.of(0, BatchLimitConstant.MAX_COUNT_10000);
        }else {
            page = Page.of(PageUtils.toCurrentPage(statisticDto.getOffset(), statisticDto.getPageSize()), statisticDto.getPageSize());
        }
        // 1.根据前端条件过滤围栏
        List<CarFence> carFences = new ArrayList<>();
        if (statisticDto.getCarFenceType() != null || StringUtils.isNotBlank(statisticDto.getCarFenceName())) {
            carFences = findCarFenceByTypeOrName(statisticDto.getCarFenceType(), statisticDto.getCarFenceName(), user);
            if (CollectionUtils.isEmpty(carFences)){
                page.setTotal(0);
                page.setRecords(Collections.emptyList());
                return page;
            }
        }
        //2. 分组分页查询围栏id
        Map<String, Object> params = new HashMap<>();
//        params.put("userId", userId);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("fkId", user.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        if (!CollectionUtils.isEmpty(carFences)) {
            params.put("carFenceIds", carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(",")));
        }
        IPage<Long> carFenceIdPage = carFenceAlarmMapper.findCarFenceIdByPage(page, params);
        List<Long> carFenceIds = carFenceIdPage.getRecords();
        IPage<CarFenceStatisticVo> carFenceStatisticVoPage = carFenceIdPage.convert(id -> null);

        // 3. 根据围栏id查询所有告警数据
        List<CarInOutFenceAlarm> inOutFenceAlarms = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(carFenceIds)){
            Map<String, Object> param2 = new HashMap<>();
            param2.put("fkId", user.getUserId());
            param2.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
            param2.put("startTime", startTime);
            param2.put("endTime", endTime);
            param2.put("carFenceIds", carFenceIds.stream().map(Objects::toString).collect(Collectors.joining(",")));
            inOutFenceAlarms = carInOutFenceAlarmMapper.findInterval(param2);
        }

        // 4. 统计告警信息
        List<CarFenceStatisticVo> statistic = statistic(carFences, carFenceIds, inOutFenceAlarms, startTime);
        carFenceStatisticVoPage.setRecords(statistic);
        return carFenceStatisticVoPage;
    }

    @Override
    public void statisticExport(CarFenceAlarmStatisticDto carFenceAlarmStatisticDto, TokenUser user, HttpServletResponse response) {
        carFenceAlarmStatisticDto.setPageIndex(-1);
        IPage<CarFenceStatisticVo> pageVO = statistic(carFenceAlarmStatisticDto, user);
        if(pageVO.getRecords().size() == 0){
            return;
        }

        String tableHeaders = excelHeaderBuilderService.getStatisticTableHeaders(user,
                carFenceAlarmStatisticDto.getStartTime(),
                carFenceAlarmStatisticDto.getEndTime());

        String lang = user.getLang().toUpperCase();
        Map<Integer, String> translate = languageTransService.translate(GeoConstant.TRANS_TYPE, GeoConstant.TRANS_CODE_LIST, lang);

        List<List<String>> result = new ArrayList<>();

        List<String> items;
        String fenceTypeTrans;
        for (CarFenceStatisticVo statisticVo : pageVO.getRecords()) {
            items = new ArrayList<>();
            items.add(String.valueOf(statisticVo.getXh()));
            items.add(statisticVo.getFenceName());

            fenceTypeTrans = translate.get(GeoConstant.getTransCodeByType(statisticVo.getFenceType()));
            items.add(fenceTypeTrans);

            items.add(statisticVo.getInFenceCarCount() + "");
            items.add(statisticVo.getOutFenceCarCount() + "");
            items.add(statisticVo.getInOutCarNum() + "");
            String dateTimeString = languageTransService.getDateTimeString(statisticVo.getAverageDurationTime() * 60, lang);
            items.add(dateTimeString);

            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public IPage<CarInOutFenceAlarmVo> inOutFenceDetail(CarInOutFenceDetailDto reqDto, TokenUser user) {
        String startTime = reqDto.getStartTime();
        String endTime = reqDto.getEndTime();
        checkTime(user, startTime, endTime);
        Integer userType = user.getUserType();
        Page<CarInOutFenceAlarmVo> page;
        // 查询全部数据
        if(reqDto.getPageIndex() == -1){
            page = Page.of(0, BatchLimitConstant.MAX_COUNT_10000);
        }else {
            page = Page.of(PageUtils.toCurrentPage(reqDto.getOffset(), reqDto.getPageSize()), reqDto.getPageSize());
        }
        // 1.根据前端条件过滤围栏
        List<CarFence> carFences = new ArrayList<>();
        if (reqDto.getCarFenceType() != null || StringUtils.isNotBlank(reqDto.getCarFenceName())) {
            carFences = findCarFence(reqDto.getCarFenceType(), reqDto.getCarFenceName(), user);
            if (carFences.size() == 0) {
                page.setTotal(0);
                page.setRecords(Collections.emptyList());
                return page;
            }
        }
        HashMap<String, Object> queryParams = new HashMap<>();
        queryParams.put("fkId", user.getUserId());
        queryParams.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        if (UserUtils.singleDevice(user)){
            reqDto.setCarId(user.getUserId());
        }
        if (Objects.nonNull(reqDto.getCarId())){
            if (!carFunctionService.checkCarVersion(reqDto.getCarId(), SaasFunctionIdConstant.SAAS_FUNCTION_INOUT_FENCE_DETAIL)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            CarDto carDto = carService.getByCarId(reqDto.getCarId());
            queryParams.put("imei", carDto.getImei());
        }
        if (StringUtils.isNotBlank(reqDto.getImei())){
            if (!carFunctionService.checkCarVersion(carService.getCarIdByImei(reqDto.getImei()).getData(), SaasFunctionIdConstant.SAAS_FUNCTION_INOUT_FENCE_DETAIL)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            queryParams.put("imei", reqDto.getImei());
        }
        if (!CollectionUtils.isEmpty(carFences)) {
            queryParams.put("carFenceIds", carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(",")));
        }
        if(reqDto.getDuration() != null){
            queryParams.put("duration", reqDto.getDuration() * 60);
        }
        IPage<CarInOutFenceAlarm> inOutFenceAlarmsPage = carInOutFenceAlarmMapper.findInOutFenceByPage(page, queryParams);
        List<CarInOutFenceAlarmVo> data = convert(inOutFenceAlarmsPage.getRecords(), carFences, startTime);
        if (CollectionUtils.isNotEmpty(data)){
            List<Long> carIds = data.stream().map(CarInOutFenceAlarmVo::getCarId).distinct().collect(Collectors.toList());
            List<CarVo> carVoList = deviceService.getByCarIds(carIds);
            if (userType.equals(UserConstant.USER_TYPE_CAR)){
                data.stream().forEach(vo->{vo.setCustomName(user.getUserName());});
            } else {
                Map<Long, Long> carIdDeptIdMap = EntType.GOVERNMENT_ENTERPRISE.getValue().equals(user.getEntType())?
                        carVoList.stream()
                                .filter(carVo -> Objects.nonNull(carVo.getCarId()) && Objects.nonNull(carVo.getDeptId()))
                                .collect(Collectors.toMap(CarVo::getCarId, CarVo::getDeptId, (deptId1, deptId2) -> deptId1)):
                        carVoList.stream()
                                .filter(carVo -> Objects.nonNull(carVo.getCarId()) && Objects.nonNull(carVo.getDeptId()))
                                .collect(Collectors.toMap(CarVo::getCarId, CarVo::getEntId, (entId1, entId2) -> entId1));

                Map<Long, String> customNameMap = userCustomeService.getCustomeName(carIdDeptIdMap,user);
                data.stream().forEach(vo->vo.setCustomName(customNameMap.get(vo.getCarId())));
            }
        }
        IPage<CarInOutFenceAlarmVo> resPage = inOutFenceAlarmsPage.convert(alarm -> null);
        resPage.setRecords(data);
        return resPage;
    }

    @Override
    public void inOutFenceDetailExport(CarInOutFenceDetailDto inOutFenceDatailDto, TokenUser user, HttpServletResponse response) {
        // 重置页数
        inOutFenceDatailDto.setPageIndex(-1);
        IPage<CarInOutFenceAlarmVo> pageVO = inOutFenceDetail(inOutFenceDatailDto, user);
        if(pageVO.getRecords().size() == 0){
            return;
        }
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getInOutFenceDetailTableHeaders(user, inOutFenceDatailDto.getStartTime(), inOutFenceDatailDto.getEndTime());

        String lang = user.getLang();
        Map<Integer, String> translate = languageTransService.translate(GeoConstant.TRANS_TYPE, GeoConstant.TRANS_CODE_LIST, lang);

        List<List<String>> result = new ArrayList<>();

        List<String> items;
        String fenceTypeTrans;
        for (CarInOutFenceAlarmVo fenceAlarmVo : pageVO.getRecords()) {
            items = new ArrayList<>();
            items.add(String.valueOf(fenceAlarmVo.getXh()));
            items.add(fenceAlarmVo.getMachineName());
            items.add(fenceAlarmVo.getCustomName());
            items.add(fenceAlarmVo.getFenceName());

            fenceTypeTrans = translate.get(GeoConstant.getTransCodeByType(fenceAlarmVo.getFenceType()));
            items.add(fenceTypeTrans);

            String inTime = StringUtils.isBlank(fenceAlarmVo.getInTime()) ? null : DateTimeUtil.converUtC0ToLoaclTime(fenceAlarmVo.getInTime(), user.getTimeZone());
            String outTime = StringUtils.isBlank(fenceAlarmVo.getOutTime()) ? null : DateTimeUtil.converUtC0ToLoaclTime(fenceAlarmVo.getOutTime(), user.getTimeZone());
            items.add(inTime);
            items.add(outTime);
            String dateTimeString = languageTransService.getDateTimeString(fenceAlarmVo.getDuration() * 60, lang);
            items.add(dateTimeString);
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public IPage<CarInOutFenceAlarmVo> carFinanceInOutFenceDetail(CarInOutFenceDetailDto alarmDto, TokenUser user) {
//        Long userId = alarmDto.getUserId();
//        Integer userType = alarmDto.getUserType();
//        if (userId == null) {
//            userId = user.getUserId();
//            userType = user.getUserType();
//        }

        String startTime = alarmDto.getStartTime();
        String endTime = alarmDto.getEndTime();
        checkTime(user, startTime, endTime);

        Page<CarInOutFenceAlarmVo> page;

        // 查询全部数据
        if(alarmDto.getPageIndex() == -1){
            page = Page.of(0, BatchLimitConstant.MAX_COUNT_10000);
        }else {
            page = Page.of(PageUtils.toCurrentPage(alarmDto.getOffset(), alarmDto.getPageSize()), alarmDto.getPageSize());
        }

        // 1.根据前端条件过滤围栏
        List<CarFence> carFences = new ArrayList<>();
        if (alarmDto.getCarFenceType() != null || StringUtils.isNotBlank(alarmDto.getCarFenceName())) {
            carFences = findCarFence(alarmDto.getCarFenceType(), alarmDto.getCarFenceName(), user);
            if (carFences.size() == 0) {
                page.setTotal(0);
                page.setRecords(Collections.emptyList());
                return page;
            }
        }

        // 获取用户所有下级
        List<Long> allChildId = userService.getAllChildId(user.getUserId());
        HashMap<String, Object> queryParams = new HashMap<>();
        queryParams.put("userIds", allChildId);
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        queryParams.put("imei", alarmDto.getImei());
        if (!CollectionUtils.isEmpty(carFences)) {
            queryParams.put("carFenceIds", carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(",")));
        }
        if(alarmDto.getDuration() != null){
            queryParams.put("duration", alarmDto.getDuration() * 60);
        }

        IPage<CarInOutFenceAlarm> inOutFenceAlarmsPage = carInOutFenceAlarmMapper.findCarFinanceInOutFenceByPage(page, queryParams);
        List<CarInOutFenceAlarmVo> data = convert(inOutFenceAlarmsPage.getRecords(), carFences, startTime);
        IPage<CarInOutFenceAlarmVo> resPage = inOutFenceAlarmsPage.convert(alarm -> null);
        resPage.setRecords(data);
        return resPage;
    }

    @Override
    public IPage<CarFenceAlarmVo> fenceDetail(CarFenceAlarmDetailDto reqDto, TokenUser user) {
        String startTime = reqDto.getStartTime();
        String endTime = reqDto.getEndTime();
        checkTime(user, startTime, endTime);
        Page<CarFenceAlarmVo> page;
        // 查询全部数据
        if(reqDto.getPageIndex() == -1){
            page = Page.of(0, BatchLimitConstant.MAX_COUNT_10000);
        }else {
            page = Page.of(PageUtils.toCurrentPage(reqDto.getOffset(), reqDto.getPageSize()), reqDto.getPageSize());
        }
        // 获取围栏
        List<CarFence> carFences = getCarFences(reqDto, user);
        if (CollectionUtils.isEmpty(carFences)) {
            page.setTotal(0);
            page.setRecords(Collections.emptyList());
            return page;
        }
        HashMap<String, Object> queryParams = new HashMap<>();
        // 补充定向组织的用户id
        if (reqDto.getEntId() != null) {
            List<RemoteEmployeeBriefInfoDto> employeeList = employeeService.getSupperAdminOfEnt(Collections.singleton(reqDto.getEntId())).getData();
            if (CollectionUtils.isEmpty(employeeList)) {
                queryParams.put("fkId", user.getUserId());
                queryParams.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
            } else {
                queryParams.put("fkId", employeeList.get(0).getEmployeeId());
                queryParams.put("fkIdType", FkIdType.EMPLOYEE);
            }
        } else {
            queryParams.put("fkId", user.getUserId());
            queryParams.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        }
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);

        if (UserUtils.singleDevice(user)){
            reqDto.setCarId(user.getUserId());
        }

        if (Objects.nonNull(reqDto.getCarId())){
            if (!carFunctionService.checkCarVersion(reqDto.getCarId(), SaasFunctionIdConstant.SAAS_FUNCTION_FENCE_ALARM_DETAIL)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            CarDto carDto = carService.getByCarId(reqDto.getCarId());
            queryParams.put("imei", carDto.getImei());
        }
        if (StringUtils.isNotBlank(reqDto.getImei())){
            if (!carFunctionService.checkCarVersion(carService.getCarIdByImei(reqDto.getImei()).getData(), SaasFunctionIdConstant.SAAS_FUNCTION_FENCE_ALARM_DETAIL)) {
                InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
            queryParams.put("imei", reqDto.getImei());
        }
        if (CollectionUtils.isNotEmpty(carFences)) {
            queryParams.put("carFenceIds", carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(",")));
        }
        if (Objects.nonNull(reqDto.getAlarmType())){
            queryParams.put("alarmType", reqDto.getAlarmType());
        }
        Long userId = Optional.ofNullable(queryParams.get("fkId")).map(s->Long.parseLong(s.toString())).orElse(null);
        IPage<CarFenceAlarm> carFenceAlarmsPage = carFenceAlarmMapper.findFenceAlarmsByPage(page, queryParams);
        List<CarFenceAlarmVo> data = convertCarFenceAlarm(carFenceAlarmsPage.getRecords(), userId, carFences);
        IPage<CarFenceAlarmVo> resPage = new PageDTO<>();
//        IPage<CarFenceAlarmVo> resPage = carFenceAlarmsPage.convert(alarm -> BeanUtil.copyProperties(alarm, CarFenceAlarmVo.class));
        if(CollectionUtils.isNotEmpty(data)){
            List<Long> carIds = data.stream().map(CarFenceAlarmVo::getCarId).distinct().collect(Collectors.toList());
            List<CarVo> carVoList = deviceService.getByCarIds(carIds);
            Map<Long, Long> carIdDeptIdMap = carVoList.stream().collect(Collectors.toMap(CarVo::getCarId, CarVo::getEntId, (entId1, entId2) -> entId1));

            Map<Long, String> customNameMap = userCustomeService.getCustomeName(carIdDeptIdMap,user);
            data.forEach(record->{record.setCustomName(customNameMap.get(record.getCarId()));});
        }
        resPage.setRecords(data);
        resPage.setTotal(carFenceAlarmsPage.getTotal());
        return resPage;
    }

    private List<CarFence> getCarFences(CarFenceAlarmDetailDto reqDto, TokenUser user) {
        // 根据前端参数获取
        if (StringUtils.isNotBlank(reqDto.getCarFenceName())) {
            return findCarFenceByTypeOrName(null, reqDto.getCarFenceName(), user);
        } else {
            // 默认获取全部，防止并发状态下删除围栏，会出现有围栏报警入库，但是没有相应围栏，导致NPE
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            return carFenceService.getSimpleInfoByUserIdAndUserType(objectDto.getObjectId(), objectDto.getObjectType());
        }
    }

    @Override
    public void fenceAlarmDetailExport(CarFenceAlarmDetailDto carFenceAlarmDetailDto, TokenUser user, HttpServletResponse response) {
        carFenceAlarmDetailDto.setPageIndex(-1);
        IPage<CarFenceAlarmVo> pageVO = fenceDetail(carFenceAlarmDetailDto, user);

        if(pageVO.getRecords().size() == 0){
            return;
        }

        if (Objects.nonNull(user.getEntId())) {
            List<RemoteEmployeeBriefInfoDto> data = employeeService.getSupperAdminOfEnt(Collections.singleton(user.getEntId())).getData();
            if (CollectionUtils.isNotEmpty(data)) {
                user.setUserId(data.get(0).getEmployeeId());
            }
        }

        // 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getFenceAlarmDetailTableHeaders(user, carFenceAlarmDetailDto.getStartTime(), carFenceAlarmDetailDto.getEndTime(),speedUnit);

        List<List<String>> result = new ArrayList<>();

        List<Integer> fenceTypeEnLists = Arrays.asList(AlarmTypeTranslate.GEO_FENCE_IN_ALARM3.getTransCode(), AlarmTypeTranslate.GEO_FENCE_OUT_ALARM3.getTransCode(),AlarmTypeTranslate.FENCE_OVERSPEED_ALARM.getTransCode());
        Map<Integer, String> translate = languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, fenceTypeEnLists, user.getLang());


        List<String> items;
        String alarmTypeTrans;
        boolean isLocal = user.getLang().toUpperCase().contains("CN");
        for (CarFenceAlarmVo fenceAlarmVo : pageVO.getRecords()) {
            items = new ArrayList<>();
            items.add(String.valueOf(fenceAlarmVo.getXh()));
            items.add(fenceAlarmVo.getMachineName());
            items.add(fenceAlarmVo.getUserName());
            items.add(fenceAlarmVo.getFenceName());

            alarmTypeTrans = translate.get(AlarmTypeTranslate.getTransCodeByType(fenceAlarmVo.getAlarmType()));
            items.add(alarmTypeTrans);

            String speed      = Objects.nonNull(fenceAlarmVo.getSpeed())&&!BigDecimal.ZERO.equals(fenceAlarmVo.getSpeed()) ? fenceAlarmVo.getSpeed().toPlainString() : "-";
            String speedLimit = Objects.nonNull(fenceAlarmVo.getSpeedLimit())&&!BigDecimal.ZERO.equals(fenceAlarmVo.getSpeedLimit()) ?fenceAlarmVo.getSpeedLimit().toPlainString(): "-";
            items.add(speed);
            items.add(speedLimit);

            String pointDt = DateTimeUtil.converUtC0ToLoaclTime(fenceAlarmVo.getPointDt(), user.getTimeZone());
            items.add(pointDt);

            String location = isLocal ? PositionUtil.getLocalPositionUrl(fenceAlarmVo.getLat(), fenceAlarmVo.getLon()) :
                    PositionUtil.getForeignPositionUrl(fenceAlarmVo.getLat(), fenceAlarmVo.getLon());
            items.add(location);
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    public void deleteByUserIdAndFenceId(Long userId, Long carFenceId) {
        carFenceAlarmMapper.deleteByUserIdAndFenceId(carFenceId, DateTimeUtil.getUTCNowTime());
    }

    /**
     * 统计围栏
     *
     * @param carFences      根据前端围栏名称、围栏类型查询的围栏表
     * @param carFenceIds    分组排序查询得到的id
     * @param inOutFenceAlarms 围栏告警结果集
     */
    private List<CarFenceStatisticVo> statistic(List<CarFence> carFences, List<Long> carFenceIds,
                                                List<CarInOutFenceAlarm> inOutFenceAlarms, String startTime) {
        if (CollectionUtils.isEmpty(carFenceIds)){
            return Collections.emptyList();
        }
        if (CollectionUtils.isEmpty(carFences)) {
            carFences = carFenceService.getByIds(carFenceIds);
        }
        Map<Long, CarFence> carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));
        Map<Long, List<CarInOutFenceAlarm>> inoutFenceMap = new HashMap<>();
        List<CarInOutFenceAlarm> temp;
        for (CarInOutFenceAlarm inOutFenceAlarm : inOutFenceAlarms) {
            temp = inoutFenceMap.get(inOutFenceAlarm.getCarFenceId());
            if (temp == null) {
                temp = new ArrayList<>();
                inoutFenceMap.put(inOutFenceAlarm.getCarFenceId(), temp);
            }
            temp.add(inOutFenceAlarm);
        }
        List<CarFenceStatisticVo> result = new ArrayList<>();
        List<CarInOutFenceAlarm> temp2;
        CarFenceStatisticVo vo;
        /**入围栏车次数*/
        int inFenceCarCount;
        /**出围栏车次数*/
        int outFenceCarCount;
        /**出入围栏车辆*/
        Set<String> inOutCarSet;
        /**总计停留时长*/
        int durationTimeTotal;
        int xh = 1;
        for (Long carFenceId : carFenceIds) {
            CarFence carFence = carFenceMap.get(carFenceId);
            if (Objects.isNull(carFence)){
                // 已经删除的告警不统计在内
                continue;
            }
            temp2 = inoutFenceMap.get(carFenceId);
            // 初始化相关属性
            vo = new CarFenceStatisticVo();
            inFenceCarCount = 0;
            outFenceCarCount = 0;
            inOutCarSet = new HashSet<>();
            durationTimeTotal = 0;
            vo.setXh(xh++);
            // 填充围栏属性
            vo.setFenceName(carFence.getName());
            vo.setFenceType(carFence.getType());
            // 填充计数属性
            if (Objects.nonNull(temp2)){
                for (CarInOutFenceAlarm inOutFenceAlarm : temp2) {
                    // -1 代表进出围栏有一个为空
                    if(!inOutFenceAlarm.getDuration().equals(-1)){
                        inFenceCarCount++;
                        outFenceCarCount++;
                    }else if(StringUtils.isNotBlank(inOutFenceAlarm.getInTime())){
                        inFenceCarCount++;
                    }else {
                        outFenceCarCount++;
                    }
                    inOutCarSet.add(inOutFenceAlarm.getImei());
                    // 计算停留时长
                    durationTimeTotal += calcDurationTime(inOutFenceAlarm, startTime);
                }
                // 填充停留时长(分钟)
                vo.setAverageDurationTime(durationTimeTotal / temp2.size() / 60);
            } else {
                vo.setAverageDurationTime(0);
            }
            vo.setInFenceCarCount(inFenceCarCount);
            vo.setOutFenceCarCount(outFenceCarCount);
            vo.setInOutCarNum(inOutCarSet.size());
            result.add(vo);
        }
        return result;
    }

    /**
     * 根据名称和类型查找对应的围栏
     */
    private List<CarFence> findCarFence(Integer carFenceType, String carFenceName, TokenUser user) {
        List<CarFence> carFences = new ArrayList<>();
        if (carFenceType != null || StringUtils.isNotBlank(carFenceName)) {
            CarFenceDto carFenceDto = new CarFenceDto();
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            carFenceDto.setObjectId(objectDto.getObjectId());
            carFenceDto.setObjectType(objectDto.getObjectType());
//            carFenceDto.setUserType(userType);
            carFenceDto.setName(carFenceName);
            if (carFenceType != null) {
                carFenceDto.setTypes(Collections.singletonList(carFenceType));
            }
            carFenceDto.setPageIndex(1);
            carFenceDto.setPageSize(1000);
            carFences = carFenceService.queryByDeptIdPage(carFenceDto).getRecords();
        }
        return carFences;
    }

    /**
     * 根据名称和类型查找对应的围栏
     */
    private List<CarFence> findCarFenceByTypeOrName(Integer carFenceType, String carFenceName, TokenUser user) {
        List<CarFence> carFences = new ArrayList<>();
        if (carFenceType != null || StringUtils.isNotBlank(carFenceName)) {
            CarFenceDto carFenceDto = new CarFenceDto();
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            carFenceDto.setObjectId(objectDto.getObjectId());
            carFenceDto.setObjectType(objectDto.getObjectType());
//            carFenceDto.setUserType(userType);
            carFenceDto.setName(carFenceName);
            if (carFenceType != null) {
                carFenceDto.setTypes(Collections.singletonList(carFenceType));
            }
            carFenceDto.setPageIndex(1);
            carFenceDto.setPageSize(1000);
            carFences = carFenceService.queryByDeptIdPage(carFenceDto).getRecords();
        }
        return carFences;
    }

    /**
     * 校验权限和时间
     */
    private void checkTime(TokenUser user, String startTime, String endTime) {
        // 验证用户操作权限
//        treeService.groupAuthCheck(user.getUserId(), targetUserId);

        // 时间跨度不能超一个月
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        Long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        // 只能查询近半年(180天)数据
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        String localStartTime = DateTimeUtil.convertLocalTimeToUTC0(startTime, user.getTimeZone());
        if (DateTimeUtil.diffDays(utcNowTime, localStartTime) > 180) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }

    private List<CarInOutFenceAlarmVo> convert(List<CarInOutFenceAlarm> inOutFenceAlarms,
                                               List<CarFence> carFences,
                                               String startTime) {
        if (CollectionUtils.isEmpty(inOutFenceAlarms)){
            return Collections.EMPTY_LIST;
        }
        if (CollectionUtils.isEmpty(carFences)) {
            List<Long> carFenceIds = inOutFenceAlarms.stream().map(CarInOutFenceAlarm::getCarFenceId).distinct().collect(Collectors.toList());
            carFences = carFenceService.getByIds(carFenceIds);
        }
        List<String> imeis = inOutFenceAlarms.stream().map(CarInOutFenceAlarm::getImei).distinct().collect(Collectors.toList());
        List<CarUserDto> carUsers = getCarUserBatchByImei(imeis);

        Map<Long, CarFence> carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));
        Map<String, CarUserDto> carUserDTOMap = carUsers.stream().collect(Collectors.toMap(CarUserDto::getImei, v -> v));

        List<CarInOutFenceAlarmVo> result = new ArrayList<>();
        int xh = 1;
        CarUserDto carUserDTO;
        CarFence carFence;
        for (CarInOutFenceAlarm inOutFenceAlarm : inOutFenceAlarms) {
            carUserDTO = carUserDTOMap.get(inOutFenceAlarm.getImei());
            carFence = carFenceMap.get(inOutFenceAlarm.getCarFenceId());
            if(carFence ==null){
                continue;
            }
            CarInOutFenceAlarmVo vo = new CarInOutFenceAlarmVo();
            BeanUtil.copyProperties(inOutFenceAlarm, vo);
            vo.setXh(xh++);
            vo.setMachineName(carUserDTO.getMachineName());
            vo.setCarId(carUserDTO.getCarId());
            vo.setImei(carUserDTO.getImei());
            vo.setUserName(carUserDTO.getEntName());
            vo.setFenceName(carFence.getName());
            vo.setFenceType(carFence.getType());
            vo.setDuration(calcDurationTime(inOutFenceAlarm, startTime) / 60);
            result.add(vo);
        }
        return result;
    }

    private List<CarUserDto> getCarUserBatchByImei(List<String> imeis) {
        List<RemoteCarResDto> remoteCarResDtoList = deviceService.getByImeis(imeis);
        List<Long> entIds = remoteCarResDtoList.stream()
                .map(RemoteCarResDto::getEntId)
                .collect(Collectors.toList());
        List<EnterpriseDto> remoteEnterpriseDtoList = enterpriseService.getEnterpriseByIds(entIds);
        Map<Long, String> entIdNameMap = remoteEnterpriseDtoList.stream()
                .collect(Collectors.toMap(EnterpriseDto::getEntId, EnterpriseDto::getEntName, (oldValue, newValue) -> oldValue));
        return remoteCarResDtoList.stream()
                .map(CarConvertor.INSTANCE::remoteCarResDtoToCarUserDto)
                .peek(carUserDto -> carUserDto.setEntName(entIdNameMap.get(carUserDto.getEntId())))
                .collect(Collectors.toList());
    }

    private List<CarFenceAlarmVo> convertCarFenceAlarm(List<CarFenceAlarm> carFenceAlarms, Long userId, List<CarFence> carFences) {
        List<CarFenceAlarmVo> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(carFences)) {
            List<Long> carFenceIds = carFenceAlarms.stream().map(CarFenceAlarm::getCarFenceId).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(carFenceIds)){
                return result;
            }
            carFences = carFenceService.getByIds(carFenceIds);
        }
        List<String> imeis = carFenceAlarms.stream().map(CarFenceAlarm::getImei).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(imeis)){
            return result;
        }
        List<CarUserDto> carUsers = getCarUserBatchByImei(imeis);

        Map<Long, CarFence> carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));
        Map<String, CarUserDto> carUserDTOMap = carUsers.stream().collect(Collectors.toMap(CarUserDto::getImei, v -> v));
        String speedUnit = MileageConstant.KILOMETER_PER_HOUR;
        if (Objects.nonNull(userId)) {
            speedUnit = mileageConvertService.getSpeedUnit(userId);
        }

        int xh = 1;
        CarUserDto carUserDTO;
        CarFence carFence;
        for (List<CarFenceAlarm> fenceAlarms : Lists.partition(carFenceAlarms, 1000)) {
            Set<Long> fkIds = fenceAlarms.stream().map(CarFenceAlarm::getFkId).collect(Collectors.toSet());
            List<String> alarmIds = fenceAlarms.stream().map(this::buildAlarmId).collect(Collectors.toList());
            List<CarAlarm> carAlarms = carAlarmMapper.getByFkIdsAndAlarmIds(fkIds, alarmIds);
            Map<String, CarAlarm> alarmId2CarAlarm = carAlarms.stream().collect(Collectors.toMap(CarAlarm::getAlarmId, Function.identity(), (a, b) -> a));

            for (CarFenceAlarm carFenceAlarm : fenceAlarms) {

                BigDecimal speed = BigDecimal.ZERO;
                if(Objects.isNull(carFenceAlarm.getSpeed())){
                    CarAlarm carAlarm = alarmId2CarAlarm.getOrDefault(buildAlarmId(carFenceAlarm),null);
                    BigDecimal speedBig = Optional.ofNullable(carAlarm).map(s -> new BigDecimal(s.getSpeed())).orElse(BigDecimal.ZERO);
                    speed = convertSpeedByUnit(speedBig, speedUnit);
                }else {
                    speed = convertSpeedByUnit(BigDecimal.valueOf(carFenceAlarm.getSpeed()), speedUnit);
                }

                BigDecimal speedLimitInt = BigDecimal.ZERO;
                carFence = carFenceMap.get(carFenceAlarm.getCarFenceId());
                if (Objects.isNull(carFenceAlarm.getSpeedLimit())) {
                    BigDecimal speedLimit = Optional.of(carFence).map(CarFence::getSpeedLimit).orElse(BigDecimal.ZERO);
                    speedLimitInt = convertSpeedByUnit(speedLimit, speedUnit);
                } else {
                    speedLimitInt = convertSpeedByUnit(carFenceAlarm.getSpeedLimit(), speedUnit);
                }

                CarFenceAlarmVo vo = CarFenceAlarmConvertor.INSTANCE.toVo(carFenceAlarm);
                carUserDTO = carUserDTOMap.get(carFenceAlarm.getImei());
                vo.setXh(xh++);
                vo.setAlarmType(carFenceAlarm.getAlarmType());
                vo.setMachineName(carUserDTO.getMachineName());
                vo.setImei(carUserDTO.getImei());
                vo.setCarId(carUserDTO.getCarId());
                vo.setUserName(carUserDTO.getEntName());
                vo.setFenceName(carFence.getName());
                vo.setSpeedLimit(speedLimitInt);
                vo.setSpeed(speed);
                result.add(vo);
            }
        }
        return result;
    }

    private String buildAlarmId(CarFenceAlarm carFenceAlarm) {
        return new StringJoiner("#")
                .add(carFenceAlarm.getFkId().toString())
                .add(carFenceAlarm.getAlarmTime())
                .add(carFenceAlarm.getAlarmType().toString())
                .add(carFenceAlarm.getImei().toString())
                .toString();
    }

    private BigDecimal convertSpeedByUnit (BigDecimal speed, String unit) {
        BigDecimal convertResult;
        //长度单位为英里时 km/h转 英里
        if (! StringUtils.equals(unit, MileageConstant.KILOMETER_PER_HOUR)) {
            SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
            convertResult = speedConvertDTO.getSpeed().setScale(2, RoundingMode.FLOOR);
        } else {
            convertResult = speed.setScale(2, RoundingMode.FLOOR);
        }
        if (convertResult.stripTrailingZeros().scale() <= 0) {
            return convertResult.stripTrailingZeros();
        }
        return convertResult;
    }
    /**
     * 临界值计算停留时间
     */
    private int calcDurationTime(CarInOutFenceAlarm carInOutFenceAlarm, String startTime) {
        if (carInOutFenceAlarm.getDuration() != -1) {
            return carInOutFenceAlarm.getDuration();
        } else if (StringUtils.isEmpty(carInOutFenceAlarm.getOutTime())) {
            // 只有进入时间，无离开时间，默认离开时间=当前时间
            return DateTimeUtil.getTime(carInOutFenceAlarm.getInTime(), DateTimeUtil.getUTCNowTime());
        } else if (StringUtils.isEmpty(carInOutFenceAlarm.getInTime())) {
            // 只有离开时间，无进入时间，默认进入时间=startTime
            return DateTimeUtil.getTime(startTime, carInOutFenceAlarm.getOutTime());
        }
        return 0;
    }

    @Override
    public void genFenceAlarmSaveData(List<AlarmPushUserDto> users, PositionDto position, Integer alarmType, Long fenceId, RemoteCarResDto car, CarFence carFence) {
        String utcTime = DateTimeUtil.getUTCNowTime(Long.valueOf(position.getPointDt()));
        // 基于参数生成模板信息
        CarFenceAlarm modelFenceAlarm = generateBaseFenceAlarm(position, alarmType, fenceId, car, utcTime, carFence);
        CarInOutFenceAlarm modelInOutFenceAlarm = generateBaseInOutFenceAlarm(fenceId, car, utcTime);
        // 围栏告警数据
        List<CarFenceAlarm> saveFenceAlarms = new ArrayList<>();
        CarFenceAlarm fenceAlarmDB;
        // 进出围栏告警区间数据
        List<CarInOutFenceAlarm> saveAlarms = new ArrayList<>();
        List<CarInOutFenceAlarm> updateAlarms = new ArrayList<>();
        CarInOutFenceAlarm dbInOutFence;
        for (AlarmPushUserDto user : users) {
            fenceAlarmDB = new CarFenceAlarm();
            BeanUtils.copyProperties(modelFenceAlarm, fenceAlarmDB);
            fenceAlarmDB.setFkId(user.getUserId());
            fenceAlarmDB.setFkIdType(FkIdType.fromUserType(user.getUserType()));
            saveFenceAlarms.add(fenceAlarmDB);
            // ==== 进出区间判定 ====
            // 1. 进入围栏 直接保存
            if(AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN.equals(alarmType)){
                dbInOutFence = new CarInOutFenceAlarm();
                BeanUtils.copyProperties(modelInOutFenceAlarm, dbInOutFence);
                dbInOutFence.setFkId(user.getUserId());
                dbInOutFence.setFkIdType(FkIdType.fromUserType(user.getUserType()));
                dbInOutFence.setInTime(utcTime);
                saveAlarms.add(dbInOutFence);
            } else if (AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT.equals(alarmType)) {
                // 2.出去围栏，找到上一个进入围栏的数据
                Map<String,Object> params = new HashMap<>();
                params.put("fkId", user.getUserId());
                params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
                params.put("inTime", utcTime);
                params.put("imei", car.getImei());
                params.put("carFenceId", fenceId);
                CarInOutFenceAlarm lastAlarm = carInOutFenceAlarmMapper.findLastAlarm(params);
                if(lastAlarm == null){
                    dbInOutFence = new CarInOutFenceAlarm();
                    BeanUtils.copyProperties(modelInOutFenceAlarm, dbInOutFence);
                    dbInOutFence.setFkId(user.getUserId());
                    dbInOutFence.setFkIdType(FkIdType.fromUserType(user.getUserType()));
                    dbInOutFence.setOutTime(utcTime);
                    saveAlarms.add(dbInOutFence);
                }else {
                    lastAlarm.setOutTime(utcTime);
                    lastAlarm.setDuration(DateTimeUtil.getTime(lastAlarm.getInTime(), utcTime));
                    updateAlarms.add(lastAlarm);
                }
            }
        }
        if(CollectionUtils.isNotEmpty(saveFenceAlarms)){
            carFenceAlarmMapper.batchSave(saveFenceAlarms);
        }
        if(CollectionUtils.isNotEmpty(saveAlarms)){
            carInOutFenceAlarmMapper.batchSave(saveAlarms);
        }
        if(CollectionUtils.isNotEmpty(updateAlarms)){
            carInOutFenceAlarmMapper.batchUpdate(updateAlarms);
        }
    }

    private CarFenceAlarm generateBaseFenceAlarm(PositionDto position, Integer alarmType, Long fenceId, RemoteCarResDto car, String utcTime, CarFence carFence){
        CarFenceAlarm modelData = new CarFenceAlarm();
        modelData.setCarFenceId(fenceId);
        modelData.setAlarmType(alarmType);
        modelData.setImei(car.getImei());
        modelData.setAlarmTime(utcTime);
        modelData.setPointDt(utcTime);
        modelData.setLon(position.getLon());
        modelData.setLat(position.getLat());
        modelData.setSpeedLimit(carFence.getSpeedLimit());
        modelData.setSpeed(position.getSpeed());
        return modelData;
    }

    private CarInOutFenceAlarm generateBaseInOutFenceAlarm(Long fenceId, RemoteCarResDto car, String utcTime){
        CarInOutFenceAlarm model = new CarInOutFenceAlarm();
        model.setCarFenceId(fenceId);
        model.setImei(car.getImei());
        model.setDuration(-1);
        return model;
    }

    @Override
    public List<Long> findCarFenceIdByPage(RemoteCarFenceIdDto dto) {
        Page<CarFenceStatisticVo> page = Page.of(0, BatchLimitConstant.MAX_COUNT_1000);

        Map<String, Object> params = new HashMap<>();
        params.put("fkId", dto.getFkId());
        params.put("fkIdType", dto.getFkIdType());
        params.put("startTime", dto.getStartTime());
        params.put("endTime", dto.getEndTime());
        if (StrUtil.isNotBlank(dto.getCarFenceIds())) {
            params.put("carFenceIds", dto.getCarFenceIds());
        }
        IPage<Long> carFenceIdPage = carFenceAlarmMapper.findCarFenceIdByPage(page, params);
        return carFenceIdPage.getRecords();
    }

    @Override
    public List<CarFenceAlarm> findFenceAlarmsByPage(RemoteFenceAlarmDetailDto dto) {
        Page<CarFenceAlarmVo> page = Page.of(0, BatchLimitConstant.MAX_COUNT_1000);

        HashMap<String, Object> queryParams = new HashMap<>();
        queryParams.put("fkId", dto.getFkId());
        queryParams.put("fkIdType", dto.getFkIdType());
        queryParams.put("startTime", dto.getStartTime());
        queryParams.put("endTime", dto.getEndTime());
        queryParams.put("imei", dto.getImei());
        if (StrUtil.isNotBlank(dto.getCarFenceIds())) {
            queryParams.put("carFenceIds", dto.getCarFenceIds());
        }
        if(CollectionUtils.isNotEmpty(dto.getAlarmTypes())){
            queryParams.put("alarmTypes", dto.getAlarmTypes());
        }
        IPage<CarFenceAlarm> carFenceAlarmsPage = carFenceAlarmMapper.findFenceAlarmsByPage(page, queryParams);
        return carFenceAlarmsPage.getRecords();
    }

    @Override
    public List<CarInOutFenceAlarm> findInOutFenceByPage(InOutFenceAlarmListDto dto) {
        String startTime = dto.getStartTime();
        String endTime = dto.getEndTime();

        Page<CarInOutFenceAlarmVo> page = Page.of(0, BatchLimitConstant.MAX_COUNT_1000);

        HashMap<String, Object> queryParams = new HashMap<>();
        queryParams.put("fkId", dto.getFkId());
        queryParams.put("fkIdType", dto.getFkIdType());
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        queryParams.put("imei", dto.getImei());
        if (StrUtil.isNotBlank(dto.getCarFenceIds())) {
            queryParams.put("carFenceIds", dto.getCarFenceIds());
        }
        if (dto.getDuration() != null) {
            queryParams.put("duration", dto.getDuration() * 60);
        }

        IPage<CarInOutFenceAlarm> inOutFenceAlarmsPage = carInOutFenceAlarmMapper.findInOutFenceByPage(page, queryParams);
        return inOutFenceAlarmsPage.getRecords();
    }

    @Override
    public List<CarInOutFenceAlarm> findInOutFenceByPageAndImeiList(InOutFenceAlarmListDto dto) {
        String startTime = dto.getStartTime();
        String endTime = dto.getEndTime();

        Page<CarInOutFenceAlarmVo> page = Page.of(0, BatchLimitConstant.MAX_COUNT_1000);

        HashMap<String, Object> queryParams = new HashMap<>();
        queryParams.put("fkId", dto.getFkId());
        queryParams.put("fkIdType", dto.getFkIdType());
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        if (StrUtil.isNotBlank(dto.getImeiList())) {
            queryParams.put("imeiList", dto.getImeiList());
        }
        if (StrUtil.isNotBlank(dto.getCarFenceIds())) {
            queryParams.put("carFenceIds", dto.getCarFenceIds());
        }
        if (dto.getDuration() != null) {
            queryParams.put("duration", dto.getDuration());
        }

        IPage<CarInOutFenceAlarm> inOutFenceAlarmsPage = carInOutFenceAlarmMapper.findInOutFenceByPageAndImeiList(page, queryParams);
        return inOutFenceAlarmsPage.getRecords();
    }

    @Override
    public List<CarInOutFenceAlarm> findInterval(InOutFenceIntervalDto dto) {
        if (StringUtils.isBlank(dto.getCarFenceIds())) {
            return Collections.EMPTY_LIST;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", dto.getFkId());
        params.put("fkIdType", dto.getFkIdType());
        params.put("startTime", dto.getStartTime());
        params.put("endTime", dto.getEndTime());
        params.put("carFenceIds", dto.getCarFenceIds());
        return carInOutFenceAlarmMapper.findInterval(params);
    }

    @Override
    public PageVO<CarFenceAlarmVo> fleetFenceDetail(FleetCarFenceAlarmDetailReq req, TokenUser user) {
        Long userId = user.getUserId();
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        checkAuthAndTime(user, userId, startTime, endTime);
        CarDto car = carService.getByCarId(req.getCarId());
        // 1.根据前端条件过滤围栏
        Map<String, Object> queryParams = new HashMap<>();
        PageVO<CarFenceAlarmVo> result = new PageVO<>();

        queryParams.put("fkId", userId);
        queryParams.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        queryParams.put("imei", car.getImei());

        Long total = carFenceAlarmMapper.countFenceAlarmsJoinFence(queryParams);
        result.setTotal(total);
        if (total == 0) {
            result.setData(new ArrayList<>());
            return result;
        }
        // 查询全部数据
        queryParams.put("rowIndex", (req.getPageIndex() - 1) * req.getPageSize());
        queryParams.put("rowCount", req.getPageSize());

        List<CarFenceAlarmVo> data = carFenceAlarmMapper.findFenceAlarmsJoinFenceByPage(queryParams);
        AtomicInteger xh = new AtomicInteger(1);
        data.forEach(item->{
            item.setXh(xh.getAndIncrement());
            item.setMachineName(car.getMachineName());
            item.setUserName(user.getUserName());
            // 校准经纬度
            Coordinate coor = calibrateService.calCoordinate(item.getLat(), item.getLon(), MapConstant.MAP_BAIDU);
            item.setLatC(coor.getLatc());
            item.setLonC(coor.getLonc());
        });
        result.setData(data);
        return result;
    }

    /**
     * 校验权限和时间
     */
    private void checkAuthAndTime(TokenUser user, long targetUserId, String startTime, String endTime) {
        // 验证用户操作权限
        treeService.groupAuthCheck(user.getUserId(), targetUserId);

        // 时间跨度不能超一个月
        ValidatorUtils.validParmsOfTime(startTime, endTime);
        Long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, true);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        // 只能查询近半年(180天)数据
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        String localStartTime = DateTimeUtil.convertLocalTimeToUTC0(startTime, user.getTimeZone());
        if (DateTimeUtil.diffDays(utcNowTime, localStartTime) > 180) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }


    public static final int BATCH_INSERT_SIZE = 2000;
    public static final int BATCH_QUERY_SIZE = 2000;

    private ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Override
    public void carFenceAlarmDataCompensation (Long entId, Integer fenceType, String startTime, String endTime) {

        //查询用户所属围栏
        List<CarFence> carFences = carFenceService.getByObjectIdAndObjectType(entId, fenceType);

        List<RemoteEnterpriseEmployeeResDto> allEmployee = userService.getAllEmployee(Collections.singletonList(entId));

        List<Long> fenceIds = carFences.stream().map(CarFence::getCarFenceId).distinct().collect(Collectors.toList());
        //查询每个围栏对应绑定的设备
        Map<Long, List<CarFenceBound>> fenceBoundCarMap = getFenceBoundCarsByCarFenceIds(fenceIds);

        // 累积需要插入的记录
        List<CarFenceAlarm> fenceAlarmBatch = new ArrayList<>(BATCH_INSERT_SIZE);
        List<CarInOutFenceAlarm> inOutAlarmBatch = new ArrayList<>(BATCH_INSERT_SIZE);

        // 批量查询所有围栏的报警记录
        List<BoundCarFenceAlarm> allCarFenceAlarms = getBatchBoundCarFenceAlarms(fenceIds, startTime, endTime);
        // 批量查询所有围栏的进出围栏报警记录
        List<BoundCarInOutFenceAlarm> allCarInOutFenceAlarms = getBatchCarInOutFenceAlarms(fenceIds, startTime, endTime);

        // 按围栏ID分组报警记录
        Map<Long, List<BoundCarFenceAlarm>> carFenceAlarmByFenceId = allCarFenceAlarms.stream()
                .collect(Collectors.groupingBy(BoundCarFenceAlarm::getCarFenceId));

        Map<Long, List<BoundCarInOutFenceAlarm>> carInOutFenceAlarmByFenceId = allCarInOutFenceAlarms.stream()
                .collect(Collectors.groupingBy(BoundCarInOutFenceAlarm::getCarFenceId));

        List<CompletableFuture<Void>> futureList = new ArrayList<>();

        for (Map.Entry<Long, List<CarFenceBound>> boundCar : fenceBoundCarMap.entrySet()) {
            //查询出围栏每个设备在时间范围内所有的围栏报警记录
            Long fenceId = boundCar.getKey();
            Set<Long> carIds = boundCar.getValue().stream().map(CarFenceBound::getCarId).collect(Collectors.toSet());
            try {

                CompletableFuture<Void> executor = CompletableFuture.runAsync(() -> {
                    //设备围栏报警信息
                    List<BoundCarFenceAlarm> carFenceAlarmVos = carFenceAlarmByFenceId.getOrDefault(fenceId, Collections.emptyList());
                    Map<Boolean, List<BoundCarFenceAlarm>> carFenceAlarmMap = carFenceAlarmVos
                            .stream()
                            .collect(Collectors.partitioningBy(item -> carIds.contains(item.getFkId())));

                    //设备进出围栏报警信息
                    List<BoundCarInOutFenceAlarm> inOutFenceAlarms = carInOutFenceAlarmByFenceId.getOrDefault(fenceId, Collections.emptyList());
                    Map<Boolean, List<BoundCarInOutFenceAlarm>> carInOutAlarmMap = inOutFenceAlarms
                            .stream()
                            .collect(Collectors.partitioningBy(item -> carIds.contains(item.getFkId())));

                    //单设备报警记录封装成围栏用户报警记录
                    List<CarFenceAlarm> carFenceAlarms = preGenerateFenceAlarm(carFenceAlarmMap.get(true), allEmployee.get(0));

                    //封装的围栏报警记录与剔除剩余的报警记录比较，筛选出未入库的报警记录
                    List<CarFenceAlarm> insertCarFenceAlarms = dataComparisonElimination(carFenceAlarmMap.get(false), carFenceAlarms);

                    List<CarInOutFenceAlarm> carInOutFenceAlarms = preGenerateInOutFenceAlarm(carInOutAlarmMap.get(true), allEmployee.get(0));
                    //封装的围栏进出报警记录与剔除剩余的报警记录比较，筛选出未入库的报警记录
                    List<CarInOutFenceAlarm> insertCarInOutFenceAlarms = inOutFenceAlarmDataComparisonElimination(carInOutAlarmMap.get(false), carInOutFenceAlarms);

                    // 累积需要插入的记录
                    fenceAlarmBatch.addAll(insertCarFenceAlarms);
                    inOutAlarmBatch.addAll(insertCarInOutFenceAlarms);

                    //将未入库的报警记录保存入库进行数据补偿
                    if (fenceAlarmBatch.size() >= BATCH_INSERT_SIZE && CollectionUtils.isNotEmpty(fenceAlarmBatch)) {
                        carFenceAlarmMapper.batchSave(fenceAlarmBatch);
                        log.info("批量插入围栏报警记录: {} 条", fenceAlarmBatch.size());
                        fenceAlarmBatch.clear();
                    }

                    if (inOutAlarmBatch.size() >= BATCH_INSERT_SIZE && CollectionUtils.isNotEmpty(inOutAlarmBatch)) {
                        carInOutFenceAlarmMapper.batchSave(inOutAlarmBatch);
                        log.info("批量插入进出围栏报警记录: {} 条", inOutAlarmBatch.size());
                        inOutAlarmBatch.clear();
                    }
                }, executorService);
                futureList.add(executor);
            }
            catch (Exception e) {
                log.error("围栏报警数据补偿失败，企业ID: {}, 围栏类型: {}, 错误信息: {}", entId, fenceType, e.getMessage(), e);
            }
        }

        // 等待所有异步任务完成
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

        // 处理剩余的记录
        if (CollectionUtils.isNotEmpty(fenceAlarmBatch)) {
            carFenceAlarmMapper.batchSave(fenceAlarmBatch);
            log.info("批量插入剩余围栏报警记录: {} 条", fenceAlarmBatch.size());
        }

        if (CollectionUtils.isNotEmpty(inOutAlarmBatch)) {
            carInOutFenceAlarmMapper.batchSave(inOutAlarmBatch);
            log.info("批量插入剩余进出围栏报警记录: {} 条", inOutAlarmBatch.size());
        }
    }

    private List<BoundCarFenceAlarm> getBatchBoundCarFenceAlarms (List<Long> fenceIds, String startTime, String endTime) {

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        List<BoundCarFenceAlarm> carFenceAlarmVos = new ArrayList<>();
        for (List<Long> splitFenceIds : CollUtil.split(fenceIds, BATCH_QUERY_SIZE)) {
            queryParams.put("carFenceIds", splitFenceIds);
            carFenceAlarmVos.addAll(carFenceAlarmMapper.getBatchBoundCarFenceAlarms(queryParams));
        }
        return carFenceAlarmVos;
    }

    private List<BoundCarInOutFenceAlarm> getBatchCarInOutFenceAlarms(List<Long> fenceIds, String startTime, String endTime) {

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        List<BoundCarInOutFenceAlarm>  carInOutFenceAlarmList= new ArrayList<>();
        for (List<Long> splitFenceIds : CollUtil.split(fenceIds, BATCH_QUERY_SIZE)) {
            queryParams.put("carFenceIds", splitFenceIds);
            carInOutFenceAlarmList.addAll(carInOutFenceAlarmMapper.getBatchCarInOutFenceAlarms(queryParams));
        }
        return carInOutFenceAlarmList;
    }

    private List<CarInOutFenceAlarm> preGenerateInOutFenceAlarm (List<BoundCarInOutFenceAlarm> boundCarInOutFenceAlarms,
            RemoteEnterpriseEmployeeResDto remoteEnterpriseEmployeeResDto) {

        return boundCarInOutFenceAlarms.stream().map(item -> {
            CarInOutFenceAlarm carInOutFenceAlarm = new CarInOutFenceAlarm();
            carInOutFenceAlarm.setFkIdType(FkIdType.fromUserType(UserConstant.USER_TYPE_SAAS));
            carInOutFenceAlarm.setFkId(remoteEnterpriseEmployeeResDto.getEmployeeId());
            carInOutFenceAlarm.setCarFenceId(item.getCarFenceId());
            carInOutFenceAlarm.setImei(item.getImei());
            carInOutFenceAlarm.setInTime(item.getInTime());
            carInOutFenceAlarm.setOutTime(item.getOutTime());
            carInOutFenceAlarm.setDuration(item.getDuration());
            return carInOutFenceAlarm;
        }).collect(Collectors.toList());
    }

    /**
     * @param boundCarFenceAlarms 已经入库的数据
     * @param carFenceAlarms      单设备预组装的围栏报警记录
     */
    private List<CarFenceAlarm> dataComparisonElimination (List<BoundCarFenceAlarm> boundCarFenceAlarms, List<CarFenceAlarm> carFenceAlarms) {

        Set<String> boundCarFenceAlarmKeys = boundCarFenceAlarms.stream().map(BoundCarFenceAlarm::getUniqueKey).collect(Collectors.toSet());

        //筛选出未入库的报警记录
        return carFenceAlarms.stream()
                .filter(item -> !boundCarFenceAlarmKeys.contains(item.getUniqueKey()))
                .collect(Collectors.toList());
    }

    /**
     * 封装的围栏进出报警记录与剔除剩余的报警记录比较，筛选出未入库的报警记录
     * @param boundCarInOutFenceAlarms 已经入库的数据
     * @param carInOutFenceAlarms      单设备预组装的围栏进出报警记录
     * @return 未入库的报警记录
     */
    private List<CarInOutFenceAlarm> inOutFenceAlarmDataComparisonElimination (List<BoundCarInOutFenceAlarm> boundCarInOutFenceAlarms,
            List<CarInOutFenceAlarm> carInOutFenceAlarms) {

        Set<String> boundCarInOutFenceAlarmKeys = boundCarInOutFenceAlarms.stream()
                .map(BoundCarInOutFenceAlarm::getUniqueKey).collect(Collectors.toSet());

        //筛选出未入库的报警记录
        return carInOutFenceAlarms
                .stream()
                .filter(item -> ! boundCarInOutFenceAlarmKeys.contains(item.getUniqueKey()))
                .collect(Collectors.toList());
    }

    /**
     * 单设备报警记录封装成围栏用户报警记录
     */
    private List<CarFenceAlarm> preGenerateFenceAlarm (List<BoundCarFenceAlarm> singleCarFenceAlarms, RemoteEnterpriseEmployeeResDto user ) {

        return singleCarFenceAlarms.stream().map(item -> {
            CarFenceAlarm carFenceAlarm = new CarFenceAlarm();
            carFenceAlarm.setFkIdType(FkIdType.fromUserType(UserConstant.USER_TYPE_SAAS));
            carFenceAlarm.setFkId(user.getEmployeeId());
            carFenceAlarm.setCarFenceId(item.getCarFenceId());

            carFenceAlarm.setAlarmType(item.getAlarmType());
            carFenceAlarm.setImei(item.getImei());
            carFenceAlarm.setAlarmTime(item.getAlarmTime());
            carFenceAlarm.setPointDt(item.getPointDt());
            carFenceAlarm.setLon(item.getLon());
            carFenceAlarm.setLat(item.getLat());
            return carFenceAlarm;
        }).collect(Collectors.toList());
    }

    private List<BoundCarFenceAlarm> getBoundCarFenceAlarms (Long fenceId, String startTime, String endTime) {

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("carFenceId", fenceId);
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        return carFenceAlarmMapper.getBoundCarFenceAlarms(queryParams);
    }

    private List<BoundCarInOutFenceAlarm> getCarInOutFenceAlarms (Long fenceId, String startTime, String endTime) {

        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("carFenceId", fenceId);
        queryParams.put("startTime", startTime);
        queryParams.put("endTime", endTime);
        return carInOutFenceAlarmMapper.getCarInOutFenceAlarms(queryParams);
    }

    private Map<Long, List<CarFenceBound>> getFenceBoundCarsByCarFenceIds (List<Long> fenceIds) {
        Map<Long, List<CarFenceBound>> fenceBoundCarMap = new HashMap<>();
        for (List<Long> splitIds : CollUtil.split(fenceIds, 2000)) {
            Map<Long, List<CarFenceBound>> collect = carFenceService
                    .getFenceBoundCarsByFenceIds(splitIds)
                    .stream()
                    .collect(Collectors.groupingBy(CarFenceBound::getCarFenceId));
            fenceBoundCarMap.putAll(collect);
        }
        return fenceBoundCarMap;
    }


}
