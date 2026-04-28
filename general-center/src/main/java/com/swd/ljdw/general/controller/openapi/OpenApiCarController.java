package com.swd.ljdw.general.controller.openapi;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.google.api.client.util.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmSwitchService;
import com.swd.ljdw.api.feign.device.RemoteCarGroupService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteCarStatusService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.device.api.CarAllStatus;
import com.swd.ljdw.api.pojo.device.api.CarGroupDto;
import com.swd.ljdw.api.pojo.device.api.CarListReq;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.service.AuthService;
import com.swd.ljdw.general.service.ImageService;
import com.swd.ljdw.general.util.BeanUtil;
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

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description OpenApiCarController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api(value = "开放api车辆接口")
@RequestMapping("openapi/car")
public class OpenApiCarController extends AbstractController {

    @Autowired
    private CarService carService;
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RemoteCarAlarmSwitchService remoteCarAlarmSwitchService;
    @Autowired
    private ImageService imageService;
    @Value("${demo.userId}")
    private Long demoUserId;
    @Autowired
    private RemoteCarStatusService remoteCarStatusService;
    @Autowired
    private RemoteCarGroupService remoteCarGroupService;

    /* 根据车辆IMEI号查询 */
    @ApiOperation("根据imei号查询车辆信息（废弃）,请使用getByCarIdNew查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "imei", value = "车辆imei号", required = true)
    })
    @RequestMapping(value = "/getByImei", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarDto> getByImei(String token, String imei) {
        TokenUser user = getTokenUser();
        Assert.hasLength(imei,
                ErrorTranslateCode.IMEI_IS_NULL.getTransCode(),
                ErrorTranslateCode.IMEI_IS_NULL.getErrorCode(),
                ErrorTranslateCode.IMEI_IS_NULL.getErrorDesc(),
                null
        );
        List<String> imeis = Lists.newArrayList();
        imeis.add(imei);
        List<CarDto> cars = carService.getByImeis(imeis);
        if (CollectionUtils.isEmpty(cars)) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
        CarDto car = cars.get(0);
        if (!authService.checkDeviceAuth(user, car.getCarId())) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
        car.setUserId(user.getUserId());
        car.setUserType(user.getUserType());
        car = carService.fillCarInfo(car);
        CarStatusDto carStatus = new CarStatusDto();
        try {
            carStatus = carService.getCarStatusByImei(car.getImei(), MapConstant.MAP_ORI);
        } catch (Exception e) {
            log.warn("查询车辆状态异常，imei={},exception={}", imei, e.getMessage());
        }
        car.setCarStatus(carStatus);
        return JsonResponseUtil.succ(car);
    }

    /**
     * 设备列表-超超超多条件搜索 expireDay 默认7天
     *
     * @author: saiuna
     * @Date: 2020/11/30  9:57
     */
    @ApiOperation("设备列表-超超超多条件搜索")
    @ApiImplicitParam(name = "req", value = "车辆列表多条件搜索参数", dataType = "CarListReq", dataTypeClass = CarListReq.class)
    @PostMapping("/findComplexList")
    public JsonResult<List<CarAllStatus>> findComplexList(@RequestBody CarListReq req) {
        TokenUser user = getTokenUser();
        if (req.getSubFlage() == null) {
            req.setSubFlage(Boolean.FALSE);
        }
        if (req.getTimeType() != null) {
            ValidatorUtils.validParmsOfTime(req.getStartTime(), req.getEndTime());
        }

        if (req.getTargetUserId() != null) {
            authService.checkEntAuth(user, req.getTargetUserId());
        }
        req.setUser(user);
        return remoteCarService.getComplexListApi(req);
    }

    /* 根据车辆id查询信息和狀態 */
    @ApiOperation("根据车辆id查询信息和狀態")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆id"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getCarAndStatus", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteCarResDto> getCarAndStatus(String token, Long carId, Integer mapType, Integer userType) {
        JsonResult<RemoteCarResDto> result = remoteCarService.getCarAndStatusFeign(carId, mapType);
        Assert.notNull(result, ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        RemoteCarResDto carResDto = result.getData();
        Assert.notNull(carResDto, ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        carResDto.setUserId(carResDto.getEntId());
        carResDto.setUserName(carResDto.getUserName());
        return JsonResponseUtil.succ(carResDto);
    }


    /* 根据车辆id查询 */
    @ApiOperation("根据车辆id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆id")
    })
    @RequestMapping(value = "/getByCarId", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult getByCarId(String token, Long carId) {
        return JsonResponseUtil.succ(carService.getOpenCarByCarId(carId));
    }

    /* 根据用户id查询车辆 */
    @ApiOperation("根据用户id查询车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户Id", required = true, dataType = "Long")
    })
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getByUserId(String token, Long userId) {
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getEntId();
        }
        /** 用户间权限判断 */
        //        authService.authUserOperaCar(user.getUserType(), user.getUserId(), null, userId);
        List<CarDto> cars = carService.getByUserId(userId);
        return JsonResponseUtil.succ(cars);
    }

    @ApiOperation("根据用户id分页查询车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户id"),
            @ApiImplicitParam(name = "rowCount", value = "行数"),
            @ApiImplicitParam(name = "pageNO", value = "页码"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getByUserIdPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarDto>> getByUserIdPage(String token, Long userId,
                                                    @RequestParam(required = false,  defaultValue = "20") Integer rowCount,
                                                    @RequestParam(required = false,  defaultValue = "1") Integer pageNO,
                                                    @RequestParam(required = false,  defaultValue = "false") Boolean recursion,
                                                    @RequestParam(required = false,  defaultValue = "1") Integer mapType) {
        TokenUser user = getTokenUser();
        JsonResult<List<RemoteCarDto>> jsonResult = remoteCarService.getByUserIdPageApi(user, userId, rowCount, pageNO, recursion, mapType);
        if (Objects.isNull(jsonResult.getData())) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        JsonResult<List<CarDto>> result = JsonResponseUtil.succ();
        result.setData(BeanUtil.copyToList(jsonResult.getData(), CarDto.class));
        result.setTotal(jsonResult.getTotal());
        return result;
    }

    /* 修改车辆信息 */
    @ApiOperation("修改车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "car", value = "车辆"),
            @ApiImplicitParam(name = "overSpeedSwitch", value = "超速告警开关"),
            @ApiImplicitParam(name = "overSpeedValue", value = "超速告警值"),
            @ApiImplicitParam(name = "carAlarmSwitchesStr", value = "车辆预警文本"),
            @ApiImplicitParam(name = "imagePath", value = "车辆图片Path")
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> update(String token, com.swd.ljdw.api.pojo.device.api.CarDto car, Boolean overSpeedSwitch, Double overSpeedValue, String carAlarmSwitchesStr, String imagePath) {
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
        if (!authService.checkDeviceAuth(user, car.getCarId())) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
        JsonResult<RemoteCarResDto> carJsonResult = remoteCarService.getByCarIdServiceTime(car.getCarId());
        if (carJsonResult.getData() == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        car.setUser(user);
        JsonResult<Void> jsonResult = remoteCarService.updateApi(car);
        if (JsonResponseUtil.isFail(jsonResult.getRet())) {
            return jsonResult;
        }

        // 绑定车辆照片
        if (imagePath != null) {
            String imageId = imageService.insertImage(imagePath);
            JsonResult<Boolean> result = remoteCarService.addImageAndBoundDevice(car.getCarId(), imageId, 1);
            if (result == null || !result.getData()) {
                return JsonResponseUtil.fail(ErrorTranslateCode.ADD_IMAGE_FAILURE);
            }
        }

        return remoteCarAlarmSwitchService.editApi(car.getCarId(), overSpeedSwitch, overSpeedValue, carAlarmSwitchesStr);
    }

    @ApiOperation("设备列表-超超超多条件搜索")
    @ApiImplicitParam(name = "req", value = "CarListReq")
    @GetMapping("/getComplexList")
    public JsonResult<List<CarAllStatus>> getComplexList(CarListReq req) {
        JsonResult<List<CarAllStatus>> complexList = this.findComplexList(req);
        List<CarAllStatus> data = complexList.getData();
        TokenUser user = getTokenUser();
        if (Objects.equals(user.getUserId(), demoUserId)) {
            this.fixCarsData(data);
        }
        return complexList;
    }

    /* 过期分页查询 */
    @ApiOperation(value = "过期分页查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户id"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级(默认包含)"),
            @ApiImplicitParam(name = "serviceState", value = "服务状态"),
            @ApiImplicitParam(name = "type", value = "设备类型"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "rowCount", value = "每页行数"),
            @ApiImplicitParam(name = "pageNO", value = "页数"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/queryExpireCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarStaDto>> queryExpireCarPage(String token, Long userId,
                                                                @RequestParam(required = false,defaultValue = "false") Boolean recursion,
                                                                Integer serviceState,
                                                                Integer type,
                                                                Integer startTime, Integer endTime,
                                                                @RequestParam (required = false,defaultValue = "20") Integer rowCount,
                                                                @RequestParam (required = false,defaultValue = "1") Integer pageNO,
                                                                @RequestParam (required = false,defaultValue = "1") Integer mapType) {
        return remoteCarService.queryExpireCarPage(null, userId, recursion, serviceState, type, startTime, endTime, rowCount, pageNO, mapType);
    }

    /* 过期查询导出 */
    @ApiOperation(value = "过期查询导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级(默认包含)"),
            @ApiImplicitParam(name = "serviceState", value = "服务状态"),
            @ApiImplicitParam(name = "type", value = "设备类型"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/queryExpireCarExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void queryExpireCarExport(Long userId,
                                     @RequestParam  (required = false,defaultValue = "false") Boolean recursion,
                                     Integer serviceState, Integer type, Integer startTime, Integer endTime,
                                     @RequestParam  (required = false,defaultValue = "1") Integer mapType,
                                     HttpServletResponse response) {
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getUserId();
        }
        if(startTime==null||endTime==null){
            type = -1;
        } else {
            Assert.notNull(startTime, DetailedErrorType.PARAM_IS_NULL);
            Assert.notNull(endTime, DetailedErrorType.PARAM_IS_NULL);
            /*秒转换成日*/
            startTime=startTime/(24*3600);
            endTime=endTime/(24*3600);
        }
        List<RemoteCarStaDto> cars = new ArrayList<>();
        /* 总数 */
        RemoteExpireCarCountReqDto remoteExpireCarCountReqDto = new RemoteExpireCarCountReqDto();
        remoteExpireCarCountReqDto.setUserId(userId);
        remoteExpireCarCountReqDto.setType( type);
        remoteExpireCarCountReqDto.setRecursion(recursion);
        remoteExpireCarCountReqDto.setServiceState(serviceState);
        remoteExpireCarCountReqDto.setStartTime(startTime);
        remoteExpireCarCountReqDto.setEndTime(endTime);
        Integer count = remoteCarService.queryExpireCarPageCount(remoteExpireCarCountReqDto).getData().getExpireCarCount();
        if (count > 0) {
            cars.addAll(remoteCarService.queryExpireCarPage(null, userId, recursion, serviceState, type, startTime, endTime, count, 1, mapType).getData());
        }
        /*导出标题,国际化*/
        List<String[]> result=new ArrayList<>();
        String lang=user.getLang().toUpperCase();
        if(lang.contains("CN")){
            String[] titiles={"序号","设备名称","设备号(IMEI)","SIM卡号","状态","平台到期","分组名","最后位置"};
            result.add(titiles);
        }else if(lang.contains("HK")||lang.contains("TW")){
            String[] titiles={"序號","設備名稱","設備號(IMEI)","SIM卡號","狀態","平臺到期","分組名","最後位置"};
            result.add(titiles);
        }else{
            String[]  titiles={"Serial Number", "Device Name", "Device Number (IMEI)", "SIM Card Number", "Status", "Platform Expiration", "Group Name", "Last Position"};
            result.add(titiles);
        }
        if(CollectionUtils.isNotEmpty(cars)){
            int i=1;
            List<Long> carIds = cars.stream().map(RemoteCarStaDto::getCarId).collect(Collectors.toList());
            List<CarStatusResDto> carStatus = remoteCarStatusService.getStatusByCarIds(carIds, mapType).getData();
            // 按照carId转成map
            Map<Long, CarStatusResDto> carStatusMap = carStatus.stream().collect(Collectors.toMap(CarStatusResDto::getCarId, v -> v));
            for(RemoteCarStaDto car:cars){
                if (carStatusMap.containsKey(car.getCarId())) {
                    car.setCarStatus(BeanUtil.copyToEntity(carStatusMap.get(car.getCarId()), com.swd.ljdw.api.pojo.device.api.CarStatusDto.class));
                }
                /*获取状态*/
                String location = "";
                String carGroupNameString="";
                String expireString="";
                Boolean expire= DateTimeUtil.isExpired(car.getServiceTime());
                if(lang.contains("CN")){
                    carGroupNameString ="默认组";
                    if (car.getCarStatus()!=null) {
                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
                    }
                    if(expire){
                        expireString="过期";
                    }else{
                        expireString="正常";
                    }
                }else if(lang.contains("HK")||lang.contains("TW")){
                    carGroupNameString ="默認組";
                    if (car.getCarStatus()!=null) {
                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
                    }
                    if(expire){
                        expireString="過期";
                    }else{
                        expireString="正常";
                    }
                }else{
                    carGroupNameString ="Default group";
                    if (car.getCarStatus()!=null) {
                        location = car.getCarStatus().getLatc()+","+car.getCarStatus().getLonc();
                    }
                    if(expire){
                        expireString="Have Expired";
                    }else{
                        expireString="Nomal";
                    }
                }
                /*获取分组名*/
                if (car.getCarGroupId()!=null) {
                    CarGroupDto carGroup = remoteCarGroupService.getByCarGroupIdApi(Long.valueOf(car.getCarGroupId())).getData();
                    car.setName(Objects.isNull(carGroup)?"":carGroup.getName());
                }else {
                    car.setName(carGroupNameString);
                }

                String[] paramArray={i+"",car.getMachineName(),car.getImei(),car.getSimNO(),expireString,car.getServiceTime(),car.getName(),location};
                result.add(paramArray);
                i++;
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @ApiOperation("离线分页查询")
    @ApiImplicitParam(name = "offlineCarVo", value = "离线车辆实体")
    @RequestMapping(value = "/queryOfflineCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarStaDto>> queryOfflineCarPage(RemoteOfflineCarVo offlineCarVo) {
        return remoteCarService.queryOfflineCarPageApi(offlineCarVo);
    }

    /* 静止分页查询 */
    @ApiOperation(value = "静止分页查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户ID"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间"),
            @ApiImplicitParam(name = "rowCount", value = "每页数量"),
            @ApiImplicitParam(name = "pageNO", value = "页码")
    })
    @RequestMapping(value = "/queryStopCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarStaDto>> queryStopCarPage(String token, Long userId,
                                       @RequestParam(required = false,  defaultValue = "false") Boolean recursion,
                                       Integer startTime, Integer endTime,
                                       @RequestParam (required = false, defaultValue = "20") Integer rowCount,
                                       @RequestParam  (required = false, defaultValue = "1") Integer pageNO) {
        TokenUser user = getTokenUser();
        if (userId == null) {
            userId = user.getUserId();
        }
        authService.checkEntAuth(user, userId);
        return remoteCarService.queryStopCarPageApi(userId, recursion, startTime, endTime, rowCount, pageNO);
    }

    /* 根据用户id分页查询车辆 */
    @RequestMapping(value = "/getNotUseByUserIdsPage", method = {RequestMethod.GET, RequestMethod.POST})
    @ApiOperation(value = "根据用户id分页查询车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户id"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级用户"),
            @ApiImplicitParam(name = "rowCount", value = "每页条数"),
            @ApiImplicitParam(name = "pageNO", value = "页码")
    })
    public JsonResult<List<com.swd.ljdw.api.pojo.location.third.CarDto>> getNotUseByUserIdsPage(String token, Long userId, Boolean recursion, Integer rowCount, Integer pageNO) {
        return remoteCarService.getNotUseByUserIdsPageApi(userId, recursion, rowCount, pageNO);
    }

    public void fixCarsData(List<CarAllStatus> cars) {
        if (CollectionUtils.isEmpty(cars)) {
            return;
        }
        // 将分组信息按5:1:1拆分
        int size = cars.size();
        int i = size / 7;
        for (int j = 0; j < cars.size(); j++) {
            CarAllStatus carAllStatus = cars.get(j);
            com.swd.ljdw.api.pojo.device.api.CarStatusDto carStatus = carAllStatus.getCarStatus();
            if (ObjectUtil.isEmpty(carStatus)) {
                continue;
            }
            if (j < size - i * 2) {
                // 运动中的设备
                if (carStatus.getSpeed() == 0 || carStatus.getOnline() == 0) {
                    int speed = RandomUtil.randomInt(20, 140);
                    carStatus.setSpeed(speed);
                    carStatus.setAccStatus(1);
                    carStatus.setStaticTime(carStatus.getPointTime());
                    carStatus.setOnline(1);
                }
                continue;
            }
            if (j < size - i) {
                // 静止中的设备
                carStatus.setSpeed(0);
                carStatus.setAccStatus(0);
                carStatus.setStaticTime(System.currentTimeMillis() - 161 * 60 * 1000); // 默认静止2小时41分钟
                carStatus.setOnline(1);
                continue;
            }
            // 离线设备
            carStatus.setSpeed(0);
            carStatus.setAccStatus(-1);
            carStatus.setStaticTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setHeartTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setPointTime(System.currentTimeMillis() - 200 * 60 * 1000); // 默认离线3小时20分钟
            carStatus.setOnline(0);
        }
    }

    @ApiOperation(value = "导出用户车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级用户 默认false", defaultValue = "false"),
            @ApiImplicitParam(name = "userId", value = "用户ID")
    })
    @RequestMapping(value = "/getByUserIdExport", method = {RequestMethod.GET, RequestMethod.POST})
    public void getByUserIdExport(String token, Boolean recursion, Long userId, HttpServletResponse response) {
        JsonResult<RemoteExportResDto> result = remoteCarService.getByUserIdForExport(recursion, userId);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())) {
            return;
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getTableHeads(), result.getData().getResult(), false);
    }

    @ApiOperation("重置密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆id"),
            @ApiImplicitParam(name = "password", value = "密码")
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequestMapping(value = "/resetPsw", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> resetPsw(String token, Long carId, String password) {
        return remoteCarService.resetPsw(carId, password);
    }
    @ApiOperation("获取车辆基本信息(单纯的车辆基本信息，不包含状态)")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = true, dataType = "Long")
    @GetMapping("/info")
    public JsonResult<com.swd.ljdw.api.pojo.device.api.CarDto> queryCarInfo(Long carId) {
        return JsonResponseUtil.succ(carService.infoForApi(carId));
    }
}
