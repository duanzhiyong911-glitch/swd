package com.swd.ljdw.general.controller.api;

import com.google.api.client.util.Lists;
import com.swd.ljdw.api.feign.alarm.*;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.feign.general.RemoteApiService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.feign.multimedia.RemoteVideoUploadService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.alarm.api.*;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlReqDto;
import com.swd.ljdw.api.pojo.device.api.*;
import com.swd.ljdw.api.pojo.general.RemoteVideoFormatCallBackDto;
import com.swd.ljdw.api.pojo.location.api.RemoteZiSonCarDTO;
import com.swd.ljdw.api.pojo.user.api.User;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.WebMapType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.convertor.CarFenceConvertor;
import com.swd.ljdw.general.entity.api.EErrorType;
import com.swd.ljdw.general.entity.api.ResponseVo;
import com.swd.ljdw.general.entity.api.ZiSonCarDTO;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaDto;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaVo;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.service.AuthService;
import com.swd.ljdw.general.service.CarAreaService;
import com.swd.ljdw.general.service.impl.TaobaoApiJobHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @Description 对外api（产品说，这次开放的接口不统一归列到openApiController那）
 * 新对接的第三方：哈高,金域医学,武汉理工光科,S711L
 * @Author ZCone
 * @Since 2022/5/23 17:20
 */
@Api(tags = "对外api")
@RestController
@RequestMapping("/api")
@Slf4j
public class ApiController extends AbstractController implements RemoteApiService {

    @Autowired
    private RemoteCarService carService;
    @Autowired
    private RemotePositionService remotePositionService;
    @Autowired
    private RemoteCarAlarmService remoteCarAlarmService;
    @Autowired
    private RemoteCarAlarmSwitchService remoteCarAlarmSwitchService;
    @Autowired
    private RemoteMachineAlarmService remoteMachineAlarmService;
    @Autowired
    private RemoteVideoUploadService remoteVideoUploadService;
    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Autowired
    private CarAreaService carAreaService;
    @Autowired
    private TaobaoApiJobHandler taobaoApiJobHandler;
    @Autowired
    private CarService apiCarService;
    @Autowired
    private RemoteRemoteControlService remoteRemoteControlService;


    @Value("${ziSon.userId:12050}")
    private Long ziSonUserId;
    @Value("${hagao.userId}")
    private Long hagaoUserId;

    @Value("${S711L.userId:11424}")
    private Long S711LUserId;

    /** 最大查询数量 */
    private static final Integer MAX_QUERY_COUNT = 1000;
    private static final Integer SELECT_CONTROL_TYPE = 0;

    /* 根据车辆IMEI号查询 */
    @ApiOperation("根据imei号查询车辆信息（废弃）,请使用getByCarIdNew查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "imei", value = "车辆imei号", required = true)
    })
    @RequestMapping(value = "/car/getByImei", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<com.swd.ljdw.general.entity.dto.mid.CarDto> getByImei(String token, String imei) {
        TokenUser user = getTokenUser();
        Assert.hasLength(imei,
                ErrorTranslateCode.IMEI_IS_NULL.getTransCode(),
                ErrorTranslateCode.IMEI_IS_NULL.getErrorCode(),
                ErrorTranslateCode.IMEI_IS_NULL.getErrorDesc(),
                null
        );
        List<String> imeis = Lists.newArrayList();
        imeis.add(imei);
        List<com.swd.ljdw.general.entity.dto.mid.CarDto> cars = apiCarService.getByImeis(imeis);
        if (CollectionUtils.isEmpty(cars)) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
        com.swd.ljdw.general.entity.dto.mid.CarDto car = cars.get(0);
        car.setUserId(user.getUserId());
        car.setUserType(user.getUserType());
        car = apiCarService.fillCarInfo(car);
        com.swd.ljdw.api.pojo.device.CarStatusDto carStatus = new CarStatusDto();
        try {
            carStatus = apiCarService.getCarStatusByImei(car.getImei(), MapConstant.MAP_ORI);
        } catch (Exception e) {
            log.warn("查询车辆状态异常，imei={},exception={}", imei, e.getMessage());
        }
        car.setCarStatus(carStatus);
        return JsonResponseUtil.succ(car);
    }

    /**
     * 武汉理工光科-批量获取车辆信息
     */
    @ApiOperation("武汉理工光科-批量获取车辆信息")
    @ApiImplicitParam(name = "carInfoApiVo", value = "车辆信息api实体")
    @PostMapping("/car/findByCarNo")
    public ResponseVo findByImeis(@RequestBody RemoteCarInfoApiVo carInfoApiVo) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(carInfoApiVo,
                ErrorTranslateCode.PARAMETER_IS_NULL.getTransCode(),
                ErrorTranslateCode.PARAMETER_IS_NULL.getErrorCode(),
                ErrorTranslateCode.PARAMETER_IS_NULL.getErrorDesc(),
                null
        );
        if (CollectionUtils.isEmpty(carInfoApiVo.getCarNos())){
            Assert.notNull(carInfoApiVo,
                    ErrorTranslateCode.CARNOS_IS_NULL.getTransCode(),
                    ErrorTranslateCode.CARNOS_IS_NULL.getErrorCode(),
                    ErrorTranslateCode.CARNOS_IS_NULL.getErrorDesc(),
                    null
            );
        }
        if (carInfoApiVo.getCarNos().size() > 1000) {
            throw new BaseException(ErrorTranslateCode.CARNOS_GREATER_THAN_EXIST);
        }
        if (carInfoApiVo.getMapType() == null) {
            carInfoApiVo.setMapType(WebMapType.BAIDU.getCode());
        }
        carInfoApiVo.setUserId(tokenUser.getEntId());
        Map<String, List<RemoteCarInfoApi>> list=carService.findByCarNo(carInfoApiVo);
        return ResponseVo.success(list);
    }


    /**
     * 长沙智尚对外api-统计总里程+今日里程
     */
    @ApiOperation(value = "统计总里程+今日里程")
    @ApiImplicitParam(name = "ziSonCarDTO", value = "长沙智尚车辆信息DTO")
    @PostMapping("/zison/calcTotalMileages")
    public ResponseVo calcTotalMileages(@RequestBody ZiSonCarDTO ziSonCarDTO){
        TokenUser tokenUser = getTokenUser();
        // 校验是否是定制用户
        if (!Objects.equals(tokenUser.getUserId(), ziSonUserId)) {
            return ResponseVo.fail(
                    ErrorTranslateCode.INSUFFICIENT_PERMISSIONS.getErrorCode(),
                    ErrorTranslateCode.INSUFFICIENT_PERMISSIONS.getErrorDesc(),
                    null
            );
        }
        if (org.springframework.util.CollectionUtils.isEmpty(ziSonCarDTO.getImeis())) {
            return ResponseVo.fail(
                    ErrorTranslateCode.CARID_OR_IMEI_IS_NOT_NULL.getErrorCode(),
                    ErrorTranslateCode.CARID_OR_IMEI_IS_NOT_NULL.getErrorDesc(),
                    null
            );
        }
        RemoteZiSonCarDTO remoteZiSonCarDTO = new RemoteZiSonCarDTO();
        remoteZiSonCarDTO.setImeis(ziSonCarDTO.getImeis());
        remoteZiSonCarDTO.setUserId(tokenUser.getUserId());
        remoteZiSonCarDTO.setUserType(tokenUser.getUserType());
        remoteZiSonCarDTO.setTimeZoneSecond(tokenUser.getTimeZone());
        return ResponseVo.success(remotePositionService.getMileageStaByZiSon(remoteZiSonCarDTO));
    }

    /**
     * 哈高-添加或更新
     * @param dto 入参
     * @return jsonResult
     */
    @ApiOperation(value = "哈高-添加或更新")
    @ApiImplicitParam(name = "dto", value = "哈高入参")
    @PostMapping("/hagao/addOrUpdate")
    public ResponseVo addOrUpdate(@RequestBody HaGaoCarAreaDto dto) {
        TokenUser tokenUser = getTokenUser();
        // 校验是否是哈高用户
        List<Long> allChildId = enterpriseService.queryChildrenIdListByEntIdAndSelf(hagaoUserId, true, true).getData();
        if (!allChildId.contains(tokenUser.getEntId())) {
            return ResponseVo.fail(EErrorType.INSUFFICIENT_PERMISSIONS);
        }
        carAreaService.addOrUpdate(dto);
        return ResponseVo.success();
    }

    /**
     * 哈高-获取设备清理面积
     * @param dto 入参
     * @return jsonResult
     */
    @ApiOperation(value = "哈高-获取设备清理面积")
    @ApiImplicitParam(name = "dto", value = "哈高入参")
    @PostMapping("/hagao/getMachineArea")
    public ResponseVo getMachineArea(@RequestBody HaGaoCarAreaDto dto) {
        TokenUser tokenUser = getTokenUser();
        // 校验是否是哈高用户
        List<Long> allChildId = enterpriseService.queryChildrenIdListByEntIdAndSelf(hagaoUserId, true, true).getData();
        if (!allChildId.contains(tokenUser.getEntId())) {
            return ResponseVo.fail(EErrorType.INSUFFICIENT_PERMISSIONS);
        }
        HaGaoCarAreaVo vo = carAreaService.getMachineArea(dto);
        return ResponseVo.success(vo);
    }

    @GetMapping("/taobaoApi")
    @ApiOperation(value = "淘宝api")
    @Override
    public JsonResult<Void> pushTaoBaoPositionMsg() {
        taobaoApiJobHandler.pushTaoBaoPositionMsg();
        return JsonResponseUtil.succ();
    }


    /**
     * S711L对外api-获取车辆里程
     */
    @ApiOperation(value = "获取车辆里程")
    @ApiImplicitParam(name = "mileageDto", value = "S711L对外api-入参")
    @PostMapping("/car/getCarMileages")
    public ResponseVo getCarMileages(@RequestBody RemoteS711LMileageDto mileageDto) {
        TokenUser tokenUser = getTokenUser();
        // 校验是否是定制用户
        if (!Objects.equals(tokenUser.getUserId(), S711LUserId)) {
            return ResponseVo.fail(EErrorType.INSUFFICIENT_PERMISSIONS);
        }
        List<Long> carIds = mileageDto.getCarIds();
        List<String> imeis = mileageDto.getImeis();
        if (CollectionUtils.isEmpty(carIds) && CollectionUtils.isEmpty(imeis)) {
            return ResponseVo.fail(
                    ErrorTranslateCode.CARID_OR_IMEI_IS_NOT_NULL.getErrorCode(),
                    ErrorTranslateCode.CARID_OR_IMEI_IS_NOT_NULL.getErrorDesc(),
                    null
            );
        }
        if (!CollectionUtils.isEmpty(carIds) && carIds.size() > MAX_QUERY_COUNT) {
            return ResponseVo.fail(
                    ErrorTranslateCode.QUERY_IS_LIMITED_1000.getErrorCode(),
                    ErrorTranslateCode.QUERY_IS_LIMITED_1000.getErrorDesc(),
                    null
            );
        }
        if (!CollectionUtils.isEmpty(imeis) && imeis.size() > MAX_QUERY_COUNT) {
            return ResponseVo.fail(
                    ErrorTranslateCode.QUERY_IS_LIMITED_1000.getErrorCode(),
                    ErrorTranslateCode.QUERY_IS_LIMITED_1000.getErrorDesc(),
                    null
            );
        }
        JsonResult<List<RemoteS711LMileageVo>> jsonResult = carService.getS711LCarMileages(mileageDto);
        return new ResponseVo(jsonResult.getRet(), jsonResult.getCode(), jsonResult.getMsg(), jsonResult.getData());
    }

    /**
     * S711L对外api-获取断电/拆机报警记录
     */
    @ApiOperation(value = "获取断电/拆机报警记录")
    @ApiImplicitParam(name = "alarmDto",value = "S711L对外api-入参")
    @PostMapping("/car/getCarAlarmRecord")
    public ResponseVo getCarAlarmRecord(@RequestBody RemoteS711LAlarmDto alarmDto) {
        TokenUser tokenUser = getTokenUser();
        // 校验是否是定制用户
        if (!S711LUserId.equals(tokenUser.getUserId())) {
            return ResponseVo.fail(EErrorType.INSUFFICIENT_PERMISSIONS);
        }
        if (alarmDto.getCarId() == null && alarmDto.getImei() == null) {
            return ResponseVo.fail(EErrorType.CARID_OR_IMEI_IS_NOT_NULL);
        }
        alarmDto.setTokenUser(tokenUser);
        JsonResult<List<RemoteS711LAlarmVo>> jsonResult = remoteCarAlarmService.getCarAlarmRecord(alarmDto);
        return new ResponseVo(jsonResult.getRet(), jsonResult.getCode(), jsonResult.getMsg(), jsonResult.getData(), jsonResult.getTotal(), alarmDto.getPageIndex(), alarmDto.getPageSize());
    }


    /**
     * S722L对外API，获取车辆定位信息、vin码、电量
     * @return
     */
    @ApiOperation("S722L对外API，获取车辆定位信息、vin码、电量")
    @ApiImplicitParam(name = "s722LCarDTO", value = "s722LCarDTO")
    @PostMapping("/car/getCarInfo")
    public ResponseVo getCarInfo(@RequestBody RemoteS722LCarDTO remoteS722LCarDTO) {
        List<String> imeis = remoteS722LCarDTO.getImeis();
        if (CollectionUtils.isEmpty(imeis)) {
            return ResponseVo.fail(EErrorType.CARID_OR_IMEI_IS_NOT_NULL);
        }
        if (!CollectionUtils.isEmpty(imeis) && imeis.size() > MAX_QUERY_COUNT) {
            return ResponseVo.fail(
                    ErrorTranslateCode.QUERY_IS_LIMITED_1000.getErrorCode(),
                    ErrorTranslateCode.QUERY_IS_LIMITED_1000.getErrorDesc(),
                    null
            );
        }

        JsonResult<List<RemoteS722LCarInfoVO>> jsonResult = carService.getS722LCarInfo(remoteS722LCarDTO);
        return new ResponseVo(jsonResult.getRet(), jsonResult.getCode(), jsonResult.getMsg(), jsonResult.getData());
    }


    @ApiOperation("获取车辆基本信息(单纯的车辆基本信息，不包含状态)")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/car/info")
    public JsonResult<CarDto> queryCarInfo(@RequestParam("carId") Long carId) {
        TokenUser user = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        //权限判断
        if (!authService.checkDeviceAuth(user, carId)){
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
        return carService.getByCarIdApi(carId);
    }

    /* 根据车辆IMEI号查询 */
//    @ApiOperation("根据imei号查询车辆信息（废弃）,请使用getByCarIdNew查询")
//    @ApiImplicitParam(name = "imei", value = "车辆imei号", required = true)
//    @RequestMapping(value = "/car/getByImei", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult<CarDto> getByImei(String imei) {
//        TokenUser user = getTokenUser();
//        Assert.hasLength(imei, DetailedErrorType.PARAM_IS_NULL, user.getLang());
//        return carService.getByImeiApi(imei, user);
//    }

    /* 修改车辆信息 */
    @ApiOperation("修改车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "car", value = "车辆"),
            @ApiImplicitParam(name = "overSpeedSwitch", value = "超速告警开关"),
            @ApiImplicitParam(name = "overSpeedValue", value = "超速告警值"),
            @ApiImplicitParam(name = "carAlarmSwitchesStr", value = "车辆预警文本")
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/car/update", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> update(String token, CarDto car, Boolean overSpeedSwitch, Double overSpeedValue, String carAlarmSwitchesStr) {
        TokenUser user = getTokenUser();
        /* 校验 */
        Assert.notNull(car.getCarId(), DetailedErrorType.PARAM_IS_NULL, user.getLang());
        // 邮箱校验
        if (StringUtils.isNotBlank(car.getEmail())) {
            if (!ValidatorUtils.isEmail(car.getEmail())) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
        }
        // APP端的车辆信息修改不涉及告警开关
        if (overSpeedSwitch != null && overSpeedValue != null) {
            if (overSpeedValue.compareTo(0.0) <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }

        /** 权限判断 */
        if (!authService.checkDeviceAuth(user, car.getCarId())){
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
        JsonResult<RemoteCarResDto> carJsonResult = carService.getByCarIdServiceTime(car.getCarId());
        if (carJsonResult.getData() == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        car.setUser(user);
        JsonResult<Void> jsonResult = carService.updateApi(car);
        if (JsonResponseUtil.isFail(jsonResult.getRet())) {
            return jsonResult;
        }
        return remoteCarAlarmSwitchService.editApi(car.getCarId(), overSpeedSwitch, overSpeedValue, carAlarmSwitchesStr);
    }

    /* 根据用户查询 */
    @ApiOperation("查询用户告警")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "focus", value = "是否关注（默认为false）", required = false, dataType = "Boolean"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型id（多个逗号分隔）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "请求页数（默认第一页）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "每页显示数量（默认20）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/carAlarm/getNotReadByUserPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadByUserPage(Integer mapType, Boolean focus, String alarmTypes, Integer rowCount, Integer pageNO) {

        TokenUser user = getTokenUser();

        GetNotReadByUserPageDto getNotReadByUserPageDto = new GetNotReadByUserPageDto(mapType, focus, alarmTypes, user);
        getNotReadByUserPageDto.setPageIndex(pageNO);
        getNotReadByUserPageDto.setPageSize(rowCount);
        return remoteCarAlarmService.getNotReadByUserPageApi(getNotReadByUserPageDto);
    }

    /* 根据车辆id查询 */
    @ApiOperation("查询车辆Id查询告警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "用户id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = false, dataType = "Integer"),
    })
    @RequestMapping(value = "/carAlarm/getNotReadByUserCarId", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadByUserCarId(Long carId, Integer mapType) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        TokenUser user = getTokenUser();
        return remoteCarAlarmService.getNotReadByUserCarIdApi(user, carId, mapType);
    }

    /* 按车辆统计 */
    @ApiOperation("报警总览(按设备分组统计)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "目标代理商id(不填当前用户）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "startTime", value = "开始时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "endTime", value = "结束时间(UTC时间)", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "请求页数（默认第一页）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "每页显示数量（默认20）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "groupId", value = "组id 默认是 0", required = false, dataType = "Long")
    })
    @RequestMapping(value = "/alarmSta/queryGroupByCar", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<AlarmGroupByCar>> queryGroupByCar(Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO, Long groupId) {
        TokenUser user = getTokenUser();
        QueryGroupByCarApiDto queryGroupByCarApiDto = new QueryGroupByCarApiDto(userId, groupId, user);
        queryGroupByCarApiDto.setPageIndex(pageNO);
        queryGroupByCarApiDto.setPageSize(rowCount);
        queryGroupByCarApiDto.setStartTime(startTime);
        queryGroupByCarApiDto.setEndTime(endTime);

        return remoteMachineAlarmService.queryGroupByCarApi(queryGroupByCarApiDto);
    }

    /* 查询详细 */
    @ApiOperation("报警详单")
    @ApiImplicitParam(name = "carAlarmDTO", value = "车辆警告DTO")
    @RequestMapping(value = "/alarmSta/queryDetail", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<MachineAlarm>> queryDetail(CarAlarmDTO carAlarmDTO) {
        carAlarmDTO.setUser(getTokenUser());
        return remoteMachineAlarmService.queryDetailApi(carAlarmDTO);
    }

    /* 登录 */
    @ApiOperation(value = "登录", notes = "用户登录的接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "登录名", dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "password", value = "登录密码", dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "timeZoneSecond", value = "相对UTC时间毫秒数(默认东八区8x3600)", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "lang", value = "国家语言代码(默认简体中文)", dataType = "String", dataTypeClass = String.class, paramType = "query")
    })
    @RequestMapping(value = "/user/login", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult<User> login(String name, String password, Integer timeZoneSecond, String lang, HttpServletRequest request) {
        /* 校验 */
        Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(password, DetailedErrorType.PARAM_IS_NULL);

        /** 时区秒数,相对于UTC时间 */
        if (timeZoneSecond == null) {
            timeZoneSecond = 8 * 3600;
        }
        /** 语言，默认简体中文 */
        if (lang == null) {
            lang = "cn";
        }
        /** 登录日志 */
        String ip = CommonUtil.getIpAddr(request);
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            userAgent = "";
        }
        /** 区分pc端和app端登录 */
        String clientType = request.getHeader("clientType");
        if (clientType == null) {
            clientType = "";
        }

        return remoteUserService.loginApi(name, password, timeZoneSecond, lang, ip, userAgent, clientType);
    }
    
    @PutMapping("/download/liveStream/callback")
    @Deprecated
    public JsonResult<Void> callback(@RequestBody RemoteVideoFormatCallBackDto videoFormatCallBackDto) {
        log.info("流媒体回调进入general-service: {}", videoFormatCallBackDto);
        remoteVideoUploadService.callback(videoFormatCallBackDto);
        return JsonResponseUtil.succ();
    }
    
    @GetMapping("/testGeneral/testPath")
    public void testPath(HttpServletRequest request) {
        log.info("testPath = {}", request.getRequestURI());
    }

    /**
     * 对外api-查询指令结果
     */
    @ApiOperation(value = "查询控制结果", notes = "根据序列号和控制类型查询控制结果")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户Token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "serNO", value = "设备序列号", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "controlType", value = "控制类型", required = true, dataType = "int", paramType = "query")
    })
    @RequestMapping(value = "remoteControl/getRes", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteRemoteControlReqDto> getRes(String token, String serNO, Integer controlType) {
        Assert.hasLength(serNO, DetailedErrorType.PARAM_IS_NULL);
        JsonResult<RemoteRemoteControlReqDto> result = remoteRemoteControlService.getRes(serNO, controlType);
        RemoteRemoteControlReqDto remoteControl = result.getData();
        if (remoteControl != null && controlType != null && !SELECT_CONTROL_TYPE.equals(controlType)) {
            remoteControl.setParamValue(null);
        }
        return JsonResponseUtil.succ(remoteControl);
    }
}
