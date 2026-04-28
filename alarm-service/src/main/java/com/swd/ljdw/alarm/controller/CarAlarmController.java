package com.swd.ljdw.alarm.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.constant.UserCarAlarmSwitchConstant;
import com.swd.ljdw.alarm.convertor.CarAlarmConvertor;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.req.CarAlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.res.CarAlarmCategoryVO;
import com.swd.ljdw.alarm.entity.dto.res.CarAlarmVo;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.CarAlarmService;
import com.swd.ljdw.alarm.service.CarAlarmTypeService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.util.OutputUtil;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.api.pojo.alarm.CarAlarmPageCountDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmStaByAlarmTypeDto;
import com.swd.ljdw.api.pojo.alarm.DeleteAllByUserDto;
import com.swd.ljdw.api.pojo.alarm.DeleteByIdsBatchDto;
import com.swd.ljdw.api.pojo.alarm.GetUnReadAlarmDto;
import com.swd.ljdw.api.pojo.alarm.UpdateAllReadByUserDto;
import com.swd.ljdw.api.pojo.alarm.UpdateReadByIdsBatchDto;
import com.swd.ljdw.api.pojo.alarm.api.*;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.ClientTypeConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.SysConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Api(tags = "消息中心告警")
@Slf4j
@RestController
@RequestMapping(RemoteCarAlarmService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class CarAlarmController extends AbstractController implements RemoteCarAlarmService {
    @Autowired
    private CarAlarmService carAlarmService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthService authService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private CarAlarmTypeService carAlarmTypeService;

    @Override
    @ApiOperation("统计车辆告警消息数量")
    public JsonResult<Integer> pageCount(@RequestBody CarAlarmPageCountDto carAlarmPageCountDto) {
        Long userId = carAlarmPageCountDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer fkIdType = carAlarmPageCountDto.getUserType();
        Assert.notNull(fkIdType, DetailedErrorType.PARAM_IS_NULL);
        Boolean isNew = carAlarmPageCountDto.getIsNew();
        Assert.notNull(isNew, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carAlarmService.pageCount(userId, fkIdType, isNew));
    }

    @Override
    @ApiOperation("统计是否存在车辆告警消息数量")
    public JsonResult<Integer> pageCountOne(@RequestBody CarAlarmPageCountDto carAlarmPageCountDto) {
        Long userId = carAlarmPageCountDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer fkIdType = carAlarmPageCountDto.getUserType();
        Assert.notNull(fkIdType, DetailedErrorType.PARAM_IS_NULL);
        Boolean isNew = carAlarmPageCountDto.getIsNew();
        Assert.notNull(isNew, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carAlarmService.pageCountOne(userId, fkIdType, isNew));
    }

    @Override
    @ApiOperation("告警分组统计数据")
    public JsonResult<List<AlarmCountVo>> staByAlarmTypeApi(@RequestBody CarAlarmStaByAlarmTypeDto carAlarmStaByAlarmTypeDto) {
        TokenUser user = getTokenUser();
        Long userId = carAlarmStaByAlarmTypeDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer userType = carAlarmStaByAlarmTypeDto.getUserType();
        Assert.notNull(userType, DetailedErrorType.PARAM_IS_NULL);
        List<AlarmCountVo> alarmCountVoList = carAlarmService.staByAlarmType(userType, userId);
        return JsonResponseUtil.succ(alarmCountVoList);
    }

    @Override
    @ApiOperation("获取未读车辆告警消息")
    public JsonResult<List<ActivityUserMsgDigestVo>> getUnReadAlarm(@RequestBody GetUnReadAlarmDto getUnReadAlarmDto) {
        TokenUser user = getTokenUser();
        Long userId = getUnReadAlarmDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer userType = getUnReadAlarmDto.getUserType();
        Assert.notNull(userType, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carAlarmService.getUnReadAlarm(userId, userType));
    }

    @Override
    @ApiOperation("车辆告警消息批量已读")
    public JsonResult<Void> updateReadByIdsBatch(@RequestBody UpdateReadByIdsBatchDto updateReadByIdsBatchDto) {
        TokenUser user = getTokenUser();
        List<String> ids = updateReadByIdsBatchDto.getIds();
        Assert.notNull(ids, DetailedErrorType.PARAM_IS_NULL);
        Long userId = updateReadByIdsBatchDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer userType = updateReadByIdsBatchDto.getUserType();
        Assert.notNull(userType, DetailedErrorType.PARAM_IS_NULL);
        carAlarmService.updateReadByIdsBatch(ids, userId, userType);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("车辆告警消息全部已读")
    public JsonResult<Void> updateAllReadByUser(@RequestBody UpdateAllReadByUserDto updateAllReadByUserDto) {
        TokenUser user = getTokenUser();
        Long userId = updateAllReadByUserDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer userType = updateAllReadByUserDto.getUserType();
        Assert.notNull(userType, DetailedErrorType.PARAM_IS_NULL);
        Integer alarmType = updateAllReadByUserDto.getAlarmType();
        Assert.notNull(alarmType, DetailedErrorType.PARAM_IS_NULL);
        carAlarmService.updateAllReadByUser(userId, userType, alarmType);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("车辆告警消息批量删除")
    public JsonResult<Void> deleteByIdsBatch(@RequestBody DeleteByIdsBatchDto deleteByIdsBatchDto) {
        TokenUser user = getTokenUser();
        List<String> kindAndIds = deleteByIdsBatchDto.getKindAndIds();
        Assert.notNull(kindAndIds, DetailedErrorType.PARAM_IS_NULL);
        Long userId = deleteByIdsBatchDto.getUserId();
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        Integer userType = deleteByIdsBatchDto.getUserType();
        Assert.notNull(userType, DetailedErrorType.PARAM_IS_NULL);
        carAlarmService.deleteByIdsBatch(kindAndIds, userId, userType);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("车辆告警消息全部删除")
    public JsonResult<Void> deleteAllByUser(@RequestBody @Validated DeleteAllByUserDto deleteAllByUserDto) {
        TokenUser user = getTokenUser();
        //todo 权限
        carAlarmService.deleteAllByUser(deleteAllByUserDto.getObjectId(), deleteAllByUserDto.getObjectType(), deleteAllByUserDto.getReadFlag(), deleteAllByUserDto.getAlarmType());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Integer> getPowerOffAndDismantleCount(Long entId, Long carId) {
        return JsonResponseUtil.succ(carAlarmService.getPowerOffAndDismantleCount(entId, carId));
    }

    @Override
    public JsonResult<List<RemoteS711LAlarmVo>> getCarAlarmRecord(RemoteS711LAlarmDto alarmDto) {
        IPage<RemoteS711LAlarmVo> page = carAlarmService.getCarAlarmRecord(alarmDto);
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    @GetMapping ("/getCarAlarmByJsonAlarmIds")
    public JsonResult<List<RemoteCarAlarmVo>> getCarAlarmByAlarmIds (@RequestParam ("alarmIds") String alarmIds) {

        return JsonResponseUtil.succ(carAlarmService.getCarAlarmByAlarmIds(alarmIds));
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm>> getNotReadByUserPageApi(GetNotReadByUserPageDto dto) {
        if (dto.getMapType() == null) {
            dto.setMapType(SysConstant.BAIDU);
        }
        if (dto.getFocus() == null) {
            dto.setFocus(false);
        }

        List<Integer> alarmTypesArray = StringUtil.getIntegerList(dto.getAlarmTypes());

        if (alarmTypesArray.contains(28)) {
            /*判断是否入围栏告警*/
            alarmTypesArray.add(17);
            alarmTypesArray.add(18);
            alarmTypesArray.add(22);
            alarmTypesArray.add(26);
        } else if (alarmTypesArray.contains(29)) {
            /*判断是否出围栏告警*/
            alarmTypesArray.add(6);
            alarmTypesArray.add(19);
            alarmTypesArray.add(23);
            alarmTypesArray.add(27);
        } else if (alarmTypesArray.contains(21)) {
            /*疲劳驾驶报警类型合并*/
            alarmTypesArray.add(21);
            alarmTypesArray.add(90);
        } else if (alarmTypesArray.contains(91)) {
            /*前向碰撞报警类型合并*/
            alarmTypesArray.add(84);
            alarmTypesArray.add(91);
        } else if (alarmTypesArray.contains(113)) {
            /*分神驾驶报警类型合并*/
            alarmTypesArray.add(82);
            alarmTypesArray.add(113);
        }
        IPage<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> page = carAlarmService.getNotReadByUserPageApi(dto.getUser(), dto, alarmTypesArray);
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm>> getNotReadByUserCarIdApi(TokenUser user, Long carId, Integer mapType) {
        authService.checkDeviceAuth(user, carId);
        if (mapType == null) {
            mapType = SysConstant.BAIDU;
        }

        return JsonResponseUtil.succ(carAlarmService.getNotReadByUserCarIdApi(user, carId, mapType));
    }

    @Override
    public JsonResult<Void> updateReadApi(@RequestParam("alarmId") String alarmId) {
        try {
            this.updateRead(alarmId);
            return JsonResponseUtil.succ();
        } catch (BaseException e){
            log.error("updateReadApi error, alarmId:{}", alarmId, e);
            return JsonResponseUtil.fail(e.getErrorCode(), e.getTransCode(), e.getMessage(), null, null);
        } catch (Exception e){
            log.error("updateReadApi error, alarmId:{}", alarmId, e);
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
    }
    
    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm>> getNotReadByUserFeign(Integer topSize, Integer mapType, Boolean focus, String alarmTypes, Long targetUserId, Boolean nameFlag) {
        TokenUser user = getTokenUser();
        if (mapType == null) {
            mapType = SysConstant.BAIDU;
        }
        if (focus == null) {
            focus = Boolean.FALSE;//是否关注
        }
        
        Long tempTargetUserId = targetUserId;
        if (targetUserId != null && targetUserId.equals(user.getUserId())) {
            tempTargetUserId = null;
        }
        
        List<Integer> alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        
        List<CarAlarm> carAlarms = carAlarmService.getNotReadByUserFeign(topSize, user.getUserType(), user.getUserId(), mapType, alarmTypesArray, tempTargetUserId, nameFlag);
        
        return JsonResponseUtil.succ(CarAlarmConvertor.INSTANCE.dtoToRemote(carAlarms), carAlarms.size());
    }
    
    
    @ApiOperation("查询用户告警")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型id（多个逗号分隔）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "请求页数（默认第一页）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "每页显示数量（默认20）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getNotReadByUser", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadByUser(Integer topSize,
                                                       @RequestParam(required = false, defaultValue = "1") Integer mapType,
                                                       String alarmTypes, Boolean nameFlag,
                                                       @RequestHeader("clientType") String clientType) {
        TokenUser user = getTokenUser();
        List<Integer> alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        Integer dbClientType = StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType) ? UserCarAlarmSwitchConstant.PC_CLIENT_TYPE : UserCarAlarmSwitchConstant.APP_CLIENT_TYPE;
        List<CarAlarm> carAlarms = carAlarmService.getNotReadByUser(topSize, FkIdType.fromUserType(user.getUserType()),
                user.getUserId(), mapType, alarmTypesArray, nameFlag, dbClientType);
        return JsonResponseUtil.succ(carAlarms, carAlarms.size());
    }


    /**
     * 根据用户查询（改用JSONP方式传输）
     */
    @ApiOperation("根据用户查询（改用JSONP方式传输）")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapType", value = "地图类型（默认为1） 1：百度坐标系 2：谷歌坐标系"),
            @ApiImplicitParam(name = "alarmTypes", value = "报警类型"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id"),
    })
    @RequestMapping(value = "/getNotReadByUserCount",produces = "application/json;charset=UTF-8", method = {RequestMethod.GET,RequestMethod.POST})
    @Deprecated
    public void getNotReadByUserCount(Integer mapType, String alarmTypes, Long targetUserId, HttpServletRequest request, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        if (targetUserId != null && targetUserId.equals(user.getUserId())) {
            targetUserId = null;
        }
        List<Integer> alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        Integer count = carAlarmService.getNotReadByUserCount(user.getUserType(), user.getUserId(), mapType, alarmTypesArray, targetUserId);
        OutputUtil.renderText(request, response, JsonResponseUtil.succ(count));
    }

    /* 根据用户查询 */
    //	@RequiresPermissions("monitor:alarm:list")
    @ApiOperation("获取车辆告警未读列表")
    @ApiImplicitParam(name = "params", value = "车辆警告请求参数")
    @RequestMapping(value = "/getNotReadList", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getNotReadList(CarAlarmReqDto params) {
        TokenUser user = getTokenUser();
        if (StringUtil.isBlank(params.getAlarmTypes())) {
            params.setAlarmTypes(null);
        }
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        params.setObjectId(objectDto.getObjectId());
        params.setObjectType(objectDto.getObjectType());
        List<CarAlarm> carAlarms = carAlarmService.getNotReadList(params);
        return JsonResponseUtil.succ(carAlarms);
    }

    @ApiOperation("获取各个报警类型的 未读数量")
    @ApiImplicitParam(name = "carId", value = "车辆编号", required = false, dataType = "Long")
    @GetMapping("/getAllUnReadCategoryCountByUser")
    public JsonResult<Collection<CarAlarmCategoryVO>> getAllUnReadCategoryCountByUser(Long carId) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        Collection<CarAlarmCategoryVO> result = carAlarmService.getAllUnReadCategoryCountByUser(objectDto.getObjectId(), objectDto.getObjectType(), carId);
        return JsonResponseUtil.succ(result);
    }

    @ApiOperation("查询用户告警")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetUserId", value = "用户id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "alarmTypes", value = "告警类型id（多个逗号分隔）", required = false, dataType = "String"),
            @ApiImplicitParam(name = "rowCount", value = "请求页数（默认第一页）", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "pageNO", value = "每页显示数量（默认20）", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getNotReadByUserPage", method = {RequestMethod.GET, RequestMethod.POST})
    @Deprecated
    public JsonResult getNotReadByUserPage(Integer mapType, String alarmTypes, Integer rowCount, Integer pageNO) {
        TokenUser user = getTokenUser();
        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        List<Integer> alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        if (alarmTypesArray.contains(28)) {
            /**判断是否入围栏告警*/
            alarmTypesArray.add(17);
            alarmTypesArray.add(18);
            alarmTypesArray.add(26);
        } else if (alarmTypesArray.contains(29)) {
            /**判断是否出围栏告警*/
            alarmTypesArray.add(6);
            alarmTypesArray.add(9);
            alarmTypesArray.add(19);
            alarmTypesArray.add(27);
        }
        IPage<CarAlarm> carAlarmPage = carAlarmService.getNotReadByUserPage(user.getUserType(), user.getUserId(), mapType, alarmTypesArray, rowCount, pageNO);
        return JsonResponseUtil.succ(carAlarmPage.getRecords(), Math.toIntExact(carAlarmPage.getTotal()));
    }

    /* 根据车辆id查询 */
    @ApiOperation("查询车辆Id查询告警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "用户id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = false, dataType = "Integer"),
    })
    @RequestMapping(value = "/getNotReadByUserCarId", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult getNotReadByUserCarId(Long carId, Integer mapType) {
//        User user = getUser();
        TokenUser user = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        /** 权限判断 */
        userService.checkDeviceAuth(user, carId);
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        return JsonResponseUtil.succ(carAlarmService.getNotReadByUserCarId(user.getUserType(), user.getUserId(), carId, mapType));
    }

    /* 根据车辆id查询 */
    @ApiOperation(value = "根据车辆id查询未读消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间")
    })
    @RequestMapping(value = "/getNotReadByUserCarIdAndTime", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getNotReadByUserCarIdAndTime(Long carId, Integer mapType, String startTime, String endTime) {
        TokenUser user = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        /** 权限判断 */
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_CAR, carId);
        userService.checkDeviceAuth(user, carId);
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        List<CarAlarm> carAlarms = carAlarmService.getNotReadByUserCarIdAndTime(user.getUserType(), user.getUserId(), carId, mapType, startTime, endTime);
        return JsonResponseUtil.succ(carAlarms);
    }

    /* 根据告警类型查找 */
    @ApiOperation(value = "根据告警类型查找统计信息")
    @RequestMapping(value = "/staByAlarmType", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult staByAlarmType() {
//        User user = getUser();
        TokenUser user = getTokenUser();
        /**告警分组统计数据*/
        return JsonResponseUtil.succ(carAlarmService.staByAlarmType(user.getUserType(), user.getUserId()));
    }

     @OperationLog(module = BusinessType.ALARM, action = OperationType.DELETE)
     @ApiOperation(value = "更新告警为已读")
     @ApiImplicitParams({
             @ApiImplicitParam(name = "alarmId", value = "告警ID")
     })
     @RequestMapping(value = "/updateRead", method = {RequestMethod.GET, RequestMethod.POST})
     public JsonResult<Void> updateRead(@RequestParam String alarmId) {
         TokenUser user = getTokenUser();
//         ObjectDto objectDto = UserUtils.getObjectDto(user);
         carAlarmService.updateReadBatch(alarmId, user.getUserId(), user.getUserType());
         return JsonResponseUtil.succ();
//         TokenUser user = getTokenUser();
//         ObjectDto objectDto = UserUtils.getObjectDto(user);
//         if ("-1".equals(alarmId)) {
//             //modify by xuejun on 2019-07-23 删除操作
//             carAlarmService.deleteAll(objectDto.getObjectId(), objectDto.getObjectType(), null, null);
//         } else {
//             //modify by xuejun on 2019-07-23 删除操作
//             carAlarmService.deleteBatch(alarmId, objectDto.getObjectId(), objectDto.getObjectType());
//         }
//         return JsonResponseUtil.succ();
     }

     @ApiOperation("updateOld")
     @ApiImplicitParams({
             @ApiImplicitParam(name = "alarmIds", value = "多个预警id")
     })
     @RequestMapping(value = "/updateOld", method = {RequestMethod.GET, RequestMethod.POST})
     public JsonResult<Void> updateOld(@RequestParam String alarmIds) {
         TokenUser user = getTokenUser();
//         ObjectDto objectDto = UserUtils.getObjectDto(user);
         List<String> alarmIdArray = Arrays.asList(alarmIds);
         //modify by xuejun on 2019-07-23 删除操作
         carAlarmService.updateReadBatch(StringUtil.getArrayListStringHttp(alarmIdArray),user.getUserId(),user.getUserType());
         return JsonResponseUtil.succ();
     }

    @Override
    public JsonResult<Void> updateOldForApi(String alarmIds) {
        TokenUser user = getTokenUser();
        List<String> alarmIdArray = Arrays.asList(alarmIds);
        carAlarmService.updateReadBatch(StringUtil.getArrayListStringHttp(alarmIdArray),user.getUserId(),user.getUserType());
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<String> transAlarmTypeFeign(String alarm, String lang) {
        String trans = carAlarmTypeService.transAlarmType(alarm, lang);
        return Optional.ofNullable(trans)
                .map(JsonResponseUtil::succ)
                .orElse(JsonResponseUtil.succ("--"));
    }

    @ApiOperation("批量已读报警消息")
     @ApiImplicitParams({
             @ApiImplicitParam(name = "ids", value = "消息编号, 以逗号隔开", required = true, dataType = "String")
     })
     @RequestMapping(value = "/updateReadByIds", method = {RequestMethod.GET, RequestMethod.POST})
     public JsonResult<Void> updateReadByIds(@RequestParam String ids) {
         TokenUser user = getTokenUser();
         carAlarmService.updateReadBatch(ids, user.getUserId(), user.getUserType());
         return JsonResponseUtil.succ();
     }

    @ApiOperation("告警消息全部已读")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "alarmType", value = "告警类型", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/updateReadAll", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> updateReadAll(Integer alarmType) {
        TokenUser user = getTokenUser();
//        ObjectDto objectDto = UserUtils.getObjectDto(user);

        int result=carAlarmService.updateReadAll(user.getUserId(), FkIdType.fromUserType(user.getUserType()), alarmType);
        return JsonResponseUtil.succ(result>=1? ResponseCode.SUCC:ResponseCode.FAIL);
    }

     @ApiOperation("根据ids删除报警消息")
     @ApiImplicitParams({
             @ApiImplicitParam(name = "ids", value = "消息编号，以逗号隔开", required = true, dataType = "String")
     })
     @OperationLog(module = BusinessType.ALARM, action = OperationType.DELETE)
     @RequestMapping(value = "/deleteByIds", method = {RequestMethod.GET, RequestMethod.POST})
     public JsonResult<Void> deleteByIds(@RequestParam String ids) {
         TokenUser user = getTokenUser();
         carAlarmService.deleteBatch(ids, user.getUserId(), user.getUserType());
         return JsonResponseUtil.succ();
     }

     @ApiOperation(value = "删除全部告警消息")
     @ApiImplicitParams({
             @ApiImplicitParam(name = "readFlag", value = "是否已读", dataType = "Boolean", required = false),
             @ApiImplicitParam(name = "alarmType", value = "告警类型", dataType = "Integer", required = false)
     })
     @OperationLog(module = BusinessType.ALARM, action = OperationType.DELETE)
     @RequestMapping(value = "/deleteAll", method = {RequestMethod.GET, RequestMethod.POST})
     public JsonResult<Void> deleteAll(Boolean readFlag, Integer alarmType) {
         TokenUser user = getTokenUser();
         ObjectDto objectDto = UserUtils.getObjectDto(user);
         carAlarmService.deleteAll(objectDto.getObjectId(), objectDto.getObjectType(), readFlag, alarmType);
         return JsonResponseUtil.succ();
     }

    /**
     * 获取车辆告警信息
     *
     * @author: saiuna
     * @Date: 2020/10/10  10:31
     */
    @ApiOperation("获取车辆告警消息")
    @RequestMapping(value = "/getAllByPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarAlarm>> getAllByReadFlag(@RequestHeader("clientType") String clientType, @RequestBody AlarmReqDto params) {
        TokenUser user = getTokenUser();
        if (StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType)) {
            params.setClientType(UserCarAlarmSwitchConstant.PC_CLIENT_TYPE);
        } else {
            params.setClientType(UserCarAlarmSwitchConstant.APP_CLIENT_TYPE);
        }
        IPage<CarAlarm> allByPage = carAlarmService.getAllByPage(params, user);
        return JsonResponseUtil.succ(allByPage.getRecords(), Math.toIntExact(allByPage.getTotal()), params.getPageIndex(), params.getPageSize());
    }

    @Override
    public JsonResult<List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm>> getAllByPageForApi(RemoteAlarmReqDto params) {
        TokenUser user = getTokenUser();
        IPage<CarAlarm> allByPage = carAlarmService.getAllByPage(CarAlarmConvertor.INSTANCE.remoteAlarmReqDtoToAlarmReqDto(params), user);
        IPage<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> convert = allByPage.convert(CarAlarmConvertor.INSTANCE::carAlarmToApiCarAlarm);
        return JsonResponseUtil.succ(convert.getRecords(), Math.toIntExact(convert.getTotal()), params.getPageNO(), params.getRowCount());
    }

    @ApiOperation("根据id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "id"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getById", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarAlarmVo> getById(String id, Integer mapType) {
        TokenUser tokenUser = getTokenUser();
        Assert.hasLength(id, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(carAlarmService.getById(id, mapType, tokenUser));
    }

    /**
     * 根据车辆id分页查询
     *
     * @param req 请求参数
     * @return carAlarms
     */
    @ApiOperation("根据车辆id分页查询（支持告警类型和时间）")
    @ApiImplicitParam(name = "req", value = "告警详单参数")
    @PostMapping("/getByCarIdPage")
    public JsonResult<List<CarAlarm>> getByCarIdPage(@RequestBody @Validated AlarmDetailDto req) {
        TokenUser user = getTokenUser();
        req.setMapType(req.getMapType() == null ? MapConstant.MAP_BAIDU : req.getMapType());
        if (Objects.isNull(req.getPageIndex())){
            req.setPageIndex(1);
        }
        if (Objects.isNull(req.getPageSize())){
            req.setPageSize(20);
        }
        IPage<CarAlarm> carAlarmPage = carAlarmService.getByCarIdPage(user, req);
        return JsonResponseUtil.succ(carAlarmPage.getRecords(), Math.toIntExact(carAlarmPage.getTotal()), req.getPageIndex(), req.getPageSize());
    }

    /**
     * 根据车辆id和时间获取报警次数和报警类型总数
     * @return
     */
    @ApiOperation("根据车辆id和时间获取报警次数和报警类型总数")
    @ApiImplicitParam(name = "req", value = "告警详单参数")
    @PostMapping("/getByCarIdCount")
    public JsonResult<Map<String, Object>> getByCarIdCount(@RequestBody AlarmDetailDto req) {
        Map<String, Object> result = carAlarmService.getByCarIdCount(getTokenUser(), req);
        return JsonResponseUtil.succ(result);
    }

    @ApiOperation("pc端定位监控页面，查询用户最新一条未读报警消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "startTime", value = "开始时间"),
            @ApiImplicitParam(name = "endTime", value = "结束时间")})
    @GetMapping("/getOneNotRead")
    public JsonResult<CarAlarm> getOneNotRead(String startTime, String endTime, @RequestHeader("clientType") String clientType) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(carAlarmService.getOneNotRead(startTime, endTime, user,
                StringUtils.equalsIgnoreCase(ClientTypeConstant.PC, clientType) ? UserCarAlarmSwitchConstant.PC_CLIENT_TYPE : UserCarAlarmSwitchConstant.APP_CLIENT_TYPE));
    }


    @Override
    public JsonResult<RemoteCarAlarm> getOneNotReadForApi (Long fkId, Integer fkType){
        return JsonResponseUtil.succ(BeanUtil.copyProperties(carAlarmService.getOneNotReadApi(fkId, fkType), RemoteCarAlarm.class));
    };


}
