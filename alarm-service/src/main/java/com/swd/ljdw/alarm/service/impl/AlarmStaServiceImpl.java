package com.swd.ljdw.alarm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.constant.AttachmentConstant;
import com.swd.ljdw.alarm.convertor.MachineAlarmConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.Coordinate;
import com.swd.ljdw.alarm.entity.dto.req.*;
import com.swd.ljdw.alarm.entity.dto.res.CarRouteAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.dto.res.GetCountByCarIdResDto;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.*;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.AlarmTypeTranslate;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlarmStaServiceImpl implements AlarmStaService {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserService userService;

    @Autowired
    private PathPlanService pathPlanService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RemoteCarFunctionService carFunctionService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;

    @Autowired
    private MachineAlarmService machineAlarmService;

    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private CarPathPlanAlarmSwitchService carPathPlanAlarmSwitchService;

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private MultimediaService multimediaService;

    @Autowired
    private MileageConvertService mileageConvertService;

    @Autowired
    private UserCustomeService userCustomeService;

    @Override
    public IPage<MachineAlarmVo> queryDetail(CarAlarmDTO carAlarmDTO, TokenUser user) {
        String startTime = carAlarmDTO.getStartTime();
        String endTime = carAlarmDTO.getEndTime();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        Integer mapType = carAlarmDTO.getMapType();
        mapType = Objects.isNull(mapType)?MapConstant.MAP_BAIDU:mapType;
        Integer pageSize = carAlarmDTO.getPageSize();
        Integer pageIndex = carAlarmDTO.getPageIndex();
        pageSize = Objects.isNull(pageSize)?20:pageSize;
        pageIndex = Objects.isNull(pageIndex)?1:pageIndex;
        Long carId = carAlarmDTO.getCarId();
        /** 判断是否单车用户 */
        if (UserConstant.USER_TYPE_CAR == user.getUserType()) {
            carId = user.getUserId();
        } else {
            Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        }
        /*获取车辆所属用户*/
        CarVo car = deviceService.getByCarId(carId);
        Optional.ofNullable(car).orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        if(StringUtils.isNotEmpty(user.getUserName())){
            car.setUserName(user.getUserName());
        }
//        UserVo userVo = userService.getByUserId(car.getUserId());
//        if (userVo != null) {
//            car.setUserName(user.getUserName());
//        }
        String alarmTypes = carAlarmDTO.getAlarmTypes();
        List<Integer> alarmTypesArray = Lists.newArrayList();
        if (alarmTypes != null) {
            alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        }
        for (Integer alarm : alarmTypesArray){
            if (alarm.equals(AlarmTypeEnum.ALARM_10.getAlarmType())){
                alarmTypesArray.add(AlarmTypeEnum.ALARM_11.getAlarmType());
                alarmTypesArray.add(AlarmTypeEnum.ALARM_31.getAlarmType());
                break;
            }
        }
        /**权限判断*/
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        IPage<MachineAlarm> machineAlarmPage = machineAlarmService.queryDetailPage(carId, alarmTypesArray, startTime, endTime, pageSize, pageIndex);
        IPage<MachineAlarmVo> machineAlarmVoPage = machineAlarmPage.convert(MachineAlarmConvertor.INSTANCE::toVo);
        List<MachineAlarmVo> machineAlarms = machineAlarmVoPage.getRecords();
        /**校验经纬度*/
        for (MachineAlarmVo machineAlarm : machineAlarms) {
            // 获取路线名称
            if (AlarmTypeConstant.alarmThePath.contains(machineAlarm.getAlarmType()) && StringUtil.isNotBlank(machineAlarm.getRemark())) {
                String pathName = pathPlanService.getPathName(Long.valueOf(machineAlarm.getRemark()));
                machineAlarm.setRemark(pathName);
            }
            if (machineAlarm.getLat() != null && machineAlarm.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(machineAlarm.getLat(), machineAlarm.getLon(), mapType);
                machineAlarm.setLatc(coor.getLatc());
                machineAlarm.setLonc(coor.getLonc());
                machineAlarm.setUserName(car.getUserName());
            }
            //有附件的报警则查询相关附件
            if(machineAlarm.getAttachmentBatchId() != null){
                List<AttachmentVo> byAttachBatchId = multimediaService.getByAttachBatchId(machineAlarm.getAttachmentBatchId());
                if(!Objects.isNull(byAttachBatchId)){
                    for (int i = 0; i < byAttachBatchId.size(); i++) {
                        AttachmentVo attachmentVo = byAttachBatchId.get(i);
                        //文件名称为.bin结尾
                        boolean binFlag = StringUtil.isNotEmpty(attachmentVo.getPictureName()) && attachmentVo.getPictureName().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN);
                        boolean binUrlFlag = StringUtil.isNotEmpty(attachmentVo.getUrl()) && attachmentVo.getUrl().toLowerCase().endsWith(AttachmentConstant.FORMAT_BIN);
                        boolean urlFlag = StringUtil.isEmpty(attachmentVo.getUrl());
                        //过滤bin文件和url为空的文件
                        if(binFlag || binUrlFlag || urlFlag){
                            byAttachBatchId.remove(i);
                            i--;
                        }
                    }
                    //视频文件排前面
                    byAttachBatchId.sort((a1, a2) -> {
                        String url1 = a1.getUrl();
                        String url2 = a2.getUrl();
                        if (StringUtil.isEmpty(url1) || StringUtil.isEmpty(url2)) {
                            return 1;
                        }
                        String suffix1 = url1.substring(url1.lastIndexOf(".") + 1);
                        String suffix2 = url2.substring(url2.lastIndexOf(".") + 1);
                        if (suffix1.equals(suffix2)) {
                            return 0;
                        } else if ("mp4".equals(suffix1)) {
                            return -1;
                        } else {
                            return 1;
                        }
                    });
                    machineAlarm.setAttachmentList(byAttachBatchId);
                }
            }
        }
        return machineAlarmVoPage;
    }

    @Override
    public IPage<CarRouteAlarmVo> routeDetail(CarPathPlanAlarmDTO reqDto, TokenUser user) {
        String startTime = reqDto.getStartTime();
        String endTime = reqDto.getEndTime();
        Assert.hasLength(startTime, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(endTime, DetailedErrorType.PARAM_IS_NULL);
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        Integer alarmType = reqDto.getAlarmType();
        List<Integer> alarmTypesArray = new ArrayList<>();
        // 添加默认的告警类型
        if(alarmType == null){
            alarmTypesArray.add(AlarmTypeTranslate.PATH_PLANNING_DEVIATION_ALARM.getType());
            alarmTypesArray.add(AlarmTypeTranslate.PATH_PLANNING_OVERSPEED_ALARM.getType());
        }else if(!AlarmTypeTranslate.PATH_PLANNING_DEVIATION_ALARM.getType().equals(alarmType)
                && !AlarmTypeTranslate.PATH_PLANNING_OVERSPEED_ALARM.getType().equals(alarmType)){
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }else {
            alarmTypesArray.add(alarmType);
        }
        Integer mapType = reqDto.getMapType();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        Long carId = reqDto.getCarId();
        if(carId != null){
            authService.checkDeviceAuth(user,carId);
            // 版本检查
            if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_ROUTE_ALARM_STATISTICS)) {
                InformationCard informationCard = enterpriseService.getServiceInformation(
                        user.getEntId(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                        ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
                ).getData();
                throw new BaseException("10070", "40005", "版本管控", informationCard);
            }
        }
        // 根据carId和pathPlanId确定告警路线的carId
        CarPathPlanAlarmSwitchQueryDto queryDto = new CarPathPlanAlarmSwitchQueryDto();
        queryDto.setCarId(carId);
        queryDto.setPathPlanId(reqDto.getPathPlanId());
        queryDto.setPageIndex(1);
        queryDto.setPageSize(Integer.MAX_VALUE);
        if (Objects.isNull(reqDto.getEntId())) {
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            queryDto.setObjectId(objectDto.getObjectId());
            queryDto.setObjectType(objectDto.getObjectType());
        } else {
            queryDto.setObjectId(reqDto.getEntId());
            queryDto.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
        }

        IPage<CarPathPlanAlarmVo> carPathPlanAlarmVoPage = carPathPlanAlarmSwitchService.queryList(queryDto);
        if(carPathPlanAlarmVoPage.getTotal() == 0){
            return carPathPlanAlarmVoPage.convert(vo -> null);
        }
        Map<Long, CarBusinessPathPlanVo> carIdMap = new HashMap<>();
        for (CarPathPlanAlarmVo item : carPathPlanAlarmVoPage.getRecords()) {
            for (CarBusinessPathPlanVo car : item.getCars()) {
                if(Objects.nonNull(car) && !carIdMap.containsKey(car.getCarId())){
                    carIdMap.put(car.getCarId(), car);
                }
            }
        }
        List<Long> carIdList = new ArrayList<>(carIdMap.keySet());
        List<MachineAlarm> machineAlarms = machineAlarmService.queryDetail(carIdList, alarmTypesArray, startTime, endTime);
        /**校验经纬度*/
        List<MachineAlarmVo> machineAlarmVos = new LinkedList<>();
        for (MachineAlarm machineAlarm : machineAlarms) {
            if (machineAlarm.getLat() != null && machineAlarm.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(machineAlarm.getLat(), machineAlarm.getLon(), mapType);
                MachineAlarmVo vo = MachineAlarmConvertor.INSTANCE.toVo(machineAlarm);
                vo.setLatc(coor.getLatc());
                vo.setLonc(coor.getLonc());
                machineAlarmVos.add(vo);
            }
        }
        List<CarRouteAlarmVo> data = convert(machineAlarmVos, carIdMap, carPathPlanAlarmVoPage.getRecords());
        Page<CarRouteAlarmVo> page = Page.of(1, Integer.MAX_VALUE);
        page.setTotal(data.size());
        if (reqDto.getPageIndex()!=null){
            data=data.stream().skip((reqDto.getPageIndex()-1)*reqDto.getPageSize()).limit(reqDto.getPageSize()).collect(Collectors.toList());
        }
        if (CollectionUtils.isNotEmpty(data)){
            List<CarVo> carVoList = deviceService.getByCarIds(carIdList);
            Map<Long/**carId*/, Long/**entId*/> carIdDeptIdMap = carVoList.stream().collect(Collectors.toMap(CarVo::getCarId, CarVo::getEntId, (deptId1, deptId2) -> deptId1));
            Map<Long, String> customNameMap = userCustomeService.getCustomeName(carIdDeptIdMap,user);
            data.forEach(record->{record.setCustomName(customNameMap.get(record.getCarId()));});
        }
        page.setRecords(data);
        return page;
    }

    @Override
    public JsonResult<AlarmDrivingStaVo> getDrivieOverView(DriveOverViewDto req){
        TokenUser user = UserContextHolder.getCurrentUser().get();
        //急转弯，急加速，急减速
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        if(!UserUtils.singleDevice(user) && req.getEntId() ==0){
            req.setEntId(user.getEntId());
        }
        String imei = req.getImei();
        if (UserUtils.singleDevice(user)){
            req.setCarId(user.getUserId());
            req.setImei(null);
        }
        if (StringUtil.isBlank(imei) && Objects.isNull(req.getCarId())) {
            return machineAlarmService.getDriveOverView(req);
        }
        CarVo car = null;
        if (StringUtil.isNotBlank(imei)){
            Boolean isImei = ImeiUtil.isImei(imei);
            //imei号搜索，不能搜到非子级或直属用户
            if (!isImei) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            car = deviceService.getBasebyImei(imei);
        } else {
            car = deviceService.getByCarId(req.getCarId());
        }
        if (car == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Long> cars = Lists.newArrayList(car.getCarId());
        
        // 版本校验
        List<RemoteValidCarVersionRespDto> invalidCars = carFunctionService.validCarVersion(
                new RemoteValidCarVersionReqDto(cars, SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_BEHAVIOR)).getData();
        if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(car.getCarId())) {
            InformationCard informationCard = enterpriseService.getServiceInformation(
                    user.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        
        return machineAlarmService.getDriveOverViewResult(cars,req.getStartTime(),req.getEndTime());

    }

    @Override
    public GetCountByCarIdResDto getCountByCarId(GetCountByCarIdReqDto resDto) {
        return machineAlarmService.getCountByCarId(resDto);
    }

    @Override
    public void getDriveStaExport(DrivingBehaviorDto req, HttpServletResponse response){
        TokenUser user = UserContextHolder.getCurrentUser().get();
        //急转弯，急加速，急减速
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        if(req.getEntId() == 0){
            req.setEntId(user.getEntId());
        }
        CarVo car = null;
        String imei = req.getImei();
        if (StringUtils.isNotBlank(imei)){
            Boolean isImei = ImeiUtil.isImei(imei);
            //imei号搜索，不能搜到非子级或直属用户
            if (!isImei) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            car = deviceService.getBasebyImei(imei);
            if (car == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }
        if (Objects.isNull(car) && Objects.nonNull(req.getCarId())){
            car = deviceService.getByCarId(req.getCarId());
            if (car == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }
        if (Objects.isNull(car)) {
            machineAlarmService.getDriveStaExport(req, user, response);
        } else {
            checkSingleCarVersion(car.getCarId(), user.getEntId());
            req.setCarIds(Lists.newArrayList(car.getCarId()));
            machineAlarmService.getDriveStaExport(req, user, response);
        }
    }

    @Override
    public JsonResult<List<AlarmDrivingStaVo>> getDriveSta(DriveOverViewDto req){
        TokenUser user = UserContextHolder.getCurrentUser().get();
        ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        ValidatorUtils.validTimeSpan(req.getStartTime(), req.getEndTime(), Boolean.TRUE, 31);
        List<AlarmDrivingStaVo> alarmDrivingStas = new ArrayList<>();
        if(!UserUtils.singleDevice(user) && req.getEntId() ==0){
            req.setEntId(user.getEntId());
        }
        CarVo car = null;
        if (UserUtils.singleDevice(user)){
            req.setCarId(user.getUserId());
            req.setImei(null);
        }
        String imei = req.getImei();
        if (StringUtils.isNotBlank(imei)){
            //imei号搜索，不能搜到非子级或直属用户
            if (!ImeiUtil.isImei(imei)) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            car = deviceService.getBasebyImei(imei);
            if (car == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        } else if (Objects.nonNull(req.getCarId())){
            car = deviceService.getByCarId(req.getCarId());
            if (car == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }
        if (Objects.isNull(car)) {
            //分页获取所有车辆的驾驶行为
            JsonResult<List<AlarmDrivingStaVo>> result = machineAlarmService.getDriveStaByPage(req);
            alarmDrivingStas.addAll(result.getData());
            return JsonResponseUtil.succ(alarmDrivingStas, result.getTotal());
        } else {
            checkSingleCarVersion(car.getCarId(), user.getEntId());
            alarmDrivingStas.addAll(machineAlarmService.getDriveSta(Lists.newArrayList(car.getCarId()), req.getStartTime(),req.getEndTime()));
            return JsonResponseUtil.succ(alarmDrivingStas, alarmDrivingStas.size());
        }
    }

    private void checkSingleCarVersion(Long carId, Long entId){
        // 版本检查
        if (!carFunctionService.checkCarVersion(carId, SaasFunctionIdConstant.SAAS_FUNCTION_DRIVING_BEHAVIOR)) {
            InformationCard informationCard = enterpriseService.getServiceInformation(entId,
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
    }

    @Override
    public IPage<CarRouteAlarmVo> routeDetailExport(CarPathPlanAlarmDTO carPathPlanAlarmDTO, TokenUser user, HttpServletResponse response) {
        //查询所有
        carPathPlanAlarmDTO.setPageIndex(null);
        IPage<CarRouteAlarmVo> pageVO = routeDetail(carPathPlanAlarmDTO, user);
        // 获取用户里程偏好，根据里程偏好获取速度单位 km/h or mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());
        String tableHeaders = excelHeaderBuilderService.routeDetailTableHeaders(user, carPathPlanAlarmDTO.getStartTime(), carPathPlanAlarmDTO.getEndTime(),speedUnit);

        List<List<String>> result = new ArrayList<>();

        List<Integer> fenceTypeEnLists = Arrays.asList(AlarmTypeTranslate.PATH_PLANNING_DEVIATION_ALARM.getTransCode(),
                AlarmTypeTranslate.PATH_PLANNING_OVERSPEED_ALARM.getTransCode());
        Map<Integer, String> translate = languageTransService.translate(AlarmTypeTranslate.TRANS_TYPE, fenceTypeEnLists, user.getLang());

        List<String> items;
        String alarmTypeTrans;
        boolean isLocal = user.getLang().toUpperCase().contains("CN");
        int xh = 1;
        for (CarRouteAlarmVo carRouteAlarmVo : pageVO.getRecords()) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(carRouteAlarmVo.getMachineName());
            items.add(carRouteAlarmVo.getCustomName());
            items.add(carRouteAlarmVo.getPathPlanName());

            alarmTypeTrans = translate.get(AlarmTypeTranslate.getTransCodeByType(carRouteAlarmVo.getAlarmType()));
            items.add(alarmTypeTrans);
            BigDecimal speed = BigDecimal.valueOf(carRouteAlarmVo.getSpeed());
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)){
                // 如果速度单位是mph则换算速度
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
            }
            items.add(speed +"");
//            items.add(carRouteAlarmVo.getSpeed()+"");
            String pointDt = DateTimeUtil.converUtC0ToLoaclTime(carRouteAlarmVo.getPointTime(), user.getTimeZone());
            items.add(pointDt);

            String location = isLocal ? PositionUtil.getLocalPositionUrl(carRouteAlarmVo.getLat(), carRouteAlarmVo.getLon()) :
                    PositionUtil.getForeignPositionUrl(carRouteAlarmVo.getLat(), carRouteAlarmVo.getLon());
            items.add(location);
            result.add(items);
        }
        if (CollectionUtils.isNotEmpty(result) && result.size() > BatchLimitConstant.MAX_COUNT_10000){
            throw new BaseException(ErrorTranslateCode.EXPORT_LIMIT_10000);
        }
        if (Objects.equals(carPathPlanAlarmDTO.getExportType(), 1)) {
            ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
        }else {
            ExportPDFUtils.exprotPDFByList(response, DateTimeUtil.getNowTimeyyyyMMdd(), tableHeaders, result, false);
        }

        ExportExcelUtils.exportExcelByList(response,tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);

        return null;
    }

    private List<CarRouteAlarmVo> convert(List<MachineAlarmVo> machineAlarms, Map<Long, CarBusinessPathPlanVo> carIdMap, List<CarPathPlanAlarmVo> carPathPlanAlarmVos){
        List<CarRouteAlarmVo> data = new ArrayList<>();

        Map<Long, CarPathPlanAlarmVo> pathPlanIdNameMap = carPathPlanAlarmVos.stream()
                .collect(Collectors.toMap(CarPathPlanAlarmVo::getId, v -> v));

        CarRouteAlarmVo alarmVo;
        CarBusinessPathPlanVo car;
        long carPathPlanAlarmId;
        for (MachineAlarmVo machineAlarm : machineAlarms) {
            if(StringUtil.isBlank(machineAlarm.getRemark())){
                continue;
            }
            carPathPlanAlarmId = Long.parseLong(machineAlarm.getRemark());
            alarmVo = MachineAlarmConvertor.INSTANCE.toCarRrouteAlarmVo(machineAlarm);

            // 过滤remark里switchId为null的线路告警
            if (Objects.isNull(pathPlanIdNameMap.get(carPathPlanAlarmId))) {
                continue;
            }
            alarmVo.setPathPlanName(pathPlanIdNameMap.get(carPathPlanAlarmId).getName());

            car = carIdMap.get(machineAlarm.getCarId());
            if(car != null){
                alarmVo.setMachineName(car.getMachineName());
                alarmVo.setUserName(car.getUserName());
            }
            alarmVo.setCarId(machineAlarm.getCarId());
            data.add(alarmVo);
        }
        return data;
    }
}
