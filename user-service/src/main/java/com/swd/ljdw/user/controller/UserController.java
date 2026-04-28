package com.swd.ljdw.user.controller;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.device.RemoteUserVo;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.*;
import com.swd.ljdw.base.core.annotation.InvalidateToken;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.LoginLogMsg;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.*;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.user.convertor.EnterpriseConvertor;
import com.swd.ljdw.user.convertor.UserConvertor;
import com.swd.ljdw.user.entity.dto.EnterpriseDto;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.UserCount;
import com.swd.ljdw.user.entity.dto.req.SudoReqDto;
import com.swd.ljdw.user.entity.dto.res.UserBaseInfoResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.business.CarUserBusiness;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUser;
import com.swd.ljdw.user.entity.pojo.query.GroupAuthVo;
import com.swd.ljdw.user.entity.pojo.query.UserListReq;
import com.swd.ljdw.user.entity.pojo.vo.UserVo;
import com.swd.ljdw.user.entity.vo.AccountEmailVo;
import com.swd.ljdw.user.entity.vo.AccountEnterpriseVo;
import com.swd.ljdw.user.entity.vo.ServiceProviderInfoVo;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.cocr.CustomizeUserService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.user.util.JacksonUtils;
import com.swd.ljdw.user.util.MD5PasswordUtil;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
//import com.zzc.treecache.pojo.inner.Group;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.util.*;

/**
 * 用户
 *
 * @author Leon
 * 2017年2月24日 下午5:51:05
 */
@Slf4j
@Api(tags = "用户")
@RestController
@RequestMapping(RemoteUserService.PATH)
public class UserController extends AbstractController implements RemoteUserService {
    @Autowired
    private UserService userService;
    @Autowired
    private SaasUserService saasUserService;
    @Autowired
    private CarService carService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private LoginLogService loginLogService;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserImageService userImageService;
    @Autowired
    private TreeRestructionService treeService;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mQProducerService;
    @Autowired
    private AutoLoginUserService autoLoginUserService;
    @Autowired
    private UserMsgPushRuleService userMsgPushRuleService;
    @Autowired
    private StructureService structureService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Value("${open.specific.userId:#{null}}")
    private String specificUserId;
    @Autowired
    private HttpServletRequest httpRequest;
    @Autowired
    private CustomizeUserService customizeUserService;
    @Autowired
    private UserPerfenceService userPerfenceService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private CarJoinUserService carJoinUserService;
    @Resource
    private MauUserQueryService userQueryService;


    /* 登录 */
    @ApiOperation(value = "登录", notes = "用户登录的接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "登录名", dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "password", value = "登录密码", dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "timeZoneSecond", value = "相对UTC时间毫秒数(默认东八区8x3600)", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "lang", value = "国家语言代码(默认简体中文)zh_CN/zh_HK", dataType = "String", dataTypeClass = String.class, paramType = "query")
    })
    @RequestMapping(value = "/login", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult<SaasUser> login(String name, String password, Integer timeZoneSecond, String lang, HttpServletRequest request) {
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
        String userAgent = CommonUtil.getHeader(request, CommonUtil.USER_AGENT);
        /** 区分pc端和app端登录 */
        String clientType = CommonUtil.getHeader(request, CommonUtil.CLIENT_TYPE);
        String userSource = CommonUtil.getHeader(request, CommonUtil.USER_SOURCE);
        String appVersion = CommonUtil.getHeader(request, CommonUtil.APP_VERSION);
        /** C端APP设备只允许登录C端 */
        JsonResult<SaasUser> saasUserJsonResult = saasUserService.commonLogin(name, password, timeZoneSecond, lang, userAgent, clientType, ip, userSource, appVersion);
        if (JsonResponseUtil.isFail(saasUserJsonResult.getRet())){
            return saasUserJsonResult;
        }
        SaasUser user = saasUserJsonResult.getData();
        // 删除定位监控列表缓存
        saasUserService.delTheLocationWatchlistCache(user);
        return JsonResponseUtil.succ(user);
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.user.api.User> loginApi(String name, String password, Integer timeZoneSecond, String lang, String ip, String userAgent, String clientType) {
        /** C端APP设备只允许登录C端 */
//        if (ImeiUtil.isImei(name)) {
//            CarDto carDto = carService.getByImei(name);
//            if (Objects.isNull(carDto)) {
//                throw new BaseException(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
//            }
//            Integer clientServiceStatus = carDto.getClientServiceStatus();
//            if (Objects.nonNull(clientServiceStatus) && clientServiceStatus != 0) {
//                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
//            }
//        }
        SaasUser user;
        try {
            user = saasUserService.login(name, password, timeZoneSecond, lang, userAgent, clientType, ip);
        } catch (BaseException e) {
            if (e.getErrorCode().equals(ErrorTranslateCode.INCORRECT_ACCOUNT_OR_PASSWORD.getErrorCode())) {
                throw new BaseException(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD);
            }
            throw e;
        }
        com.swd.ljdw.api.pojo.user.api.User userSaas = UserConvertor.INSTANCE.toUser(user);
        userSaas.setTimeZoneSecond(user.getTimeZone());
        return JsonResponseUtil.succ(userSaas);
    }

    @ApiOperation("快速登录")
    @PostMapping("/sudo")
    public JsonResult<SaasUser> sudo(@RequestBody SudoReqDto reqDto) {

        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(userService.sudo(tokenUser, reqDto));
    }

    // /**
    //  * 谷歌 是否可用 0可用 1不可用
    //  */
    @ApiOperation(value = "设置谷歌地图状态", notes = "谷歌地图状态，0可用，1不可用")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapStatus", value = "谷歌地图状态，0可用，1不可用", dataType = "String", dataTypeClass = String.class, paramType = "query")
    })
    @GetMapping("/mapStatus")
    public JsonResult mapStatus(String mapStatus) {
        TokenUser user = getTokenUser();
        Assert.hasLength(mapStatus, DetailedErrorType.PARAM_IS_NULL);
//        if (!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())){
//            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
        if(!mapStatus.equals("1") && !mapStatus.equals("0")){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        redisService.add(RedisConstant.MAP_STATUS,mapStatus);
        return JsonResponseUtil.succ();
    }
    /**
     * 获取用户token
     *
     * @param userId         用户id
     * @param timeZoneSecond 时区秒数
     * @param lang           语言
     * @param request        请求
     */
    @ApiOperation(value = "获取用户token")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "timeZoneSecond", value = "时区秒数", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "lang", value = "语言", dataType = "String", dataTypeClass = String.class),
    })
    @PostMapping("getToken")
    public JsonResult getToken(@RequestParam Long userId, Integer timeZoneSecond, String lang, HttpServletRequest request) {
        /** 时区秒数,相对于UTC时间 */
        if (timeZoneSecond == null) {
            timeZoneSecond = 8 * 3600;
        }
        /** 语言，默认简体中文 */
        if (lang == null) {
            lang = "zh_CN";
        }
        /** 登录日志 */
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            userAgent = "";
        }

        User user = userService.getToken(userId, timeZoneSecond, lang, ip, userAgent);

        /**查询用户头像信息*/
        UserImage userImage = userImageService.getByTypeAndId(user.getUserType(), user.getUserId());
        if (userImage != null) {
            user.setImageURL(userImage.getImageId());
        }
        return JsonResponseUtil.succ(user);
    }

    @ApiOperation("用户密码校验")
    @ApiImplicitParam(name = "password", value = "自身密码", required = true, dataType = "String", dataTypeClass = String.class)
    @PostMapping("/valid/password")
    public JsonResult<Boolean> validPassword(@RequestParam String password) {
        TokenUser user = getTokenUser();
        //单车
        if (UserConstant.USER_TYPE_CAR==user.getUserType()) {
            CarDto carDto = carService.getByCarId(user.getUserId());
            if (carDto == null || !MD5PasswordUtil.MD5(password).equalsIgnoreCase(carDto.getPassword())) {
                return JsonResponseUtil.succ(Boolean.FALSE);
            }
            return JsonResponseUtil.succ(Boolean.TRUE);
        }

        //虚拟用户
//        if (user.getUserFic() != null) {
//            UserFic byUserFicId = userFicService.getByUserFicId(user.getUserFic().getUserFicId());
//            if(byUserFicId==null || !MD5PasswordUtil.MD5(password).equals(byUserFicId.getPassword())){
//                return JsonResponseUtil.succ(Boolean.FALSE);
//            }
//            return JsonResponseUtil.succ(Boolean.TRUE);
//        }

        //普通账号
        Employee byUserId = saasUserService.getByUserId(user.getUserId());
        if(byUserId==null || !MD5PasswordUtil.MD5(password).equalsIgnoreCase(byUserId.getPassword())){
            return JsonResponseUtil.succ(Boolean.FALSE);
        }
        return JsonResponseUtil.succ(Boolean.TRUE);
    }

    /* 国际化参数设置 */
    @ApiOperation(value = "国际化设置")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "timeZoneSecond", value = "UTC偏移时间", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "lang", value = "语言", dataType = "String", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/setI18n", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult setI18n(String lang,@RequestHeader("accept-language") String headerLang) {
        TokenUser tokenUser = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(tokenUser);
        //单设备登录的用户，单独处理，返回菜单
        if (UserUtils.singleDevice(tokenUser)){
            return JsonResponseUtil.succ();
        }
        /** 语言，默认简体中文 */
        if (StringUtil.isBlank(headerLang) || lang == null) {
            lang = "zh_CN";
        } else {
            lang = StringUtil.isNotBlank(lang) ? lang : headerLang;
        }
        Employee employee = Employee.builder()
                .employeeId(tokenUser.getUserId())
                .lang(lang).build();
        employeeService.updateInfo(employee);

        // 删除缓存
        redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+1);
        redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+0);
        redisService.del(RedisConstant.MONITOR_GROUP_USER + objectDto.getObjectId()+":"+2);
        return JsonResponseUtil.succ();
    }

    /**
     * 获取用户信息
     *
     * @author: saiuna
     * @Date: 2020/9/16  10:16
     */
//    @RequiresPermissions("user:info")
    @ApiOperation(value = "获取用户信息")
    @RequestMapping(value = "/getUserInfo", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getUserInfo() {
        TokenUser user = getTokenUser();

        /**查询用户头像信息*/
        UserImage userImage = userImageService.getByTypeAndId(user.getUserType(), user.getUserId());
        if (userImage != null) {
            user.setImageUrl(userImage.getImageId());
        }

        //获取用户所属的角色列表
        Long roleId = userRoleService.getRoleId(user.getUserId());
        user.setRoleId(roleId);

        return JsonResponseUtil.succ(user);
    }

    /**
     * 仅获取用户个人信息不包含头像，及库存
     *
     * @author: saiuna
     * @Date: 2020/11/25  9:26
     */
    @ApiOperation("获取用户基本信息")
    @GetMapping("/info")
    public JsonResult<UserBaseInfoResDto> info() {
        // 目前JWT作为token，前端可以直接获取此数据，但为了避免后续修改实现方式，调用接口获取
        TokenUser user = getTokenUser();
        UserBaseInfoResDto userBaseInfoResDto = UserConvertor.INSTANCE.tokenUserToUserBaseInfoResDto(user);
        Integer userType = user.getUserType();
        switch (userType) {
            case UserConstant.USER_TYPE_SAAS:
                Enterprise enterpriseByEntId = enterpriseService.getEnterpriseByEntId(user.getEntId());
                if (Objects.isNull(enterpriseByEntId)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                userBaseInfoResDto.setImageUrl(enterpriseByEntId.getImageUrl());
                ResDto resDto = enterpriseService.get(user.getEntId());
                if (Objects.isNull(resDto)) {
                    throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
                }
                userBaseInfoResDto.setDisplayName(resDto.getEntName());
                break;
            case UserConstant.USER_TYPE_CAR:
                // 单设备登录时，userId是carId
                CarJoin carJoin = carJoinUserService.getByCarId(user.getUserId());
                userBaseInfoResDto.setMachineType(carJoin.getMachineType());
            case UserConstant.USER_TYPE_CLIENT:
                userBaseInfoResDto.setDisplayName(userBaseInfoResDto.getNickName());
                break;
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        // 查询tuserprefence表获取当前登录用户里程偏好设置 0.公里km 1.英里mi
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        Userperfence mileagePerfence = userPerfenceService.queryByUserIdAndPerfenceId(user.getUserId(), fkIdType, Preference.Mileage.ID);
        if (null == mileagePerfence){
            mileagePerfence = new Userperfence();
            // 没有值默认设置公里
            mileagePerfence.setPerfenceString(Preference.Mileage.KM);
            mileagePerfence.setUserName(user.getUserName());
            mileagePerfence.setFkId(user.getUserId());
            mileagePerfence.setFkIdType(fkIdType);
            mileagePerfence.setPerfenceId(Preference.Mileage.ID);
            // 添加到tuserprefence表中
            userPerfenceService.add(mileagePerfence);
        }
        userBaseInfoResDto.setMileageUnit(mileagePerfence.getPerfenceString());
        Userperfence timeFormatPerfence = userPerfenceService.queryByUserIdAndPerfenceId(user.getUserId(), fkIdType, Preference.TIME_FORMAT.ID);
        userBaseInfoResDto.setTimeFormat(Objects.isNull(timeFormatPerfence) ? Preference.TIME_FORMAT.DEFAULT_VALUE : timeFormatPerfence.getPerfenceString());
        return JsonResponseUtil.succ(userBaseInfoResDto);
    }


    /* 根据用户id查询 */
//    @RequiresPermissions("user:info")
    @ApiOperation(value = "根据用户ID查询用户信息", notes = "根据用户ID查询用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class, paramType = "query")
    })
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult getByUserId(Long userId) {
        TokenUser userToken = getTokenUser();
        TokenUser user = null;
        if (userId == null) {
            /** 兼容单车用户（Car） */
            if (UserUtils.singleDevice(userToken)) {
                user = userToken;
            }else if (Objects.equals(UserConstant.ACCOUNT_CUSTOMIZED_USER, userToken.getUserType())) {
                // 兼容定制化用户
                CustomizeUser customizeUser = customizeUserService.selectById(userToken.getUserId());
                user = BeanUtil.copyToEntity(customizeUser, TokenUser.class);
            }  else {
                user = BeanUtil.copyToEntity(userService.getByUserId(userToken.getUserId()), TokenUser.class);
            }
        } else {
            /** 权限判断 todo*/
            //authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, userId);
            /** 兼容单车用户（Car） */
            if (UserUtils.singleDevice(userToken)) {
                user = userToken;
            } else {
                user = BeanUtil.copyToEntity(userService.getByUserId(userId), TokenUser.class);
            }
        }
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        /** 设置设备总数和库存总数 */
        if (user != null && Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
            // todo 缓存数组改造
//            Group group = treeService.getGroupInfo(user.getUserId());
//            if (group != null) {
//                userVo.setAllCount(group.totalNode);
//                userVo.setUnderCount(group.nodes.length);
//            }
        }
        /**查询用户头像信息*/
//        UserImage userImage = userImageService.getByTypeAndId(userToken.getUserType(), userToken.getUserId());
        Enterprise enterpriseByEntId = enterpriseService.getEnterpriseByEntId(userToken.getEntId());
        if (enterpriseByEntId != null) {
            userVo.setImageURL(enterpriseByEntId.getImageUrl());
        }
        //校验 用户密码是否 123456
        if(MD5PasswordUtil.MD5("123456").equals(userVo.getPassword())){
            userVo.setVerifyPassword(1);
        }else{
            userVo.setVerifyPassword(0);
        }
        // 查询tuserprefence表获取当前登录用户里程偏好设置 0.公里km 1.英里mi
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        Userperfence userperfence = userPerfenceService.queryByUserIdAndPerfenceId(userToken.getUserId(), fkIdType, Preference.Mileage.ID);
        if (null == userperfence){
            userperfence = new Userperfence();
            // 没有值默认设置公里
            userperfence.setPerfenceString(Preference.Mileage.KM);
            userperfence.setUserName(userToken.getUserName());
            userperfence.setFkId(userToken.getUserId());
            userperfence.setFkIdType(fkIdType);
            userperfence.setPerfenceId(Preference.Mileage.ID);
            // 添加到tuserprefence表中
            userPerfenceService.add(userperfence);
        }
        userVo.setMileageUnit(userperfence.getPerfenceString());
        return JsonResponseUtil.succ(userVo);
    }

    @Override
    public JsonResult<RemoteUserVo> getByUserIdApi(TokenUser userToken, Long userId) {
        TokenUser user = null;
        if (userId == null) {
            /** 兼容单车用户（Car） */
            if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
                user = userToken;
            }else if (Objects.equals(UserConstant.ACCOUNT_CUSTOMIZED_USER, userToken.getUserType())) {
                // 兼容定制化用户
                CustomizeUser customizeUser = customizeUserService.selectById(userToken.getUserId());
                user = BeanUtil.copyToEntity(customizeUser, TokenUser.class);
            }  else {
                user = BeanUtil.copyToEntity(userService.getByUserId(userToken.getUserId()), TokenUser.class);
            }
        } else {
            /** 权限判断 todo*/
            //authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, userId);
            user = BeanUtil.copyToEntity(userService.getByUserId(userId), TokenUser.class);
        }
        UserVo userVo = new UserVo();
        BeanUtils.copyProperties(user, userVo);
        /** 设置设备总数和库存总数 */
        if (user != null && Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
            // todo 缓存数组改造
//            Group group = treeService.getGroupInfo(user.getUserId());
//            if (group != null) {
//                userVo.setAllCount(group.totalNode);
//                userVo.setUnderCount(group.nodes.length);
//            }
        }
        /**查询用户头像信息*/
//        UserImage userImage = userImageService.getByTypeAndId(userToken.getUserType(), userToken.getUserId());
        Enterprise enterpriseByEntId = enterpriseService.getEnterpriseByEntId(userToken.getEntId());
        if (enterpriseByEntId != null) {
            userVo.setImageURL(enterpriseByEntId.getImageUrl());
        }
        //校验 用户密码是否 123456
        if(MD5PasswordUtil.MD5("123456").equals(userVo.getPassword())){
            userVo.setVerifyPassword(1);
        }else{
            userVo.setVerifyPassword(0);
        }
        // 查询tuserprefence表获取当前登录用户里程偏好设置 0.公里km 1.英里mi
        Integer fkIdType = FkIdType.fromUserType(user.getUserType());
        Userperfence userperfence = userPerfenceService.queryByUserIdAndPerfenceId(userToken.getUserId(), fkIdType, Preference.Mileage.ID);
        if (null == userperfence){
            userperfence = new Userperfence();
            // 没有值默认设置公里
            userperfence.setPerfenceString(Preference.Mileage.KM);
            userperfence.setUserName(userToken.getUserName());
            userperfence.setFkId(userToken.getUserId());
            userperfence.setFkIdType(fkIdType);
            userperfence.setPerfenceId(Preference.Mileage.ID);
            // 添加到tuserprefence表中
            userPerfenceService.add(userperfence);
        }
        userVo.setMileageUnit(userperfence.getPerfenceString());
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(userVo, RemoteUserVo.class));
    }


    /* 根据用户id查询详细 */
//    @RequiresPermissions("user:info")
//    @ApiOperation(value = "获取用户以及旗下设备概览信息", notes = "用于替代 user/getDetailByUserId.do 接口，参数及返回的参数一致")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户id", required = false, dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
//            @ApiImplicitParam(name = "recursion", value = "是否包含下级，默认为true", required = false, dataType = "Boolean", dataTypeClass = Boolean.class, paramType = "query")
//    })
//    @RequestMapping(value = "/getDetailByUserId", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult getDetailByUserId(Long userId, Boolean recursion) {
//        /**增加默认包含下级*/
//        if (recursion == null) {
//            recursion = true;
//        }
//        User userToken = getUser();
//        User user = null;
//        if (userId == null) {
//            /** 兼容单车用户（Car） */
//            if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
//                user = userToken;
//            } else {
//                user = userService.getByUserId(userToken.getUserId());
//            }
//        } else {
//            /** 权限判断 */
//            authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, userId);
//            user = userService.getByUserId(userId);
//        }
//
//        UserVo userVo = new UserVo();
//        BeanUtils.copyProperties(user, userVo);
//
//        if (!UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
//            /** 设置设备总数和库存总数 */
//            //默认包含下级
//            if (recursion) {
//                Group group = treeService.getGroupInfo(user.getUserId());
//                if (group != null) {
//                    userVo.setAllCount(group.totalNode);
//                    userVo.setUnderCount(group.nodes.length);
//                }
//                /**获取在线数量*/
//                userVo.setOnlineCount(treeService.getGroupAttr(userVo.getUserId(), 24, true));
//
//                /**未激活数量*/
//                userVo.setNotActiveCount(userService.getNotActiveCount(userVo.getUserId()));
//                /**过期数量*/
//                userVo.setExpireCount(carService.queryExpireCarPageCount(userVo.getUserId(), true, 1, null, null, null));
//            } else {//获取当前组的数量
//
//                Map<Integer, CarGroupStat> carGroupStat = new HashMap<Integer, CarGroupStat>();
//                carGroupStat = treeService.statGroup(userId);
//                List<CarGroupStat> cgsList = new ArrayList<CarGroupStat>(carGroupStat.values());
//                Integer offineCount = 0;
//                Integer onlineCount = 0;
//                Integer notActiveCount = 0;
//                for (CarGroupStat cgs : cgsList) {
//                    offineCount += cgs.getOfflineCount();
//                    onlineCount += cgs.getOnlineCount();
//                    notActiveCount += cgs.getNotActiveCount();
//                }
//                Integer expireCount = carService.queryExpireCount(user.getUserId(), 1);
//                Integer allCount = offineCount + onlineCount + notActiveCount;
//
//                userVo.setExpireCount(expireCount);
//                userVo.setAllCount(allCount);
//                userVo.setOfflineCount(offineCount);
//                userVo.setOnlineCount(onlineCount);
//                userVo.setNotActiveCount(notActiveCount);
//            }
//        }
//
//        return JsonResponseUtil.succ(userVo);
//    }


    /**
     * 设备列表-车辆统计概览信息（与getCarStatusCount接口整合）
     * @param userId    目标用户id
     * @param recursion 是否包含下级
     */
//    @ApiOperation(value = "获取用户以及旗下设备概览信息(优化)", notes = "用于替代 user/getDetailByUserId.do 接口，参数及返回的参数一致")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户ID（选填）", required = false, paramType = "query", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "recursion", value = "是否递归查询旗下设备（选填，默认包含下级）", required = false, paramType = "query", dataType = "Boolean", dataTypeClass = Boolean.class)
//    })
//    @RequestMapping(value = "/getDeviceOview", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult<UserVo> getDeviceOview(Long userId, Boolean recursion) {
//        User user = getUser();
//        if (userId != null && !user.getUserId().equals(userId)) {
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, userId);
//            user = userService.getByUserId(userId);
//            if (user == null) {
//                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
//            }
//        }
//        return JsonResponseUtil.succ(structureService.getCarStatusCount(user, recursion, userId));
//    }


    /* 获取网页管理平台信息 */
//    @ApiOperation("获取网页管理平台信息")
//    @ApiImplicitParam(name = "targetUserId", value = "目标用户ID", required = true, dataType = "Long", dataTypeClass = Long.class)
//    @RequestMapping(value = "/getWebPlatfromInfo", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult getWebPlatfromInfo(Long targetUserId, HttpServletRequest request) {
//        User userToken = getUser();
//        Long userId = userToken.getUserId();
//
//        PlatformInfo platformInfo = new PlatformInfo();
//        if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
//            platformInfo.setAllCount(1);
//            platformInfo.setUnderCount(1);
//            log.warn(HttpClientUtil.getClientName(request) + "调用user/getWebPlatfromInfo.do接口，不支持单车用户");
//            return JsonResponseUtil.succ(platformInfo);
//        }
//
//        if (targetUserId != null && !userId.equals(targetUserId)) {
//            authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId);
//            userId = targetUserId;
//        }
//
//        platformInfo = userService.getWebPlatfromInfo(userId);
//
//        return JsonResponseUtil.succ(platformInfo);
//    }

    /* 获取风控网页管理平台信息 */
//    @ApiOperation(value = "获取风控网页管理平台信息", notes = "获取风控网页管理平台信息")
//    @RequestMapping(value = "/getWebFKPlatfromInfo",method = {RequestMethod.POST,RequestMethod.GET})
//    public JsonResult getWebFKPlatfromInfo(HttpSession session, HttpServletRequest request, HttpServletResponse response) {
//        User userToken = getUser();
//
//        FKPlatformInfo fKPlatformInfo = new FKPlatformInfo();
//        if (UserConstant.ACCOUNT_CAR.equals(userToken.getUserType())) {
//            log.warn(HttpClientUtil.getClientName(request) + "调用user/getWebFKPlatfromInfo.do接口，不支持单车用户");
//            return JsonResponseUtil.succ(fKPlatformInfo);
//        }
//        fKPlatformInfo = userService.getWebFKPlatfromInfo(userToken.getUserType(), userToken.getUserId());
//
//        return JsonResponseUtil.succ(fKPlatformInfo);
//    }

    /* 根据父id分页查询 */
//    @ApiOperation(value = "根据父id分页查询", notes = "根据父id分页查询用户信息")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "parentId", value = "父id", dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
//            @ApiImplicitParam(name = "rowCount", value = "每页数据条数", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query"),
//            @ApiImplicitParam(name = "pageNO", value = "当前页码", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query")
//    })
//    @RequestMapping(value = "/getByParentIdPage", method = {RequestMethod.GET,RequestMethod.POST})
//    public JsonResult getByParentIdPage(Long parentId, Integer rowCount, Integer pageNO, HttpSession session, HttpServletRequest request, HttpServletResponse response) {
//        User userToken = getUser();
//        if (parentId == null) {
//            parentId = userToken.getUserId();
//        }
//        if (rowCount == null) {
//            rowCount = 20;
//        }
//        if (pageNO == null) {
//            pageNO = 1;
//        }
//
//
//        /** 总数 */
//        Integer count = userService.queryByParentIdPageCount(parentId);
//
//        List<User> users = new ArrayList<>(rowCount + 1);
//        List<UserVo> userVoList = new ArrayList<>(rowCount + 1);
//
//        if (count > 0) {
//            users.addAll(userService.queryByParentIdPage(parentId, rowCount, pageNO));
//
//            /**查询直属数量*/
//            for (User user : users) {
//                UserVo vo = new UserVo();
//                BeanUtils.copyProperties(user, vo);
//                Group groups = treeService.getGroupInfo(user.getUserId());
//                vo.setUnderCount(groups.nodes.length);
//                vo.setAllCount(groups.totalNode);
//                userVoList.add(vo);
//            }
//        }
//
//        JsonResult result = JsonResponseUtil.succ(userVoList);
//        result.setTotal(count);
//
//        return result;
//    }


    /* 根据父id导出 */
//    @ApiOperation("根据父id导出")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "parentId", value = "父id", dataType = "Long", dataTypeClass = Long.class)
//    })
//    @Deprecated
//    @RequestMapping(value = "/exportByParentId",method = {RequestMethod.POST,RequestMethod.GET})
//    public void exportByParentId(Long parentId, HttpSession session, HttpServletRequest request, HttpServletResponse response) {
//        User userToken = getUser();
//        if (parentId == null) {
//            parentId = userToken.getUserId();
//        }
//
//        List<User> users = userService.getByParentId(parentId);
//
//        /*导出标题,国际化*/
//        List<String[]> result = new ArrayList<String[]>();
//        String lang = userToken.getLang().toUpperCase();
//        if (lang.contains("CN")) {
//            String[] titiles = {"客户名称", "账号", "联系人", "电话", "设备数量"};
//            result.add(titiles);
//        } else if (lang.contains("HK") || lang.contains("TW")) {
//            String[] titiles = {"客戶名稱", "帳號", "聯系人", "電話", "設備數量"};
//            result.add(titiles);
//        } else {
//            String[] titiles = {"Customer Name", "Account", "Contact", "Tel/Mob", "Device Amount"};
//            result.add(titiles);
//        }
//
//        /**数据导出*/
//        if (users.size() > 0) {
//            for (User user : users) {
//                /**获取直属数量*/
//                Group groups = treeService.getGroupInfo(user.getUserId());
//                String[] paramArray = {user.getName(), user.getUserName(), user.getLinkMan(), user.getLinkPhone(), String.valueOf(groups.nodes.length)};
//                result.add(paramArray);
//            }
//        }
//
//        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
//
//        UserListReq req = new UserListReq();
//        req.setTargetUserId(parentId);
//       this.export(req, response);
//    }

    /* 获取直属子代理商 */
/*    @ApiOperation(value = "获取直属子代理商")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "parentId", value = "父代理商ID", dataType = "Long", dataTypeClass = Long.class)
    })
    @RequestMapping(value = "/getByParentId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getByParentId(Long parentId) {

        User userToken = getUser();

        if (parentId == null) {
            parentId = userToken.getUserId();
        } else {
            *//** 权限判断 *//*
            treeService.GroupAuthCheck(userToken.getUserId(), parentId);
        }

        List<User> users = userService.getByParentId(parentId);

        return JsonResponseUtil.succ(users);
    }*/

    @ApiOperation("判断用户是否属于指定供应商")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "parentIds", value = "父级id", required = false, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "subId", value = "子级id（默认值为当前用户id）", required = false, dataType = "Long", dataTypeClass = Long.class)
    })
    @Deprecated
    @RequestMapping(value = "/groupAuthCheck", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult groupAuthCheck(String parentId, Long subId) {
        User userToken = getUser();
        Assert.hasLength(parentId, DetailedErrorType.PARAM_IS_NULL);

        if (subId == null) {
            subId = userToken.getUserId();
        } else {//登录用户是否有权限控制subId
            treeService.groupAuthCheck(userToken.getUserId(), subId);
        }

        List<Long> pIds = StringUtil.getLongList(parentId);
        Boolean result = false;
        for (Long pId : pIds) {
            User userDB = userService.getByUserId(pId);
            if (userDB == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            result = treeService.GroupAuthCheck(pId, subId);
            if (result != null && result) {
                break;
            }
        }

        return JsonResponseUtil.succ(result);
    }


    /**
     * 判断用户是否属于指定供应商 且共享key --- 简化版（前端需要根据用户所在（国内/国外/测试线来分别发送请求））
     *
     * @param authVo
     * @author: saiuna
     * @Date: 2020/11/23  10:10
     * @see GroupAuthVo
     */
    @ApiOperation("判断用户是否属于指定供应商")
    @ApiImplicitParam(name = "GroupAuthVo", value = "上下级", required = true, dataType = "GroupAuthVo", dataTypeClass = GroupAuthVo.class)
    @Deprecated
    @PostMapping("/groupAuthChecks")
    public JsonResult groupAuthCheck(@RequestBody GroupAuthVo authVo) {
        Boolean authCheck = userService.groupAuthCheck(authVo, getUser());
        return JsonResponseUtil.succ(authCheck);
    }

    /**
     * 添加用户
     *
     * @deprecated
     */
//    @ApiOperation(value = "添加用户")
//    @ApiImplicitParam(name = "user", value = "用户信息", dataType = "User", dataTypeClass = User.class)
////    @RequiresPermissions("user:add")
//    @RequestMapping(value = "/add", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult add(User user) {
//        User userToken = getUser();
//        /* 校验 */
//        String lang = userToken.getLang();
//        Assert.hasLength(user.getUserName(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(user.getUserType(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(user.getParentId(), DetailedErrorType.PARAM_IS_NULL);
//        Assert.hasLength(user.getName(),  DetailedErrorType.PARAM_IS_NULL);
//        Assert.hasLength(user.getPassword(), DetailedErrorType.PARAM_IS_NULL);
//
//        //只有超级管理员才能添加 管理员类型账号
//        if (UserConstant.ACCOUNT_ADMIN.equals(user.getUserType()) && !userToken.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
//            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        //不能以imei号作为账号
//        Boolean isImei = ImeiUtil.isImei(user.getUserName());
//        if (isImei) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
//        }
////        if (user.getPassword())
//        boolean valid = ValidatorUtils.checkPassword(user.getPassword());
//        if (!valid) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
//        }
//        user.setPassword(MD5PasswordUtil.MD5(user.getPassword()));
//
//        if (user.getLinkMan() == null) {
//            user.setLinkMan("");
//        }
//        if (user.getLinkPhone() == null) {
//            user.setLinkPhone("");
//        }
//        if (user.getEmail() == null) {
//            user.setEmail("");
//        }
//        if (user.getAddress() == null) {
//            user.setAddress("");
//        }
//        if (user.getRechargeURL() == null) {
//            user.setRechargeURL("");
//        }
//        if (user.getRemark() == null) {
//            user.setRemark("");
//        }
//        if (user.getSubAlarm() == null) {
//            user.setSubAlarm(false);
//        }
//        if (user.getMajor() == null) {
//            user.setMajor(false);
//        }
//
//        if (user.getMobileNumbers() == null) {
//            user.setMobileNumbers("");
//        }
//        if (user.getPostcode() == null) {
//            user.setPostcode("");
//        }
//        if (user.getLang() == null) {
//            user.setLang(lang);
//        }
//
////        List<String> illegalParams = new ArrayList<>();
////        if (!ValidatorUtils.isUsername(user.getUserName())) {
////            illegalParams.add("userName");
////        }
////        if (!ValidatorUtils.isEmail(user.getEmail())) {
////            illegalParams.add("email");
////        }
////        //只能选一个角色 - 需求 用户 1  —————— 1 角色
////        if (CollectionUtils.isNotEmpty(user.getRoleIds()) && user.getRoleIds().size() > 1) {
////            illegalParams.add("role");
////        }
////        if (illegalParams.size() > 0) {
////            return JsonResponseUtil.fail(UserErrorType.PARAMETER_ERROR, lang, new HMapUtils().put("illegalParams", illegalParams));
////        }
//
//
//        /** 判断用户名称是否存在 */
//        User userDB = userService.getByName(user.getUserName());
//        if (userDB != null) {
//            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
//        }
//        /**虚拟账号中也不能存在*/
////        UserFic userFicDB = userFicService.getByName(user.getUserName());
////        if (userFicDB != null) {
////            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
////        }
//
//        userService.insert(user);
//        //添加默认的推送规则
//        userMsgPushRuleService.addDefaultMsgPush(user);
//        return JsonResponseUtil.succ(user);
//    }

    /* 更新用户 */
//    @ApiOperation("更新用户")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "user", value = "用户表", dataType = "User", dataTypeClass = User.class)
//    })
////    @RequiresPermissions("user:update")
//    @RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult update(User user) {
//        User userToken = getUser();
//
//        String lang = userToken.getLang();
//        if (user.getUserId() == null) {
//            user.setUserId(userToken.getUserId());
//        } else if (!userToken.getUserId().equals(user.getUserId())){
//            /** 权限判断 */
//            treeService.groupAuthCheck(userToken.getUserId(), user.getUserId());
//            User userDB = userService.getByUserId(user.getUserId());
//            if (userDB == null) {
//                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//            }
//        }
//
//        /** 体验用户判断 */
//        userService.demoCheck(userToken);
//        //不能修改自身的用户类型
//        if (user.getUserType() != null && user.getUserId().equals(userToken.getUserId())) {
//            user.setUserType(null);
//        }
//
//        //只有超级管理员才能添加 管理员类型账号
//        if (user.getUserType() != null) {
//            if (UserConstant.ACCOUNT_ADMIN.equals(user.getUserType()) && !userToken.getParentId().equals(UserConstant.ADMIN_PARENT_ID)){
//                return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
//            }
//            user.setUserType(user.getUserType());
//        }
//        if (user.getAvailable() != null) {
//            user.setAvailable(user.getAvailable());
//        }
//
//
//        /** 用户名 */
//        if (user.getName() != null && user.getName().length() > 50) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
//        }
//        /**是否专业用户，本人不能编辑*/
//        if (user.getMajor() != null && !userToken.getUserId().equals(user.getUserId())) {
//            /**上级才能对下级进行修改*/
//
//            /**上级如果关闭，级联关闭所有子代理商的开关(管理员无效)*/
//            if (user.getMajor() == false && !userToken.getUserType().equals(UserConstant.ACCOUNT_ADMIN)) {
//                List<Long> userIds = userService.getAllChildId(user.getUserId());
//                if (userIds.size() > 0) {
//                    userService.updateMajorBatch(userIds);
//                }
//            }
////            userDB.setMajor(user.getMajor());
//        }
//
//        userService.updateSelective(user);
//
//        return JsonResponseUtil.succ(userService.getByUserId(user.getUserId()));
//    }


    /* 删除用户 */
//    @ApiOperation(value = "删除用户", notes = "根据用户id删除用户")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query")
//    })
////    @RequiresPermissions("user:delete")
//    @RequestMapping(value = "/del", method = {RequestMethod.GET,RequestMethod.POST})
//    public JsonResult del(Long userId) {
//        User userToken = getUser();
//        /* 校验 */
//        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
//
//        if (getUserId().equals(userId)) {
//            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
//        }
//
//        /** 体验用户判断 */
//        userService.demoCheck(userToken);
//
//        /** 查询用户是否存在 */
//        User user = userService.getByUserId(userId);
//        if (user == null) {
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//        //不能删除系统管理员
//        if (UserConstant.ADMIN_PARENT_ID.equals(user.getParentId())) {
//            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//
//        /** 权限判断 */
//        authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), user.getUserType(), user.getUserId());
//
//        /** 判断是否有下级代理商 */
//        List<User> childUsers = userService.getByParentId(userId);
//        if (childUsers.size() > 0) {
//            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
//        }
//
//        /**判断是否有直属车辆*/
//        List<CarDto> carDtos = carService.getByUserId(userId);
//        if (carDtos.size() > 0) {
//            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
//        }
//
//        userService.del(userId, user.getParentId());
//
//        /** 删除redis数据 */
//        tokenService.clearToken(user.getUserType(), user.getUserId());
//        userMsgPushRuleService.deleteMsgPush(userId);
//        return JsonResponseUtil.succ();
//    }

    /* 修改密码 */
    @InvalidateToken
    @ApiOperation("修改密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "oldPassword", value = "旧密码", required = false, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "newPassword", value = "新密码", required = false, dataType = "String", dataTypeClass = String.class)
    })
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/updatePsw")
    @Override
    public JsonResult<Void> updatePsw(@RequestParam String oldPassword, @RequestParam String newPassword) {
        TokenUser userToken = UserContextHolder.getCurrentUser().get();

        /** 体验用户判断 todo*/
        //userService.demoCheck(userToken);
        //todo 虚拟用户
        /*if (userToken.getUserFic() != null) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }*/

        boolean valid = ValidatorUtils.checkPassword(newPassword);
        if (!valid) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }

        /** 判断是用户，还是单车 */
        if (userToken.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            CarDto carDto = carService.getByCarId(userToken.getUserId());
            if (!MD5PasswordUtil.MD5(oldPassword).equalsIgnoreCase(carDto.getPassword())) {
                throw new BaseException(ErrorTranslateCode.PASSWORD_ERROR);
            }
            carService.resetPsw(userToken.getUserId(), newPassword);
        } else {
            Employee employee = employeeService.selectByEmployeeId(userToken.getUserId());
            if (!MD5PasswordUtil.MD5(oldPassword).equalsIgnoreCase(employee.getPassword())) {
                throw new BaseException(ErrorTranslateCode.PASSWORD_ERROR);
            }
            employeeService.updatePsw(employee.getEmployeeId(), MD5PasswordUtil.MD5(newPassword));
        }
        //todo 怎么清除登录的token?
        tokenService.clearToken(httpRequest.getHeader("token"));
        return JsonResponseUtil.succ();
    }

    /* 重置密码 */
//    @InvalidateToken
//    @ApiOperation("重置密码")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "type", value = "类型", dataType = "Integer", dataTypeClass = Integer.class),
//            @ApiImplicitParam(name = "id", value = "id", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "password", value = "密码", dataType = "String", dataTypeClass = String.class)
//    })
////    @RequiresPermissions("user:reset:password")
//    @RequestMapping(value = "/resetPsw", method = {RequestMethod.POST,RequestMethod.GET})
//    public JsonResult resetPsw(Integer type, Long id, String password) {
//        User userToken = getUser();
//        /* 校验 */
//        Assert.notNull(type, DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL);
//        Assert.hasLength(password, DetailedErrorType.PARAM_IS_NULL);
//
//        /** 权限判断 */
//        authService.authUserOperaCar(userToken.getUserType(), userToken.getUserId(), type, id);
//        // 虚拟账号不能重置关联主账号的密码
//        if (Objects.nonNull(userToken.getUserFic()) && Objects.equals(userToken.getUserId(), id)) {
//            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//        }
//
//        userService.updatePsw(id, password);
//        //重置密码   重置那个人的token清空
//        String redisToken = "";
//        if (Objects.equals(type, UserConstant.ACCOUNT_CAR)) {
//            String redisCar = redisService.get(RedisConstant.REDIS_TOKEN_CAR + id);
//            if (StringUtil.isNotBlank(redisCar)) {
//                CarDto carDto = JSON.parseObject(redisCar, CarDto.class);
//                redisToken = carDto.getToken();
//            }
//        } else if (Objects.equals(type, UserConstant.ACCOUNT_USER) ||
//                Objects.equals(type, UserConstant.ACCOUNT_AGENT) ||
//                Objects.equals(type, UserConstant.ACCOUNT_ADMIN)) {
//            String redisUser = redisService.get(RedisConstant.REDIS_TOKEN_USER + id);
//            if (StringUtil.isNotBlank(redisUser)) {
//                User user = JSON.parseObject(redisUser, User.class);
//                redisToken = user.getToken();
//            }
//        }
//        if (StringUtil.isNotBlank(redisToken)) {
//            tokenService.clearToken(redisToken);
//        }
//
//        return JsonResponseUtil.succ();
//    }

    /* 根据用户名查询用户 */
//    @ApiOperation(value = "根据用户名查询用户", notes = "根据用户名查询用户")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "name", value = "客户名称", dataType = "String", dataTypeClass = String.class, paramType = "query")
//    })
//    // todo shiro
////    @RequiresPermissions("user:list")
//    @RequestMapping(value = "/queryTop1ByName", method = {RequestMethod.POST, RequestMethod.GET})
//    public JsonResult queryTop1ByName(String name) {
//        User userToken = getUser();
//        /* 校验 */
//        Assert.hasLength(name, DetailedErrorType.PARAM_IS_NULL);
//
//        User user = userService.queryTop1ByName(userToken.getUserId(), name);
//
//        return JsonResponseUtil.succ(user);
//    }

    @ApiOperation("获取服务商信息")
    @RequestMapping(value = "/getParentEnterpriseInfo", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<ServiceProviderInfoVo> getParentEnterpriseInfo() {
        ResDto parentEnt = enterpriseService.getParentEnt(getTokenUser(), null);
        return Objects.isNull(parentEnt) ? JsonResponseUtil.succ() : JsonResponseUtil.succ(EnterpriseConvertor.INSTANCE.resDtoToServiceProviderInfoVo(parentEnt));
    }

    //获取车辆归属用户的最近的经销商
    @ApiOperation("获取车辆归属用户的最近的经销商")
    @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/getRecentAgentByCarId")
    public JsonResult<ServiceProviderInfoVo> getRecentAgentByCarId(@RequestParam Long carId) {
        if (carId <= 0) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        CarDto carDto = carService.getByCarId(carId);
        if (carDto == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        ServiceProviderInfoVo serviceProviderInfoVo = new ServiceProviderInfoVo();
        EnterpriseDto enterpriseDto = enterpriseService.getParentDistributorEnterpriseInfo(carDto.getEntId());
        if (Objects.isNull(enterpriseDto)){
            //无父级组织，返回当前组织
            Enterprise enterprise = enterpriseService.getEnterpriseByEntId(carDto.getEntId());
            serviceProviderInfoVo.setName(enterprise.getEntName());
            serviceProviderInfoVo.setPhone(enterprise.getPhone());
            serviceProviderInfoVo.setEmail(enterprise.getEmail());
            serviceProviderInfoVo.setAddress(enterprise.getAddress());
            serviceProviderInfoVo.setLinkMan(enterprise.getLinkMan());
            return JsonResponseUtil.succ(serviceProviderInfoVo);
        }
        serviceProviderInfoVo.setName(enterpriseDto.getEntName());
        serviceProviderInfoVo.setPhone(enterpriseDto.getPhone());
        serviceProviderInfoVo.setEmail(enterpriseDto.getEmail());
        serviceProviderInfoVo.setAddress(enterpriseDto.getAddress());
        serviceProviderInfoVo.setLinkMan(enterpriseDto.getLinkMan());
        return JsonResponseUtil.succ(serviceProviderInfoVo);
    }

    /**
     * 划拨用户
     *
     * @param userId
     * @param targetUserId
     * @return
     */
//    @ApiOperation("转移用户")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "被转移用户id", required = false, dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "targetUserId", value = "转移父级id", required = false, dataType = "Long", dataTypeClass = Long.class)
//    })
////    @RequiresPermissions("user:transfer")
//    @RequestMapping(value = "/tranUser", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult tranUser(Long userId, Long targetUserId) {
//        User userToken = getUser();
//        /* 校验 */
//        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
//        //获取转移以前的上级
//        List<User> byParentId = userService.getByParentId(userId);
//        userService.tranUser(userToken.getUserId(), userId, targetUserId);
//
//
//
//        return JsonResponseUtil.succ();
//    }

    /**
     * 批量划拨用户
     *
     * @param userIds
     * @param targetUserId
     * @return
     */
//    @ApiOperation("批量转移客户")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userIds", value = "需要转移的客户id", required = false, dataType = "String", dataTypeClass = String.class),
//            @ApiImplicitParam(name = "targetUserId", value = "转移目标客户", required = false, dataType = "Long", dataTypeClass = Long.class)
//    })
////    @RequiresPermissions("user:transfer")
//    @RequestMapping(value = "/tranUserBatch", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult tranUserBatch(String userIds, Long targetUserId) {
//        User userToken = getUser();
//        /* 校验 */
//        Assert.hasLength(userIds, DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
//
//        List<Long> userIdArray = StringUtil.getLongList(userIds);
//
//        if (userIdArray.size() > 0) {
//            for (Long userId : userIdArray) {
//                userService.tranUser(userToken.getUserId(), userId, targetUserId);
//            }
//        }
//
//        return JsonResponseUtil.succ();
//    }

    /* 心跳 */
    @ApiOperation(value = "心跳检测", notes = "返回'成功'")
    @RequestMapping(value = "/heartbeat", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult heartbeat() {
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "心跳检测v2", notes = "返回'成功'")
    @RequestMapping(value = "/v2/heartbeat", method = {RequestMethod.GET, RequestMethod.POST})
    public String heartbeatv2() {
        return "success";
    }

    /**
     * 获取服务器时间
     * 请求时间T1（时间戳）
     * 服务器收到请求时间T2（时间戳）
     * 服务器返回请求时间T3（时间戳）
     */
    @GetMapping("/getServerTime")
    public JsonResult<Map<String, Object>> getServerTime(Long clientTime) {
        return JsonResponseUtil.succ(userService.getServerTime(clientTime));
    }

//    @ApiOperation(value = "修改用户状态", notes = "修改用户状态")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "targetUserId", value = "目标用户id", dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
//            @ApiImplicitParam(name = "isAvailable", value = "是否可用", dataType = "Boolean", dataTypeClass = Boolean.class, paramType = "query"),
//            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class, paramType = "query")
//    })
//    @RequestMapping(value = "/setStatus", method = {RequestMethod.POST, RequestMethod.GET})
//    public JsonResult setStatus(Long targetUserId, Boolean isAvailable, Long userId) {
//        User usertoken = getUser();
//
//        Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
//        Assert.notNull(isAvailable, DetailedErrorType.PARAM_IS_NULL);
//
//        if (userId == null) {
//            userId = usertoken.getUserId();
//        }
//
//        User user = userService.getByUserId(userId);
//        User targetUser = userService.getByUserId(targetUserId);
//
//        /**判断是否有操作权限*/
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), targetUser.getUserType(), targetUserId);
//
//        userService.updateuser(targetUserId, isAvailable);
//
//        return JsonResponseUtil.succ();
//    }

//    @ApiOperation(value = "获取用户状态")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "userId", value = "用户id", dataType = "Long", dataTypeClass = Long.class),
//            @ApiImplicitParam(name = "targetUserId", value = "目标用户id", required = true, dataType = "Long", dataTypeClass = Long.class)
//    })
//    @RequestMapping(value = "/getUserStatus", method = {RequestMethod.GET, RequestMethod.POST})
//    public JsonResult getUserStatus(Long userId, Long targetUserId) {
//
//        User userToken = getUser();
//
//        Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
//
//        if (userId == null) {
//            userId = userToken.getUserId();
//        }
//        User user = userService.getByUserId(userId);
//        User targetUser = userService.getByUserId(targetUserId);
//
//        /**判断是否有操作权限*/
//        authService.authUserOperaCar(user.getUserType(), user.getUserId(), targetUser.getUserType(), targetUserId);
//
//        return JsonResponseUtil.succ(targetUser.getAvailable());
//    }

    @ApiOperation(value = "自动登录V2", notes = "使用accessToken自动登录用户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "accessToken", value = "访问令牌", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "loginName", value = "登录名", dataType = "String", dataTypeClass = String.class)
    })
    @PostMapping("/v2/autoLogin")
    public JsonResult<SaasUser> autoLoginV2(String accessToken,String loginName, HttpServletRequest request) {

        String entIdStr = redisService.get(accessToken);

        if (!StringUtils.hasText(entIdStr)) {
            return JsonResponseUtil.fail(DetailedErrorType.LOGIN_ERROR);
        }
        //修改成使用用户登录名做登录
        Employee employee  = employeeService.getByUserName(loginName);
        if (Objects.isNull(employee)) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long entId = Long.valueOf(entIdStr);
        Enterprise employeeEnt = enterpriseService.getEnterpriseByEntId(employee.getEntId());
        
        
        if (!entId.equals(employee.getEntId())){
            //不是该商户，则查看是否是他的下级用户
            if (employeeEnt == null || !Arrays.asList(employeeEnt.getParentLink().split("\\.")).contains(entIdStr)) {
                return JsonResponseUtil.fail(DetailedErrorType.LOGIN_ERROR);
            }
        }
        // 校验用户的组织是否是可用状态
        if (!Objects.equals(employeeEnt.getStatus(), EnterpriseConstant.EntStatus.ENABLE.getCode())) {
            throw new BaseException(DetailedErrorType.USER_DISABLE);
        }
        
        SaasUser user = BeanUtil.copyToEntity(employee, SaasUser.class);
        user.setUserType(UserConstant.USER_TYPE_SAAS);
        user.setUserId(employee.getEmployeeId());
        user.setEntId(employee.getEntId());
        user.setEntType(employeeEnt.getEntType());
        Long roleId = userRoleService.getRoleId(user.getUserId());
        Long deptId = departmentService.getDeptIdByEmployeeId(user.getUserId());
        user.setImageUrl(employeeEnt.getImageUrl());
        user.setDeptId(deptId);
        user.setBuzType(Objects.equals(employeeEnt.getEntType(), EnterpriseEnum.SERVICE_PROVIDER.getEntType()) ? UserConstant.USER_BUZ_TOC:UserConstant.USER_BUZ_TOB);
        user.setRoleId(roleId);
        user.setRootEntEmployee(Objects.equals(employeeEnt.getParentId(), EnterpriseConstant.ROOT_PARENT_ID));
        
        user.setPassword(null);
        user.setClientType(ClientTypeConstant.getClientType(ClientTypeConstant.PC));
        /*设置客户端语言*/
        user.setLang("cn");
        String jwtToken = JwtUtil.createJWT(JacksonUtils.getBeanToJson(user));
        user.setToken(jwtToken);
        autoLoginUserService.setAutoLoginParentUser(String.valueOf(user.getUserId()), entIdStr);

        /** 登陆日志 */
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            userAgent = "";
        }
        LoginLogMsg loginLog = new LoginLogMsg();
        loginLog.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        loginLog.setFkId(user.getUserId());
        loginLog.setIp(ip);
        loginLog.setAgent(userAgent);
        loginLog.setEntId(user.getEntId());
        loginLogService.insert(loginLog);
        String mapStatus=redisService.get(RedisConstant.MAP_STATUS);
        user.setMapStatus(mapStatus!=null?mapStatus:MapConstant.MAPSTATUS_YES);

        // 使access_token失效
        redisService.del(accessToken);

        return JsonResponseUtil.succ(user);
    }

    @ApiOperation(value = "自动登录", notes = "使用accessToken自动登录用户")
    @ApiImplicitParam(name = "accessToken", value = "访问令牌", dataType = "String", dataTypeClass = String.class)
    @PostMapping("/autoLogin")
    public JsonResult autoLogin(String accessToken, HttpServletRequest request) {
        String userId = redisService.get(accessToken);
        if (!StringUtils.hasText(userId)) {
            return JsonResponseUtil.fail(DetailedErrorType.LOGIN_ERROR);
        }
        User user = userService.getByUserId(Long.valueOf(userId));
        if (Objects.isNull(user)) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        user.setTimeZoneSecond(8 * 3600);
        user.setLang("zh_CN");
        String token = StringUtil.getUUID();
        user.setToken(token);
        tokenService.setUser(token, user, true);

        /**查询用户头像信息*/
        UserImage userImage = userImageService.getByTypeAndId(user.getUserType(), user.getUserId());
        if (userImage != null) {
            user.setImageURL(userImage.getImageId());
        }

        /** 登陆日志 */
        String ip = request.getHeader("X-Real-IP");
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            userAgent = "";
        }
        LoginLogMsg loginLog = new LoginLogMsg();
        loginLog.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        loginLog.setFkId(user.getUserId());
        loginLog.setIp(ip);
        loginLog.setAgent(userAgent);
        loginLog.setEntId(user.getEntId());
        loginLogService.insert(loginLog);
        String mapStatus=redisService.get(RedisConstant.MAP_STATUS);
        user.setMapStatus(mapStatus!=null?mapStatus:MapConstant.MAPSTATUS_YES);

        // 使access_token失效
        redisService.del(accessToken);

        return JsonResponseUtil.succ(user);
    }

    /**
     * 退出登录
     *
     * @return
     */
    @ApiOperation("用户登出接口")
    @GetMapping("/logout")
    public JsonResult logout(HttpServletRequest request) {
        // 如果用户是免登录用户，不允许登出
        String userToken = request.getHeader("token");
        User user = tokenService.getUser(userToken);
        if (Objects.nonNull(user) && autoLoginUserService.validAutoLoginUser(userToken)) {
            return JsonResponseUtil.fail(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        tokenService.clearToken(userToken);
        return JsonResponseUtil.succ();
    }

    /* ------------------------------------------------------------------新接口 带权限 ------------------------------------------------------------*/

    /**
     * 新建用户， 类型对应角色
     * <br/> 0 管理员， 1 经销商，2 普通用户， 999虚拟用户
     *
     * @author: saiuna
     * @Date: 2020/9/16  13:54
     */
    @ApiOperation("添加用户， 类型对应角色 0 管理员， 1 经销商，2 普通用户， 999虚拟用户")
    @ApiImplicitParam(name = "User", value = "用户参数", dataType = "User", dataTypeClass = User.class)
//    @RequiresPermissions("user:add")
    @PostMapping("/save")
    public JsonResult save(@RequestBody User user) {
        User userToken = getUser();
        String lang = userToken.getLang();

        Assert.hasLength(user.getUserName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(user.getUserType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(user.getParentId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(user.getName(),  DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(user.getPassword(), DetailedErrorType.PARAM_IS_NULL);

        //只有超级管理员才能添加 管理员类型账号
        if (UserConstant.ACCOUNT_ADMIN.equals(user.getUserType()) && !userToken.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        //不能以imei号作为账号
        Boolean isImei = ImeiUtil.isImei(user.getUserName());
        if (isImei) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
//        List<String> illegalParams = new ArrayList<>();
//        if (!ValidatorUtils.isUsername(user.getUserName())) {
//            illegalParams.add("userName");
//        }
//        if (StringUtil.isNotBlank(user.getEmail()) && !ValidatorUtils.isEmail(user.getEmail())) {
//            illegalParams.add("email");
//        }
//
//        //只能选一个角色 - 需求 用户 1  —————— 1 角色
//        if (CollectionUtils.isNotEmpty(user.getRoleIds()) && user.getRoleIds().size() > 1) {
//            illegalParams.add("role");
//        }
//        if (illegalParams.size() > 0) {
//            return JsonResponseUtil.fail(UserErrorType.PARAMETER_ERROR, lang, new HMapUtils().put("illegalParams", illegalParams));
//        }



        /** 判断用户名称是否存在 */
        User userDB = userService.getByName(user.getUserName());
        if (userDB != null) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        /**虚拟账号中也不能存在*/
//        UserFic userFicDB = userFicService.getByName(user.getUserName());
//        if (userFicDB != null) {
//            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
//        }
        //2.0版本 权限之后默认改为 专业户， 前端涉及太深
        user.setMajor(true);
        user.setLang(lang);

        userService.save(user);
        return JsonResponseUtil.succ(user);
    }

    /* 更新用户 */
    @ApiOperation("更新用户信息（下级/自身）")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "指定用户（仅限下级或自身，否则提示无权限）", dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "name", value = "帐号名称（非自身不能修改用户名称）", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "linkMan", value = "联系人", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "linkPhone", value = "联系电话", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "email", value = "邮箱", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "address", value = "地址", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "imageURL", value = "头像地址（未使用）", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "remark", value = "备注", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "available", value = "true 可用， false 禁用（自身不能禁用自己）", dataType = "Boolean", dataTypeClass = Boolean.class)
    })
//    @RequiresPermissions("user:update")
    @PostMapping("/updateUser")
    public JsonResult updateUser(@RequestBody User user) {
        User userToken = getUser();
        /** 体验用户判断 */
        userService.demoCheck(userToken);

        String lang = userToken.getLang();
        if (user.getUserId() == null) {
            user.setUserId(userToken.getUserId());
            //不能禁用自己
            user.setAvailable(null);
        } else if (!user.getUserId().equals(userToken.getUserId())){
            /** 权限判断 */
            treeService.groupAuthCheck(userToken.getUserId(), user.getUserId());
            //是否存在该用户
            User userDB = userService.getByUserId(user.getUserId());
            if (userDB == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }

        //不能修改自身的用户类型
        if (user.getUserType() != null && user.getUserId().equals(userToken.getUserId())) {
            user.setUserType(null);
        }

        //仅超级管理员可以创建/更新管理员类型
        if (user.getUserType() != null && UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())) {
            if (!userToken.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
                return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
        }

        userService.updateSelective(user);

//        User userRedis = userService.getByUserId(user.getUserId());
//        userRedis.setTimeZoneSecond(userToken.getTimeZoneSecond());
//        userRedis.setLang(userToken.getLang());
//        redisService.add(RedisConstant.REDIS_TOKEN_USER + user.getUserId(), JSON.toJSONString(userRedis), RedisConstant.REDIS_TOKEN_SEC);
        return JsonResponseUtil.succ();
    }


    /**
     * 用于实体用户-更新自身的基本信息
     * @author: saiuna
     * @Date: 2021/1/22  10:29
     */
    @ApiOperation("实体用户更新自身基本信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "帐号名称", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "linkMan", value = "联系人", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "linkPhone", value = "联系电话", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "email", value = "邮箱", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "address", value = "地址", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "imageURL", value = "头像地址（未使用）", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "remark", value = "备注", dataType = "String", dataTypeClass = String.class)
    })
    @PutMapping("/update/itself")
    public JsonResult updateBase(User user) {
        User userToken = getUser();
        /** 体验用户判断 */
        userService.demoCheck(userToken);
        Long userId = userToken.getUserId();
        user.setUserId(userId);
        String lang = userToken.getLang();
        if (userToken.getUserFic() != null || userToken.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        userService.updateBaseSelective(user);
        //数据库更新后，也更新Redis中的值
        BeanUtil.copyPropertiesIgnoreNull(user, userToken);
        tokenService.setUser(user.getToken(), userToken);
        return JsonResponseUtil.succ();
    }

    /**
     * 用于实体用户-更新自身的基本信息
     * @author: saiuna
     * @Date: 2021/1/22  10:29
     */
    @ApiOperation("实体用户更新自身基本信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "帐号名称", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "linkMan", value = "联系人", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "linkPhone", value = "联系电话", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "email", value = "邮箱", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "address", value = "地址", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "imageURL", value = "头像地址（未使用）", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "remark", value = "备注", dataType = "String", dataTypeClass = String.class)
    })
    @PutMapping("/update/itselfInfo")
    public JsonResult itselfInfo(User user) {
        TokenUser userToken = getTokenUser();
        /** 体验用户判断 */
        userService.demoCheckV2(userToken);
        Long userId = userToken.getUserId();
        user.setUserId(userId);
        String lang = userToken.getLang();
        if (userToken.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        userService.updateBaseSelective(user);
        //数据库更新后，也更新Redis中的值
        BeanUtil.copyPropertiesIgnoreNull(user, userToken);
        tokenService.setUserV2(user.getToken(), userToken);
        return JsonResponseUtil.succ();
    }


    /**
     * 获取父级名称
     * @author: saiuna
     * @Date: 2021/1/22  10:29
     */
    @ApiOperation("获取父级名称")
    @ApiImplicitParam(name = "userId", value = "用户编号", required = true, dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/getParentNameBySubId")
    public JsonResult getParentNameBySubId(@RequestParam Long userId) {
        User userToken = getUser();
        User user = userService.getCacheByUserId(userId);
        if (user == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }

        if (user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
            return JsonResponseUtil.succ(user.getName());
        }

        User parent = userService.getCacheByUserId(user.getParentId());
        if (parent == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return JsonResponseUtil.succ(parent.getName());
    }


    /**
     * 获取用户列表
     * @author saiuna
     * @Date: 2021/3/10  14:39
     */
//    @ApiOperation("获取用户列表")
//    @ApiImplicitParam(name = "UserListReq", value = "UserListReq", dataType = "UserListReq", dataTypeClass = UserListReq.class)
//    @GetMapping("/list")
//    public JsonResult getList(UserListReq req) {
//        User user = getUser();
//        //目标用户
//        Long targetUserId = req.getTargetUserId();
//        if (targetUserId != null && !user.getUserId().equals(targetUserId)) {
//            /** 权限判断 */
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId, user.getParentId());
//        }
//        req.setUserId(user.getUserId());
//        return userService.getList(req, user);
//    }

    /* 根据父id导出 */
//    @ApiOperation(value = "根据父id导出用户列表", notes = "根据父id导出用户列表")
//    @ApiImplicitParam(name = "req", value = "用户列表请求对象", dataType = "UserListReq", dataTypeClass = UserListReq.class)
//    @RequestMapping(value = "/export", method = {RequestMethod.POST, RequestMethod.GET})
//    public void export(UserListReq req, HttpServletResponse response) {
//        User user = getUser();
//        Boolean isSub = req.getSubFlag() == null ? Boolean.FALSE : req.getSubFlag();
//        //目标用户
//        Long targetUserId = req.getTargetUserId();
//        if (targetUserId != null && !targetUserId.equals(user.getUserId())) {
//            /** 权限判断 */
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId, user.getParentId());
//        }
//        req.setUserId(user.getUserId());
//        List<User> users = userService.getExportList(req, user);
//
//        List<String[]> result = new ArrayList<>();
//        //导出标题,国际化
//        String tableHeaders = excelHeaderBuilderService.getUserTableHeaders(user);
//        //导出文件名
//        String fileName = languageTransService.translate(ParameterTranslate.TRANS_TYPE, ParameterTranslate.MY_CLIENT.getTransCode(), user.getLang());
//
//        /**数据导出*/
//        if (users.size() > 0) {
//            Set<Long> parentIdSet = new HashSet<>();
//            Arrays.asList(parentIdSet);
//            users.forEach(item -> parentIdSet.add(item.getParentId()));
//            StringJoiner sj = new StringJoiner(",");
//            parentIdSet.forEach(s -> sj.add(s.toString()));
//
//            List<User> nameAndUserId = userService.getNameAndUserId(parentIdSet);
//            Map<Long, String> parentMap = new HashMap<>((int)(nameAndUserId.size()/0.75) + 1);
//            nameAndUserId.forEach(parent -> parentMap.put(parent.getUserId(), parent.getName()));
//
//            for (User item : users) {
//                /**获取直属数量*/ //可优化成批量获取 from db
//                Group groups = treeService.getGroupInfo(item.getUserId());
//                String parentName = parentMap.get(item.getParentId());
//                String[] paramArray = {parentName, item.getName(), item.getUserName(), item.getLinkMan(), item.getLinkPhone(), String.valueOf(groups.nodes.length)};
//                result.add(paramArray);
//            }
//        }
//        ExportExcelUtils.exportExcel(response, fileName, tableHeaders, result, true);
//    }
//

//    /**
//     * 获取图形验证码
//     * @author: saiuna
//     * @Date: 2020/12/10  14:36
//     */
//    @GetMapping("/captcha")
//    public void captcha(@RequestParam String code, HttpServletResponse httpResponse) {
////        User user = getUser();
//
//        Object[] objs = ImageUtil.createImage();
//        BufferedImage image = (BufferedImage) objs[1];
//        redisService.add(RedisConstant.CAPTCHA_FORGET_PWD + code, objs[0].toString(), RedisConstant.CAPTCHA_FORGET__PWD_SEC);
//
//        try(OutputStream os = httpResponse.getOutputStream()) {
//            ImageIO.write(image, "png", os);
//            httpResponse.setHeader("cache-control", "no-cache,no-store,max-age=0, must-revalidate");
//            httpResponse.setContentType("image/jpeg");
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }



    /**
     * 获取图形验证码， 有效期3分钟
     *
     * @author: saiuna
     * @Date: 2020/12/10  14:36
     */
    @ApiOperation(value = "获取图形验证码", notes = "获取图形验证码，有效期3分钟")
    @ApiImplicitParam(name = "uuid", value = "UUID字符串，必填", required = true, dataType = "String", dataTypeClass = String.class)
    @GetMapping("/captcha")
    public void captcha(@RequestParam String uuid,HttpServletResponse httpResponse) {
        if (!ValidatorUtils.worldOrNum(uuid) || uuid.length() != 32) {
            throw new BaseException((DetailedErrorType.PARAM_FORMAT_ERROR));
        }

        Object[] objs = ImageUtil.createImage();
        BufferedImage image = (BufferedImage) objs[1];
        redisService.add(RedisConstant.REDIS_CAPTCHA + uuid, objs[0].toString(), RedisConstant.CAPTCHA_FORGET__PWD_SEC);

        try(OutputStream os = httpResponse.getOutputStream()) {
            ImageIO.write(image, "png", os);
            httpResponse.setHeader("cache-control", "no-cache,no-store,max-age=0, must-revalidate");
            httpResponse.setContentType("image/jpeg");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 查询是否有对应的userName或imei号并返回对应的数据
     */
    @ApiOperation("查询是否有对应的userName或imei号并返回对应的数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "uuid", value = "32位随机码（英文和数字组成，user/captcha.do 所传的code）", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "captcha", value = "验证码", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "userNameOrImei", value = "用户名或imei号", required = true, dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping("/captcha/findAccount")
    public JsonResult findAccount(@RequestParam String uuid,@RequestParam String captcha,@RequestParam String userNameOrImei) {
        if (!ValidatorUtils.worldOrNum(uuid) || uuid.length() != 32) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }

        String key = RedisConstant.REDIS_CAPTCHA + uuid;
        String serverCode = redisService.get(key);
        if (StringUtil.isBlank(serverCode)) {
            return JsonResponseUtil.fail(DetailedErrorType.VERIFIED_CODE_ERROR);
        }
        if (!captcha.toLowerCase().equals(serverCode.toLowerCase())) {
            return JsonResponseUtil.fail(DetailedErrorType.VERIFIED_CODE_ERROR);
        }

        redisService.del(key);
        Boolean isImei=ImeiUtil.isImei(userNameOrImei);
        if (isImei) {
            CarDto carDto = carService.getByImei(userNameOrImei);
            if (carDto != null) {
                return JsonResponseUtil.succ(carDto);
            }
             else {
                User byName = userService.getByName(userNameOrImei);
                if (byName != null) {
                    return JsonResponseUtil.succ(byName);

                }
                 else {
                    return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
                }
            }
        } else {
            User byName = userService.getByName(userNameOrImei);
            if (byName == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            } else {
                return JsonResponseUtil.succ(byName);
            }
        }
    }

    /**
     * 无需校验码验证账号是否存在,
     * 只返回账号是否存在
     * */
    @GetMapping("/findAccount")
    public JsonResult<AccountEmailVo> findAccount2(@RequestParam String userNameOrImei) {
        AccountEmailVo accountEmailVo = new AccountEmailVo();
        accountEmailVo.setUserNameOrImei(userNameOrImei);
        Long entId;
        Boolean isImei = ImeiUtil.isImei(userNameOrImei);
        if (isImei) {
            CarDto carDto = carService.getByImei(userNameOrImei);
            if (Objects.isNull(carDto)) {
                throw new BaseException(ErrorTranslateCode.ACCOUNT_NOT_EXIST);
            }
            entId = carDto.getEntId();
        } else {
            Employee employee = employeeService.getByUserName(userNameOrImei);
            if (Objects.isNull(employee)) {
                throw new BaseException(ErrorTranslateCode.ACCOUNT_NOT_EXIST);
            }
            Boolean superAdmin = userService.isSuperAdmin(employee.getEmployeeId());
            if (!superAdmin) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
            entId = employee.getEntId();
        }
        ResDto enterprise = enterpriseService.get(entId);
        if (!Objects.equals(enterprise.getStatus(), EnterpriseConstant.EntStatus.ENABLE.getCode())) {
            throw new BaseException(DetailedErrorType.USER_DISABLE);
        }
        String email = enterprise.getEmail();
        if (email != null && email.length() > 6) {
            accountEmailVo.setEntEmail(email);
            accountEmailVo.setEntEmailSensitive(email.replace(email.substring(2, 5), "****"));
        }
        return JsonResponseUtil.succ(accountEmailVo);
    }


    /**
     * 选择邮件方式并发送验证码
     */
    @ApiOperation("选择邮件方式并发送验证码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "uuid", value = "32位随机码（英文和数字组成，user/captcha.do 所传的code）", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "userNameOrImei", value = "用户名或imei号", required = true, dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping("/captcha/sendCodeToEm")
    public JsonResult sendCodeToEm(@RequestParam String uuid, @RequestParam String userNameOrImei) {
        if (StringUtil.isBlank(userNameOrImei)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        String emailLimit=redisService.get(RedisConstant.REDIS_EMAIL_LIMIT+userNameOrImei);
        if(!StringUtil.isBlank(emailLimit)){
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        redisService.add( RedisConstant.REDIS_EMAIL_LIMIT+userNameOrImei,userNameOrImei, 30);

        EmailUser emailUser=null;
        Boolean isImei=ImeiUtil.isImei(userNameOrImei);
        String emailCode = StringUtil.getStringRandom(6);
        if (isImei) {
            CarDto carDto = carService.getByImei(userNameOrImei);
            if (carDto != null) {
                emailUser = new EmailUser(carDto.getCarId(), carDto.getImei(), carDto.getMachineName(), carDto.getEmail());
            }
           else {
                Employee employee = employeeService.getByUserName(userNameOrImei);

                if (employee != null) {
                    ResDto enterprise = enterpriseService.get(employee.getEntId());
                    String email = enterprise.getEmail();
                    emailUser = new EmailUser(employee.getEmployeeId(),employee.getUserName(),employee.getNickName(),email);
                }
                else {
                    return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
                }
            }
        } else {
            Employee employee = employeeService.getByUserName(userNameOrImei);
            if (employee == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            } else {
                ResDto enterprise = enterpriseService.get(employee.getEntId());
                String email = enterprise.getEmail();
                emailUser = new EmailUser(employee.getEmployeeId(),employee.getUserName(),employee.getNickName(),email);
                String lang = employee.getLang();
                if(CharSequenceUtil.isBlank(lang)){
                    lang = "cn";
                }
                emailUser.setLang(lang);
            }
        }

        emailUser.setCode(emailCode);

        if (emailUser == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (ValidatorUtils.isEmail(emailUser.getEmail())){
            redisService.add( RedisConstant.REDIS_EMAIL_RESET_PWD + uuid,emailCode, 10 * 60);
            //发送邮箱验证码
            MqMsg mqMsg = new MqMsg();
            mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_EMAIL_CAPTCHA);
            mqMsg.setData(emailUser);
            mQProducerService.sendDataToAppPushMsgQueue(RocketMQConstant.TOPIC_EMAIL_PUSH_CAPTCHA + ":" + RocketMQConstant.TAG_EMAIL_PUSH_CAPTCHA_COMMON, JSONObject.toJSONString(mqMsg));
        }
        emailUser.setCode(null);
        return JsonResponseUtil.succ(emailUser);
    }


    /**
     * 通过邮箱设置新密码
     */
    @InvalidateToken
    @ApiOperation(value = "通过邮箱设置新密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "uuid", value = "唯一标识",dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "code", value = "验证码",dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "userNameOrImei", value = "用户名或IMEI号",dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "password", value = "新密码",dataType = "String", dataTypeClass = String.class, paramType = "query")
    })
    @PutMapping("/captcha/resetPwdByEmail")
    public JsonResult resetPwdByEmail(@RequestParam String uuid ,@RequestParam String code,@RequestParam String userNameOrImei, @RequestParam String password) {
        if (!ValidatorUtils.checkPassword(password)) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        if (!ValidatorUtils.worldOrNum(uuid) || uuid.length() != 32) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        String key = RedisConstant.REDIS_EMAIL_RESET_PWD + uuid;
        String serverCode = redisService.get(key);
        if (StringUtil.isBlank(serverCode)) {
            return JsonResponseUtil.fail(DetailedErrorType.VERIFIED_CODE_ERROR);
        }
        if (!code.toLowerCase().equals(serverCode.toLowerCase())) {
            return JsonResponseUtil.fail(DetailedErrorType.VERIFIED_CODE_ERROR);
        }
        Boolean isImei = ImeiUtil.isImei(userNameOrImei);
        if (isImei) {
            CarDto carDto = carService.getByImei(userNameOrImei);
            if (Objects.isNull(carDto)) {
                Employee employee = employeeService.getByUserName(userNameOrImei);
                if (Objects.isNull(employee)) {
                    return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
                }
                employeeService.updatePsw(employee.getEmployeeId(), MD5PasswordUtil.MD5(password));
            }
            carService.resetPsw(carDto.getCarId(), password);
        } else {
            Employee employee = employeeService.getByUserName(userNameOrImei);
            if (Objects.isNull(employee)) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
            employeeService.updatePsw(employee.getEmployeeId(), MD5PasswordUtil.MD5(password));
        }
        return JsonResponseUtil.succ();
    }


    /**
     * 通过寻找服务商设置新密码,如果上级服务商没有留联系方式，向更上级找；
     */
    @InvalidateToken
    @ApiOperation("通过寻找服务商设置新密码,如果上级服务商没有留联系方式，向更上级找；")
    @ApiImplicitParam(name = "userNameOrImei", value = "userName或imei号", required = true, dataType = "String", dataTypeClass = String.class)
    @GetMapping("/captcha/resetPwdByISP")
    public JsonResult<AccountEnterpriseVo> resetPwdByISP(@RequestParam String userNameOrImei) {
        String lang = getLang();
        Long entId;
        Boolean isImei = ImeiUtil.isImei(userNameOrImei);
        if (isImei) {
            CarDto carDto = carService.getByImei(userNameOrImei);
            if (Objects.isNull(carDto)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            entId = carDto.getEntId();
        } else {
            Employee employee = employeeService.getByUserName(userNameOrImei);
            if (Objects.isNull(employee)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            entId = employee.getEntId();
        }
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
        if (Objects.isNull(enterprise)) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        // 最顶级企业则返回自己
        if (Objects.equals(enterprise.getParentId(), -1L)) {
            return JsonResponseUtil.succ(BeanUtil.copyToEntity(enterprise, AccountEnterpriseVo.class));
        }
        String parentLink = enterprise.getParentLink();
        List<Long> entIds = StringUtil.getLongListByPoint(parentLink, Boolean.TRUE);
        for (Long parentId : entIds) {
            if (Objects.equals(parentId, enterprise.getEntId())) {
                continue;
            }
            enterprise = enterpriseService.getEnterpriseByEntId(parentId);
            String phone = enterprise.getPhone();
            String email = enterprise.getEmail();
            if (StrUtil.isNotBlank(phone) || StrUtil.isBlank(email)) {
                break;
            }
        }
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(enterprise, AccountEnterpriseVo.class));
    }



    /**-------------------------------------------------------数据维护/backdoor---------------------------------------------------------*/



    /**
     *
     * 更新所欲用户的父节点链路
     * @author: saiuna
     * @Date: 2021/1/14  13:55
     */
    @ApiOperation(value = "更新所有用户的父节点链路")
    // todo shiro
//    @RequiresPermissions("sys:menu:delete")
    @RequestMapping(value = "/handleFullCode", method = {RequestMethod.POST, RequestMethod.GET})
    public JsonResult handleFullCode() {
        return userService.handleParentLink();
    }

    /**
     *
     * 更新所欲用户的父节点链路
     * @author: saiuna
     * @Date: 2021/1/14  13:55
     */
    @ApiOperation(value = "获取子用户列表")
    @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class, required = true)
    @GetMapping("/getSubUser")
    public JsonResult getSubUser(Long userId) {
        User user = getUser();
        if (userId != null && !user.getUserId().equals(userId)) {
            user = userService.getByUserId(userId);
            if (user == null) {
                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }
        if (user.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            return JsonResponseUtil.succ(Lists.newArrayList(user));
        }
        List<User> users = userService.getSubByParentLink(user.getUserId());
        return JsonResponseUtil.succ(users);
    }

    /**
     * transition-update user TimeZone and lang
     *
     * @author: saiuna
     * @Date: 2021/1/14  13:55
     */
    @ApiOperation(value = "更新用户时区和语言设置", notes = "更新用户时区和语言设置")
    @ApiImplicitParam(name = "userId", value = "用户ID，可选", dataType = "Long", dataTypeClass = Long.class, paramType = "query")
    // todo shiro
//    @RequiresPermissions("sys:menu:delete")
    @PutMapping("/maintain/updateBase")
    public JsonResult back_updateBase(Long userId) {
        if (userId != null) {
            String s = redisService.get(RedisConstant.REDIS_TOKEN_USER + userId);
            User user = JSON.parseObject(s, User.class);
            if (user != null) {
                userService.updateBaseInfo(user, true);
            }
        } else {
            Set<String> keys = redisService.keys(RedisConstant.REDIS_TOKEN_USER + "*");
            StringJoiner sj = new StringJoiner(",");
            for (String key : keys) {
                String s = redisService.get(key);
                User user = JSON.parseObject(s, User.class);
                if (user != null) {
                    updateBaseInfo(user);
                    sj.add(user.getUserId() + "_" + user.getTimeZoneSecond());
                }
            }
            redisService.add("userTimzeZone", sj.toString());
        }
        return JsonResponseUtil.succ();
    }

    /**
     * 查询Redis中的值
     *
     * @param key Redis中的键名
     * @return 返回查询到的Redis的值
     */
    @ApiOperation(value = "查询Redis中的值", notes = "根据key查询Redis中的值")
    @ApiImplicitParam(name = "key", value = "Redis中的键名", dataType = "String", dataTypeClass = String.class, paramType = "query")
    // todo shiro
//    @RequiresPermissions("sys:menu:delete")
    @PutMapping("/maintain/query/redis")
    public JsonResult back_updateBase(String key) {
        return JsonResponseUtil.succ(redisService.get(key));
    }


    private void updateBaseInfo(User user) {
        Boolean isImei = ImeiUtil.isImei(user.getUserName());
        if (isImei) {
            return;
        }
        if (user.getUserFic() != null) {
            return;
        }

        if (StringUtil.isNotBlank(user.getLang())) {
            user.setLang(LangConstant.getLanCode(user.getLang()));
        }
        userService.updateBaseInfo(user);
    }

    /**
     * 业务报表 业务部账号下的全部设备的信息
     * @param userName 根据账号名称
     * @param userId   根据用户编号 优先级最高
     * @author saiuna
     * @Date: 2021/4/20  13:35
     */
    @ApiOperation("业务报表 业务部账号下的全部设备的信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userName", value = "根据账号名称", paramType = "query", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "userId", value = "根据用户编号 优先级最高", paramType = "query", dataType = "Long", dataTypeClass = Long.class)
    })
    // todo shiro
//    @RequiresPermissions("sys:menu:delete")
    @GetMapping("/bussiness/exportAllCarInfo")
    public void exportAllCarInfo(Long userId,String userName, HttpServletResponse response) {
        if (userId == null && StringUtil.isBlank(userName)) {
            ResponseUtil.print(response, JSONObject.toJSONString(JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL)));
            return;
        }

        User byUserId;
        if (userId != null) {
            byUserId = userService.getByUserId(userId);
        } else {
            byUserId = userService.getByName(userName);
        }

        if (byUserId == null) {
            ResponseUtil.print(response, JSONObject.toJSONString(JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS)));
            return;
        }
        List<CarUserBusiness> carUserBusinesses = userService.gettAllCarInfoByUser(userId);

        List<String[]> result = new ArrayList<>();
        String[] titles = {"账号", "用户昵称", "设备名称", "设备类型", "imei", "SIM卡号", "用户到期时间", "平台到期时间", "激活时间"};
        result.add(titles);

        for (CarUserBusiness business : carUserBusinesses) {
            String[] paramArray = {business.getUserName(), business.getName(), business.getMachineName(), business.getMachineTypeName(),
                    business.getImei(), business.getSimNO(), business.getServiceTime(), business.getPlatformTime(), business.getActiveTime()};
            result.add(paramArray);
        }
        ExportExcelUtils.exportExcel(response, byUserId.getName(), result, true);
    }

    @Override
    @GetMapping("/getAllChildId")
    public JsonResult<RemoteChildIdResDto> getAllChildId(@RequestParam("entId") Long entId) {
        List<Long> allChildId = userService.getAllChildId(entId);
        return JsonResponseUtil.succ(new RemoteChildIdResDto(allChildId));
    }
    @Override
    @ApiOperation("根据用户id获取用户父级链路")
    @ApiImplicitParam(name = "userId", value = "用户id")
    @GetMapping("/getIndexParentLinkStr")
    public JsonResult<String> getIndexParentLinkStr(@RequestParam Long entId){
        String indexParentLinkStr = userService.getIndexParentLinkStr(entId);
        return JsonResponseUtil.succ(indexParentLinkStr);
    }

    @Override
    @ApiOperation("根据用户id查询用户信息")
    @ApiImplicitParam(name = "userId", value = "用户id")
    @GetMapping("/getByParentLink")
    public JsonResult<List<RemoteUserResDto>> getByParentLink(@RequestParam Long userId){
        List<User> users = userService.getByParentLink(userId);
        List<RemoteUserResDto> list = UserConvertor.INSTANCE.userToRemoteUser(users);
        return JsonResponseUtil.succ(list);
    }

    @Override
    @ApiOperation("查询下级所有用户Id")
    @ApiImplicitParam(name = "dto", value = "dto")
    @GetMapping("/getChildIdByUser")
    public JsonResult<List<Long>> getChildIdByUser(RemoteUserResDto userResDto,Boolean sub){
        User user = UserConvertor.INSTANCE.remoteUserToUser(userResDto);
        return JsonResponseUtil.succ(userService.getChildIdByUser(user,sub));
    }

    @Override
    @ApiOperation("根据用户id列表查询用户列表")
    @ApiImplicitParam(name = "userIds", value = "userIds")
    @GetMapping("/getNameAndUserId")
    public JsonResult<List<RemoteUserResDto>> getNameAndUserId(@RequestParam Collection<Long> userIds){
        List<User> users = userService.getNameAndUserId(userIds);
        List<RemoteUserResDto> remoteUsers = UserConvertor.INSTANCE.userToRemoteUser(users);
        return JsonResponseUtil.succ(remoteUsers);
    }

    @Override
    @ApiOperation("获取最大用户id")
    @ApiImplicitParam(name = "dto", value = "dto")
    @GetMapping("/customUserCheck")
    public JsonResult<Boolean> customUserCheck(RemoteUserResDto dto){
        User user = UserConvertor.INSTANCE.remoteUserToUser(dto);
        Boolean flag = userService.customUserCheck(user);
        return JsonResponseUtil.succ(flag);
    }

    @Override
    @ApiOperation("根据用户id列表查询所有子用户id列表（含当前父级用户id）")
    @ApiImplicitParam(name = "userIds", value = "userIds")
    @GetMapping("/getChildIdsByParentIds")
    public JsonResult<List<Long>> getChildIdsByParentIds(@RequestParam List<Long> userIds){
        List<Long> childIdsByUserIds = userService.findChildIdsByUserIds(userIds);
        return JsonResponseUtil.succ(childIdsByUserIds);
    }

    @Override
    @ApiOperation("根据用户id列表查询用户列表")
    @ApiImplicitParam(name = "userIds", value = "userIds")
    @GetMapping("/getByUserIdBatch")
    public JsonResult<List<RemoteUserResDto>> getByUserIdBatch(@RequestParam List<Long> userIds){
        List<User> users = userService.getByUserIdBatch(userIds);
        List<RemoteUserResDto> remoteUsers = UserConvertor.INSTANCE.userToRemoteUser(users);
        return JsonResponseUtil.succ(remoteUsers);
    }

    @Override
    @ApiOperation("获取最大用户id")
    @ApiImplicitParam(name = "userIds", value = "userIds")
    @GetMapping("/findMaxUserId")
    public JsonResult<Long> findMaxUserId(){
        Long maxUserId = userService.findMaxUserId();
        return JsonResponseUtil.succ(maxUserId);
    }

    @Override
    @ApiOperation("校验用户创建围栏出围栏断油电权限")
    @ApiImplicitParam(name = "userId", value = "userId")
    @GetMapping("/supportControlOil")
    public JsonResult<Boolean> supportControlOil(@RequestParam Long userId){
        return JsonResponseUtil.succ(userService.supportControlOil(userId));
    }

    @Override
    @ApiOperation("校验体验用户")
    @ApiImplicitParam(name = "userId", value = "userId")
    @GetMapping("/demoCheck")
    public JsonResult<Boolean> demoCheck(RemoteUserResDto dto){
        User user = UserConvertor.INSTANCE.remoteUserToUser(dto);
        return JsonResponseUtil.succ(userService.checkDemo(user));
    }

    @Override
    @ApiOperation("根据用户id更新接收下级告警标识")
    @ApiImplicitParam(name = "userId", value = "userId")
    @PostMapping("/updateSubAlarm")
    public JsonResult<Integer> updateSubAlarm(@RequestBody RemoteUserResDto dto){
        User user = UserConvertor.INSTANCE.remoteUserToUser(dto);
        Integer count = userService.updateSubAlarm(user);
        return JsonResponseUtil.succ(count);
    }

    @Override
    @GetMapping("/getByName")
    public JsonResult<RemoteUserResDto> getByName(@RequestParam String name) {
        User user = userService.getByName(name);
        RemoteUserResDto dto = UserConvertor.INSTANCE.userToRemoteUser(user);
        return JsonResponseUtil.succ(dto);
    }

    @Override
    @GetMapping("/getByParentId")
    public JsonResult<List<RemoteUserResDto>> getByParentId(@RequestParam Long parentId) {
        List<User> users = userService.getByParentId(parentId);
        List<RemoteUserResDto> remoteUserResDtos = UserConvertor.INSTANCE.userToRemoteUser(users);
        return JsonResponseUtil.succ(remoteUserResDtos);
    }

    @Override
    @GetMapping("/getUserIdsByParentId")
    public JsonResult<List<Long>> getUserIdsByParentId(@RequestParam Long parentId) {
        List<Long> userIds = userService.getUserIdsByParentId(parentId);
        return JsonResponseUtil.succ(userIds);
    }

    @Override
    @GetMapping("/queryByUserNameOrName")
    public JsonResult<List<RemoteUserResDto>> queryByUserNameOrName(@RequestParam String condition) {
        List<User> users = userService.queryByUserNameOrName(condition);
        List<RemoteUserResDto> remoteUserResDtos = UserConvertor.INSTANCE.userToRemoteUser(users);
        return JsonResponseUtil.succ(remoteUserResDtos);
    }

    @Override
    @GetMapping("/queryByEntName")
    public JsonResult<List<RemoteUserResDto>> queryByEntName(@RequestParam String condition, Integer size, Long entId) {
        List<User> users = userService.queryByUserNameOrNameType(entId, condition, size);

        List<RemoteUserResDto> remoteUserResDtos = UserConvertor.INSTANCE.userToRemoteUser(users);
        return JsonResponseUtil.succ(remoteUserResDtos);
    }

    @Override
    @GetMapping("/checkPassword")
    public JsonResult checkPassword(RemoteUserResDto dto, String password) {
        User user = UserConvertor.INSTANCE.remoteUserToUser(dto);
        userService.checkPassword(user,password);
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping("/getLinkedParentIdsWithOwn")
    public JsonResult<LinkedList<Long>> getLinkedParentIdsWithOwn(Long entId) {
        return JsonResponseUtil.succ(userService.getLinkedParentIdsWithOwn(entId));
    }

    @Override
    @GetMapping("/getLinkedParentIdsWithoutOwn")
    public JsonResult<LinkedList<Long>> getLinkedParentIdsWithoutOwn(Long userId) {
        return JsonResponseUtil.succ(userService.getLinkedParentIdsWithoutOwn(userId));
    }

    @Override
    @PostMapping("/getList")
    public JsonResult<List<RemoteUserResDto>> getList(@RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                                      @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        return JsonResponseUtil.succ(userService.getListPage(pageIndex, pageSize));
    }

    @Override
    @PostMapping("/getAdminAndBizUserIds")
    public JsonResult<List<Long>> getAdminAndBizUserIds(@RequestParam("pageIndex") Integer pageIndex, @RequestParam("pageSize") Integer pageSize) {
        return JsonResponseUtil.succ(userService.getAdminAndBizUserIds(pageIndex, pageSize));
    }

    @Override
    @GetMapping("/getBusinessIdsByParentId")
    public JsonResult<List<Long>> getBusinessIdsByParentId(@RequestParam("parentId") Long parentId) {
        return JsonResponseUtil.succ(userService.getBusinessIdsByparentId(parentId));
    }

    @Override
    public JsonResult<Boolean> isAdmin(Long employeeId) {
        return JsonResponseUtil.succ(userService.isAdmin(employeeId));
    }

    @Override
    public JsonResult<List<Long>> getAllObjectId(Integer type) {
        List<Long> result;
        if (ObjectTypeEnum.ORGANIZATION.getType().equals(type)) {
            result = enterpriseService.getALlEntId();
        } else {
            result = departmentService.getAllDeptId();
        }
        return JsonResponseUtil.succ(result);
    }

    @Override
    public JsonResult<List<RemoteObjectDto>> getAllObjectDto(Integer type) {
        List<RemoteObjectDto> result;
        if (ObjectTypeEnum.ORGANIZATION.getType().equals(type)) {
            result = BeanUtil.copyToList(enterpriseService.getAllObjectDto(), RemoteObjectDto.class);
        } else {
            result = BeanUtil.copyToList(departmentService.getAllObjectDto(), RemoteObjectDto.class);
        }
        return JsonResponseUtil.succ(result);
    }

    @Override
    public JsonResult<List<RemoteUserCount>> findLivelyUserCountAll() {
        List<UserCount> livelyUserCountAll = userService.findLivelyUserCountAll();
        return JsonResponseUtil.succ(BeanUtil.copyToList(livelyUserCountAll, RemoteUserCount.class));
    }

    @Override
    public JsonResult<List<RemoteUserCount>> findUserCountAll() {
        List<UserCount> livelyUserCountAll = userService.findUserCountAll();
        return JsonResponseUtil.succ(BeanUtil.copyToList(livelyUserCountAll, RemoteUserCount.class));
    }

    @Override
    public JsonResult<RemoteFkIdResDto> getResourceFkId(RemoteGetResourceFkIdDto reqDto) {
        Pair<Integer, Long> resourceFkId = userService.getResourceFkId(reqDto.getUserType(), reqDto.getUserId(), reqDto.getEntId());
        return JsonResponseUtil.succ(new RemoteFkIdResDto(resourceFkId.getFirst(), resourceFkId.getSecond()));
    }

    @Override
    @PostMapping("/getDataPermissions")
    public JsonResult<DataPermissions> getDataPermissions(@RequestBody TokenUser tokenUser, @RequestParam("subFlag") Boolean subFlag){
        return JsonResponseUtil.succ(userService.getDataPermissions(tokenUser, subFlag));
    }

    @Override
    public JsonResult<RemoteFkIdResDto> getConfigFkId(TokenUser tokenUser) {
        Pair<Integer, Long> resourceFkId = userService.getConfigFkId(tokenUser);
        return JsonResponseUtil.succ(new RemoteFkIdResDto(resourceFkId.getFirst(), resourceFkId.getSecond()));
    }

    @Override
    public JsonResult<Boolean> checkDeviceAuth(TokenUser user, Long carId) {
        return JsonResponseUtil.succ(userService.checkDeviceAuth(user, carId));
    }

    @Override
    public JsonResult<Boolean> checkDeviceAuthByEntId(Long entId, Long carId) {
        return JsonResponseUtil.succ(userService.checkDeviceAuth(entId, carId));
    }

    @Override
    public JsonResult<Boolean> checkDeviceAuth(RemoteEnterprise enterprise, Long belongEntId) {
        return JsonResponseUtil.succ(userService.checkDeviceAuth(enterprise, belongEntId));
    }
    
    @Override
    public void updateSubAlarmFeign(Boolean subAlarm, TokenUser user) {
        userService.updateSubAlarm(subAlarm, user);
    }

    @Override
    public JsonResult<Boolean> checkEntAuth(TokenUser user, Long entId) {
        return JsonResponseUtil.succ(userService.checkEntAuth(user, entId));
    }

    @Override
    public JsonResult<Boolean> checkEntAuthByEntId(Long entId, Long targetEntId) {
        return JsonResponseUtil.succ(userService.checkEntAuth(entId, targetEntId));
    }

    @Override
    public JsonResult<Boolean> checkDeviceAuthBatch(TokenUser user, List<Long> carIds) {
        if (user == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (CollectionUtils.isEmpty(carIds)) {
            JsonResponseUtil.succ(Collections.emptyList());
        }
        return JsonResponseUtil.succ(userService.checkDeviceAuth(user, carIds));
    }
    
    @Override
    public JsonResult<List<Long>> filterUserAuth(TokenUser user, List<Long> carIds) {
        if (user == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (CollectionUtils.isEmpty(carIds)) {
           return JsonResponseUtil.succ(Collections.emptyList());
        }
        return JsonResponseUtil.succ(userService.filterUserAuth(user, carIds));
    }



    @ApiOperation (value = "根据账号信息获取当前账号信息下，三级经销商用户信息")
    @GetMapping ("/getUserByAccounts")
    @Override
    public JsonResult<List<RemoteUserEnterpriseSimpleDto>> getUserByAccounts (@RequestParam ("accounts") List<String> accounts,@RequestParam("queryMaxLevel") Integer queryMaxLevel) {

        return JsonResponseUtil.succ(userQueryService.queryUserByEntIdsWithQueryLevelAndType(accounts, queryMaxLevel,1));
    }

    @Override
    @GetMapping("/getOrdinaryUserByAccounts")
    public JsonResult<List<RemoteUserEnterpriseSimpleDto>> getOrdinaryUserByAccounts (@RequestParam ("accounts") List<String> accounts, @RequestParam ("queryMinLevel") Integer queryMinLevel) {

        return JsonResponseUtil.succ(userQueryService.queryUserByEntIdsWithQueryLevelAndType(accounts, queryMinLevel,2));
    }

}
