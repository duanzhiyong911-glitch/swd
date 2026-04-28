package com.swd.ljdw.device.controller;

import cn.hutool.core.date.DateUnit;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.constant.ClientType;
import com.swd.ljdw.device.constant.RemoteControlConstant;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.BatchControlReqDto;
import com.swd.ljdw.device.entity.dto.res.BatchControlResDto;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.vo.*;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 远程控制
 *
 * @author Leon 2017年2月24日 下午5:51:05
 */
@Slf4j
@RestController
@RequestMapping(RemoteRemoteControlService.PATH)
@Api(tags = "远程控制")
public class RemoteControlController extends AbstractController implements RemoteRemoteControlService {
    @Autowired
    private MachineTypeService machineTypeService;
    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;
    @Autowired
    private VoiceMessageService voiceMessageService;
    @Autowired
    private CarUtilService carUtilService;
    @Autowired
    private AuthService authService;

    @Value("${open.machineTypeAndOrderValue:#{null}}")
    private String machineTypeAndOrderValue;

    private static final Integer SELECT_CONTROL_TYPE = 0;

    @ApiOperation(value = "远程控制", notes = "下发远程控制指令")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "remoteControl", value = "远程控制实体类", required = true, dataTypeClass = RemoteControl.class)
    })
    @RequiresPermissions("device:remote:control")
    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
    @RequestMapping(value = "/control", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<String> control(RemoteControl remoteControl) {
        TokenUser tokenUser = getTokenUser();

        Assert.notNull(remoteControl.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(remoteControl.getControlType(), DetailedErrorType.PARAM_IS_NULL);

        //判断用户是否有操作的权限
        authService.checkDeviceAuth(tokenUser, remoteControl.getCarId());

        //设置发送指令用户信息
        remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        remoteControl.setFkId(tokenUser.getUserId());
        remoteControl.setLang(tokenUser.getLang());

        RemoteControlResDto remoteControlResDto = remoteControlService.control(remoteControl);
        //兼容app旧版本和对外api，所以只返回serNO
        return JsonResponseUtil.succ(remoteControlResDto.getSerNO());
    }

    @ApiOperation(value = "远程控制", notes = "远程控制接口")
    @ApiImplicitParam(name = "remoteControl", value = "远程控制实体类", required = true, dataType = "RemoteRemoteControlReqDto", dataTypeClass = RemoteRemoteControlReqDto.class)
    @RequiresPermissions("device:remote:control")
    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
    @RequestMapping(value = "/controlRes", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteControlResDto> controls(RemoteControl reqDto) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(reqDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getControlType(), DetailedErrorType.PARAM_IS_NULL);

        //判断用户是否有操作的权限
        authService.checkDeviceAuth(tokenUser, reqDto.getCarId());

        //设置发送指令用户信息
        reqDto.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        reqDto.setFkId(tokenUser.getUserId());
        reqDto.setLang(tokenUser.getLang());

        RemoteControlResDto remoteControlResDto = remoteControlService.control(BeanUtil.copyToEntity(reqDto, RemoteControl.class));
        // 体验账号默认在线
        if (UserUtils.isExperienceAccount(tokenUser.getRoleId())) {
            CarDto carDto = carService.getByCarId(reqDto.getCarId());
            redisService.add(RedisConstant.REDIS_EXPERIENCE_SERIAL_NUMBER + remoteControlResDto.getSerNO(), JSONUtil.toJsonStr(carDto), RedisConstant.REDIS_EXPIRE_24_HOURS);
            remoteControlResDto.setOnline(true);
        }
        return JsonResponseUtil.succ(remoteControlResDto);
    }
    
    @Override
    public JsonResult<RemoteControlVo> control(RemoteRemoteControlReqDto remoteControl) {
        RemoteControlResDto control = remoteControlService.control(BeanUtil.copyToEntity(remoteControl, RemoteControl.class));
        return JsonResponseUtil.succ(new RemoteControlVo(control.getSerNO(), control.getOnline()));
    }

    @Override
    public JsonResult<RemoteControlVo> openApiControlPoil(@RequestBody RemoteControlPoilVo remoteControl) {
        try {
            RemoteControlResDto control = this.controlPoil(cn.hutool.core.bean.BeanUtil.copyProperties(remoteControl, ControlPoilVo.class)).getData();
            return JsonResponseUtil.succ(new RemoteControlVo(control.getSerNO(), control.getOnline()));
        } catch (BaseException e){
            log.error("openApiControlPoil error, remoteControl:{}", JSON.toJSONString(remoteControl), e);
            return JsonResponseUtil.fail(e.getErrorCode(), e.getTransCode(), e.getMessage(), null, null);
        } catch (Exception e){
            log.error("openApiControlPoil error, remoteControl:{}", JSON.toJSONString(remoteControl), e);
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
    }
    
    @Override
    @PostMapping(value = "/controlResFeign")
    public JsonResult<RemoteRemoteControlResDto> controlResFeign(RemoteRemoteControlReqDto reqDto) {
        RemoteControlResDto control = remoteControlService.control(BeanUtil.copyToEntity(reqDto, RemoteControl.class));
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(control, RemoteRemoteControlResDto.class));
    }

    @Override
    // TODO 暂时注释掉，流媒体回不用token，这里会报错
//    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
//    @RequestMapping(value = "/controlResWithoutToken", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteRemoteControlResDto> controlsVideo(RemoteRemoteControlReqDto reqDto) {
        String serNO = remoteControlService.controlWithToken(BeanUtil.copyToEntity(reqDto, RemoteControl.class));
        String imei = carUtilService.getImeiByCarId(reqDto.getCarId());
        Boolean isOnline = Boolean.FALSE;
        if (StringUtil.isNotBlank(imei)) {
            String onLine = redisService.get(RedisUtil.getTerHashId(reqDto.getImei()), RedisConstant.REDIS_TER_ONLINE);
            isOnline = StringUtil.isNotBlank(onLine) && onLine.equals("1");
        }
        return JsonResponseUtil.succ(new RemoteRemoteControlResDto(serNO, isOnline));
    }

    /**
     * 断开油电指令
     * S105L supplyoil  stopoil
     * @param controlPoilVo
     * */
    @ApiOperation(value = "断开油电指令", notes = "断开油电指令")
    @ApiImplicitParam(name = "ControlPoilVo", value = "控制实体类", required = true, dataType = "ControlPoilVo", dataTypeClass = ControlPoilVo.class)
    @PostMapping("/controlPoil")
    public JsonResult<RemoteControlResDto> controlPoil(@RequestBody ControlPoilVo controlPoilVo){
        TokenUser userToken = getTokenUser();

        Assert.notNull(controlPoilVo.getOn(), DetailedErrorType.PARAM_IS_NULL);
        if(StringUtil.isEmpty(controlPoilVo.getImei())
                && StringUtil.isEmpty(controlPoilVo.getSimNo())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        CarDto car;
        //都传以imei为主
        String imei = controlPoilVo.getImei();
        if(StringUtil.isNotEmpty(imei)){
            car = carService.getByImei(imei);
        }else {
            car = carService.getBySimNO(controlPoilVo.getSimNo());
        }

        Assert.notNull(car, DetailedErrorType.DATA_NOT_EXISTS);
        if(!userService.checkOpenPoilPermission(BeanUtil.copyToEntity(userToken, UserVo.class))){
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        // springboot配置文件直接改为数组+DTO
        //校验开放的型号
        Map<String,Map<String,String>> orderMap = new HashMap<>();
        if(StringUtil.isNotBlank(machineTypeAndOrderValue)){
            for (String item : machineTypeAndOrderValue.split(" ")) {
                String[] split = item.split("-");
                Map<String, String> map = new HashMap<>();
                map.put("id", split[0]);
                map.put("open", split[1]);
                map.put("close", split[2]);
                orderMap.put(split[0], map);
            }
        }
        String machineType = String.valueOf(car.getMachineType());
        if(!orderMap.containsKey(machineType)){
            log.error("controlPoil error, machineType:{}, orderMap:{}", machineType, orderMap.keySet());
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        //封装指令
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setCarId(car.getCarId());
        remoteControl.setControlType(2);

        String paramName;
        String paramKv;
        if(controlPoilVo.getOn() == 1){
            paramName = orderMap.get(machineType).get("open");
            paramKv = "{\"on\":1}";
        }else {
            paramName = orderMap.get(machineType).get("close");
            paramKv = "{\"on\":0}";
        }
        remoteControl.setParamKv(paramKv);
        remoteControl.setParamName(paramName);

        return controls(remoteControl);

    }

    /**
     * 录音指令
     *
     * @author: saiuna
     * @Date: 2020/11/18  16:51
     */
//	@RequiresPermissions("device:remote:control:voice")
    @ApiOperation(value = "下发录音指令", notes = "下发录音指令")
    @ApiImplicitParam(name = "remoteControl", value = "remoteControl", dataType = "RemoteControl", dataTypeClass = RemoteControl.class)
    @ApiResponse(code = 200, message = "返回数据为指令标识")
    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
    @RequestMapping(value = "/control/voice",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<String> voiceControl(RemoteControl remoteControl) {
        TokenUser tokenUser = getTokenUser();
        String lang = tokenUser.getLang();
        Assert.notNull(remoteControl.getVoiceType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(remoteControl.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(remoteControl.getParamName(), DetailedErrorType.PARAM_IS_NULL);

        //指令类型 当前分为（0 手动录音， 1: 开启自动录音， 2： 关闭自动录音）
        if (remoteControl.getVoiceType() > 2 || remoteControl.getVoiceType() < 0) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        //07.12特殊处理，特殊的指令名称将更换
        if ("SODALM,ON,0,3,2,%@#".equals(remoteControl.getParamName())) {
            remoteControl.setParamName("SODALM,ON,0,3,2,30#");
        }

        /**设置发送指令用户信息*/
        remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        remoteControl.setFkId(tokenUser.getUserId());
        remoteControl.setLang(tokenUser.getLang());
        //3 录音指令
        remoteControl.setControlType(3);
        return remoteControlService.voiceControl(tokenUser, remoteControl);
    }

    @ApiOperation("是否可以执行录音")
    @ApiImplicitParam(name = "imei", value = "imei设备号", required = true, dataType = "String", dataTypeClass = String.class)
    @GetMapping("/voice/recording")
    public JsonResult<Boolean> voiceControl(String imei) {
        User user = getUser();

        String lang = user.getLang();
        Assert.isNotBank(imei, DetailedErrorType.PARAM_IS_NULL);
        Boolean isRecording = voiceMessageService.checkDeviceIsRecording(imei);
        return JsonResponseUtil.succ(!isRecording);
    }

    /**
     * 获取录音状态
     * @param carId carId
     */
    @ApiOperation("获取录音状态")
    @ApiImplicitParam(name = "carId", value = "设备id", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/voice/getVoiceStatus")
    public JsonResult<VoiceStatusVo> getVoiceStatus(@ApiParam(value = "设备id", required = true) @RequestParam Long carId) {
        User user = getUser();
        String lang = user.getLang();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        VoiceStatusVo voiceStatusVo = remoteControlService.getVoiceStatus(carId, null, 2);
        return JsonResponseUtil.succ(voiceStatusVo);
    }

    @ApiOperation(value = "下发自定义指令", notes = "下发自定义指令")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "password", value = "当前登录用户的密码", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
    })
    @ApiResponse(code = 200, message = "返回数据为指令标识")
    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
    @RequiresPermissions("device:remote:control:custom")
    @PostMapping("/control/custom")
    public JsonResult<String> controlCustom(@RequestBody RemoteControl remoteControl, @RequestParam("password") String password) {
        TokenUser tokenUser = getTokenUser();
        String lang = tokenUser.getLang();
        Assert.notNull(password, DetailedErrorType.PARAM_IS_NULL);
        UserDto userDto = BeanUtil.copyToEntity(tokenUser, UserDto.class);
        userService.checkPassword(userDto, password);

        JsonResult<RemoteControlResDto> remoteControlResDtoJsonResult = doControlCustom(remoteControl, tokenUser);
        return JsonResponseUtil.of(remoteControlResDtoJsonResult, RemoteControlResDto::getSerNO);
    }

    @Override
    @PostMapping("/openApiControlCustom")
    public JsonResult<String> openApiControlCustom(@RequestBody RemoteRemoteControlCustomDto customDto) {
        RemoteControl remoteControl = BeanUtil.copyToEntity(customDto, RemoteControl.class);
        return controlCustom(remoteControl, customDto.getPassword());
    }

    /**
     * 执行自定义控制指令的核心逻辑
     * @param remoteControl 远程控制参数对象
     * @param user 当前操作的用户信息
     * @return 包含控制结果的JSON响应（含指令序列号）
     */
    private JsonResult<RemoteControlResDto> doControlCustom(RemoteControl remoteControl, TokenUser user) {
        String lang = user.getLang();
        Assert.notNull(remoteControl.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(remoteControl.getParamName(), DetailedErrorType.PARAM_IS_NULL);

        // 体验用户判断
        // userService.demoCheck(userDto);

        //判断用户是否有操作的权限
        authService.checkDeviceAuth(user, remoteControl.getCarId());

        //过滤敏感命令
        checkSensitive(user, remoteControl);

        remoteControl.setControlType(RemoteControlConstant.REMOTE_TYPE_CUSTOM);

        //设置发送指令用户信息
        remoteControl.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        remoteControl.setFkId(user.getUserId());
        remoteControl.setLang(user.getLang());

        CarDto carDto = carService.getByCarId(remoteControl.getCarId());
        if (carDto == null) {
            return JsonResponseUtil.fail(ErrorTranslateCode.CAR_NO_EXIST_ERROR);
        }
//
//        String onLine = redisService.get(RedisUtil.getTerHashId(carDto.getImei()), RedisConstant.REDIS_TER_ONLINE);
//        if (StringUtil.isBlank(onLine) || onLine.equals("0")) {
//            //设备离线
//            return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_OFF_LINE);
//        }

        RemoteControlResDto remoteControlResDto = remoteControlService.control(remoteControl);
        return JsonResponseUtil.succ(remoteControlResDto);
    }

        /**
         * 检查指令值是否包含 对应类型的敏感 关键字
         *
         * @author: saiuna
         * @Date: 2020/11/6  14:53
         */
	public void checkSensitive(TokenUser user, RemoteControl remoteControl) {
		String paramName = remoteControl.getParamName();

        if (UserConstant.SUPER_ADMIN_NUM.equals(user.getEntId())) {
            return;
        }
        // 如果为 SERVER# ，不做校验
        if(RemoteControlConstant.NOT_SENSITIVE_SERVER_QUERY.equals(paramName)){
            return;
        }
        MachineType machineType = machineTypeService.getByCarId(remoteControl.getCarId());
        if (machineType == null || StringUtil.isBlank(machineType.getSensitive())) {
            //无该类型时 默认过滤 SERVER *Q: *T:
            if (paramName.contains(RemoteControlConstant.SENSITIVE_Q) || paramName.contains(RemoteControlConstant.SENSITIVE_SERVER)
                    || paramName.contains(RemoteControlConstant.SENSITIVE_TRANSFER) || paramName.contains(RemoteControlConstant.SENSITIVE_GMNET)) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
        } else {
            String[] strs = machineType.getSensitive().split("\\|");
            for (String item : strs) {
                if (paramName.contains(item)) {
                    throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
                }
            }
        }
    }

    @ApiOperation(value = "查询控制结果", notes = "根据序列号和控制类型查询控制结果")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "serNO", value = "设备序列号", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class),
            @ApiImplicitParam(name = "controlType", value = "控制类型", required = true, dataType = "int", paramType = "query", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/getRes", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteRemoteControlReqDto> getRes(String serNO, Integer controlType) {
        TokenUser tokenUser = getTokenUser();
        //校验
        Assert.hasLength(serNO, DetailedErrorType.PARAM_IS_NULL);

        RemoteControl remoteControl = remoteControlService.getControlRes(serNO);
        if (remoteControl != null && controlType != null && !SELECT_CONTROL_TYPE.equals(controlType)) {
            remoteControl.setParamValue(null);
        }
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(remoteControl, RemoteRemoteControlReqDto.class));
    }

    @ApiOperation(value = "获取设备视频列表", notes = "根据设备序列号获取设备视频列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "serNO", value = "设备序列号", required = true, dataType = "String", paramType = "query", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/getVideoListRes", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteVideoResDto> getVideoListRes(@RequestParam("serNO") String serNO) {
        //校验
        Assert.hasLength(serNO, DetailedErrorType.PARAM_IS_NULL);
        VideoListResDto videoListResDto = remoteControlService.getVideoListRes(serNO);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(videoListResDto, RemoteVideoResDto.class));
    }

    /**
     * 根据设备型号查询指令列表
     * @param carId 车辆id
     * @param clientType 客户端类型
     * @return 指令列表
     */
    @GetMapping("/getNormalOrderList")
    @ApiOperation("根据设备型号查询指令列表")
    public JsonResult<List<OrderTypeVo>> getNormalOrderList(@ApiParam(value = "车辆id", required = true) @RequestParam Long carId,
                                                            @ApiParam(value = "客户端类型", required = true) @RequestParam ClientType clientType) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(clientType, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(remoteControlService.getNormalOrderList(tokenUser, carId, clientType));
    }

    /**
     * 根据设备型号查询录音指令
     *
     * @param carId      车辆id
     * @param clientType 客户端类型
     * @return 录音指令
     */
    @GetMapping("/getVoiceOrder")
    @ApiOperation("根据设备型号查询录音指令")
    public JsonResult<OrderResDto> getVoiceOrder(@ApiParam(value = "车辆id", required = true) @RequestParam Long carId,
                                                 @ApiParam(value = "客户端类型", required = true) @RequestParam ClientType clientType) {
        User user = getUser();

        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(clientType, DetailedErrorType.PARAM_IS_NULL);
        String langCode = LangConstant.getTransLanCode(user.getLang());
        return JsonResponseUtil.succ(remoteControlService.getVoiceOrder(langCode, carId, clientType));
    }

    /**
     * 根据指令id获取指令参数列表
     *
     * @param carId   车辆id
     * @param orderId 指令id
     * @return 指令参数列表
     */
    @GetMapping("/getOrderParameterList")
    @ApiOperation("根据指令id获取指令参数列表")
    public JsonResult<List<OrderParameterResDto>> getOrderParameterList(@ApiParam(value = "车辆id", required = true) @RequestParam Long carId,
                                                                        @ApiParam(value = "指令id", required = true) @RequestParam Long orderId) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(orderId, DetailedErrorType.PARAM_IS_NULL);
        String langCode = LangConstant.getTransLanCode(tokenUser.getLang());
        return JsonResponseUtil.succ(remoteControlService.getOrderParameterList(langCode, carId, orderId));
    }
    /**
     * 根据指令id和参数下发指令
     * @param orderParameterReqDto 指令参数
     * @return 指令白话文
     */
    @PostMapping("/sendOrder")
    @ApiOperation(value = "根据指令id和参数下发指令")
    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
    @FunctionVersionCheck(functionId = 1069, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<RemoteControlResDto> sendOrder(@ApiParam(value = "指令参数", required = true) @RequestBody OrderParameterReqDto orderParameterReqDto) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(orderParameterReqDto, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(orderParameterReqDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(orderParameterReqDto.getOrderId(), DetailedErrorType.PARAM_IS_NULL);
        RemoteControl order = remoteControlService.getOrder(orderParameterReqDto, tokenUser);
        return sendOrder(order, tokenUser);
    }

    /**
     * 根据指令id和参数发送指令
     * @param order 指令
     * @return 远程控制返参
     */
    private JsonResult<RemoteControlResDto> sendOrder(RemoteControl order, TokenUser user) {
        if (Objects.equals(order.getControlType(), RemoteControlConstant.REMOTE_TYPE_CUSTOM)) {
            return doControlCustom(order, user);
        } else if (Objects.equals(order.getControlType(), RemoteControlConstant.REMOTE_TYPE_VOICE)) {
            return JsonResponseUtil.of(voiceControl(order), serNo -> {
                RemoteControlResDto remoteControlResDto = new RemoteControlResDto();
                remoteControlResDto.setSerNO(serNo);
                return remoteControlResDto;
            });
        } else {
            return controls(order);
        }
    }

    @ApiOperation(value = "下发锁车门指令")
    @ApiImplicitParam(name = "controlLockDoorReqDto", value = "锁车门DTO参数", required = true)
    @PostMapping("/control/lockDoor")
    public JsonResult<RemoteControlResDto> lockDoorControl(@ApiParam(value = "锁车门参数", required = true) @RequestBody ControlLockDoorReqDto controlLockDoorReqDto) {
        User user = getUser();

        String lang = user.getLang();
        Assert.notNull(controlLockDoorReqDto.getIsLockDoor(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(controlLockDoorReqDto.getImei(), DetailedErrorType.PARAM_IS_NULL);
        controlLockDoorReqDto.setUserId(user.getUserId());
        controlLockDoorReqDto.setUserType(user.getUserType());
        return JsonResponseUtil.succ(remoteControlService.lockDoorControl(controlLockDoorReqDto));
    }

    @ApiOperation("批量指令发送，下发自定义指令")
    @OperationLog(module = BusinessType.REMOTE_CONTROL, action = OperationType.CONTROL)
    @PostMapping("/control/custom/list")
    public JsonResult<BatchControlResDto> controlCustomList(@RequestBody BatchControlReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();
        String lang = tokenUser.getLang();
        Assert.notNull(reqDto.getParamName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notEmptyCollect(reqDto.getImeiList(), DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(remoteControlService.controlCustomList(tokenUser, reqDto));
    }



    /**
     * V7 pro 设备唤醒
     */
    @ApiOperation("设备唤醒")
    @PostMapping("/videoWakeUp")
    public JsonResult<RemoteControlResDto> videoWakeUp(@RequestBody VideoWakeUpReqDto videoWakeUpReqVO) {
        TokenUser tokenUser = getTokenUser();

        Long carId = videoWakeUpReqVO.getCarId();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        CarDto car = carService.getByCarId(carId);
        if(Objects.isNull(car)){
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }

        //判断用户是否有操作的权限
        authService.checkDeviceAuth(tokenUser, carId);

        //封装指令
        RemoteControl remoteControl = new RemoteControl();
        remoteControl.setCarId(car.getCarId());
        remoteControl.setControlType(2);
        remoteControl.setParamName("$WAKEUP10");
        //设置发送指令用户信息
        remoteControl.setFkIdType(FkIdType.fromUserType(tokenUser.getUserType()));
        remoteControl.setFkId(tokenUser.getUserId());
        remoteControl.setLang(tokenUser.getLang());
        return JsonResponseUtil.succ(remoteControlService.control(remoteControl));
    }

}