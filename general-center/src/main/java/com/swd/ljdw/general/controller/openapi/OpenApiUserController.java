package com.swd.ljdw.general.controller.openapi;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteStructureService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.device.RemoteCarStatusCountReqDto;
import com.swd.ljdw.api.pojo.device.RemoteUser;
import com.swd.ljdw.api.pojo.device.RemoteUserVo;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.api.User;
import com.swd.ljdw.api.pojo.user.enterprise.CreateEnterpriseResDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetParentUserInfoResDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.convertor.UserConvertor;
import com.swd.ljdw.general.entity.api.user.UserVo;
import com.swd.ljdw.general.service.impl.AuthServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @Description OpenApiUserController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api(value = "开放api用户接口")
@RequestMapping("openapi/user")
public class OpenApiUserController extends AbstractController {

    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private RemoteStructureService remoteStructureService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private AuthServiceImpl authService;
    @Autowired
    private RemoteCarService remoteCarService;

    @ApiOperation(value = "登录", notes = "用户登录的接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "登录名", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "password", value = "登录密码", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "timeZoneSecond", value = "相对UTC时间毫秒数(默认东八区8x3600)", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "lang", value = "国家语言代码(默认简体中文)zh_CN/zh_HK", dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/login", method = {RequestMethod.POST, RequestMethod.GET})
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


    /**
     * 首页-车辆状态统计（与getDeviceOview接口共用方法）
     * @param includeSubFlag 是否包含下级
     * @param targetUserId   目标用户id
     */
    @ApiOperation(value = "获取用户设备状态数量", notes = "根据条件获取用户设备状态数量", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "includeSubFlag", value = "是否包含下级", dataType = "boolean", paramType = "form"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id", required = false, dataType = "long", paramType = "form")
    })
    @RequestMapping(value = "/getCarStatusCount", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<RemoteUserVo> getCarStatusCount(Boolean includeSubFlag, Long targetUserId, Integer internalStatus) {
        TokenUser user = getTokenUser();
        if (targetUserId != null && !user.getUserId().equals(targetUserId)) {
//            authService.authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, targetUserId);
            RemoteUserResDto remoteUserResDto = remoteUserService.getByUserId(targetUserId).getData();
            if (remoteUserResDto == null) {
                return JsonResponseUtil.fail(ErrorTranslateCode.USER_NO_EXIST);
            }
            BeanUtil.copyProperties(remoteUserResDto, user);
        }
        RemoteCarStatusCountReqDto remoteCarStatusCountReqDto = new RemoteCarStatusCountReqDto();
        remoteCarStatusCountReqDto.setUser(BeanUtil.copyProperties(user, RemoteUser.class));
        remoteCarStatusCountReqDto.setIncludeSubFlag(includeSubFlag);
        remoteCarStatusCountReqDto.setTargetUserId(targetUserId);
        return remoteStructureService.getCarStatusCount(remoteCarStatusCountReqDto);
    }

    @ApiOperation(value = "根据用户ID查询用户信息", notes = "根据用户ID查询用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户ID", dataType = "Long", dataTypeClass = Long.class, paramType = "query")
    })
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<UserVo> getByUserId(String token, Long userId) {
        TokenUser userToken = getTokenUser();
        JsonResult<RemoteUserVo> jsonResult = remoteUserService.getByUserIdApi(userToken, userId);
        if (Objects.isNull(jsonResult.getData())) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        return JsonResponseUtil.succ(BeanUtil.copyProperties(jsonResult.getData(), UserVo.class));
    }

    
    /* 获取直属子代理商 */
    @ApiOperation(value = "获取直属子代理商")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "parentId", value = "父代理商ID")
    })
    @RequestMapping(value = "/getByParentId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteUserResDto>> getByParentId(String token, Long parentId) {
        TokenUser user = getTokenUser();
        return remoteEnterpriseService.getByParentId(user, parentId);
    }

    @ApiOperation("根据父id导出")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "parentId", value = "父id")
    })
    @RequestMapping(value = "/exportByParentId",method = {RequestMethod.POST,RequestMethod.GET})
    public void exportByParentId(String token, Long parentId, HttpServletResponse response) {
        JsonResult<RemoteExportResDto> result = remoteEnterpriseService.getByParentIdForExport(parentId);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())) {
            return;
        }
        ExportExcelUtils.exportExcel(response, "My clients", result.getData().getTableHeads(), result.getData().getResult(), true);
    }

    /* 根据父id分页查询 */
    @ApiOperation(value = "根据父id分页查询", notes = "根据父id分页查询用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "登录令牌", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "parentId", value = "父id", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "每页数据条数", dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageNO", value = "当前页码", dataType = "Integer", paramType = "query")
    })
    @RequestMapping(value = "/getByParentIdPage", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<RemoteUserResDto>> getByParentIdPage(String token, Long parentId, Integer rowCount, Integer pageNO) {
        TokenUser tokenUser = getTokenUser();
        if (parentId == null) {
            parentId = tokenUser.getUserId();
        } else {
            authService.checkEntAuth(tokenUser, parentId);
        }
        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null) {
            pageNO = 1;
        }
        return remoteEnterpriseService.getByParentIdPageApi(parentId, rowCount, pageNO);
    }

    @ApiOperation(value = "添加用户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "user", value = "用户")
    })
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.INSERT)
    @RequestMapping(value = "/add", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<User> add(String token, User user) {
        TokenUser tokenUser = getTokenUser();
        /* 校验 */
        String lang = tokenUser.getLang();
        Assert.hasLength(user.getUserName(), DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.notNull(user.getUserType(), DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.notNull(user.getParentId(), DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.hasLength(user.getName(), DetailedErrorType.PARAM_IS_NULL, lang);
        Assert.hasLength(user.getPassword(), DetailedErrorType.PARAM_IS_NULL, lang);
        JsonResult<CreateEnterpriseResDto> result = remoteEnterpriseService.createForApi(UserConvertor.INSTANCE.toCreateEnterpriseReqDto(user));
        if (JsonResponseUtil.isFail(result.getRet())) {
            return JsonResponseUtil.of(result, dto -> null);
        }
        CreateEnterpriseResDto data = result.getData();
        user.setUserId(data.getEntId());
        String parentLink = data.getParentLink();
        List<String> list = Arrays.asList(parentLink.split("\\."));
        Collections.reverse(list);
        user.setParentLink(String.join(".", list));
        user.setIndexParentLink("." + parentLink);
        user.setJoinTime(DateTimeUtil.FULL_DATE_TIME_FORMATTER.format(data.getCreateTime()));
        user.setUpdateTime(DateTimeUtil.FULL_DATE_TIME_FORMATTER.format(data.getCreateTime()));// 插入时两者相同
        user.setPassword(null);
        user.setToken(null);
        return JsonResponseUtil.succ(user);
    }

    @ApiOperation("更新用户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "user", value = "用户")
    })
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.UPDATE)
    @RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<User> update(String token, User user) {
        JsonResult<Void> result = remoteEnterpriseService.updateForApi(UserConvertor.INSTANCE.toUpdateEnterpriseReqDto(user));
        if (JsonResponseUtil.isFail(result.getRet())) {
            return JsonResponseUtil.of(result, dto -> null);
        }
        user.setToken(null);
        return JsonResponseUtil.succ(user);
    }

    @ApiOperation(value = "删除用户", notes = "根据用户id删除用户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "Long", paramType = "query")
    })
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.DELETE)
    @RequestMapping(value = "/del", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<Void> del(String token, Long userId) {
        return remoteEnterpriseService.delForApi(userId);
    }

    @ApiOperation("修改密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "oldPassword", value = "旧密码", required = false),
            @ApiImplicitParam(name = "newPassword", value = "新密码", required = false)
    })
    @RequestMapping(value = "/updatePsw", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> updatePsw(String token, String oldPassword, String newPassword) {
        return remoteUserService.updatePsw(oldPassword, newPassword);
    }

    @ApiOperation("重置密码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = false, dataType = "String"),
            @ApiImplicitParam(name = "type", value = "类型", dataType = "Integer"),
            @ApiImplicitParam(name = "id", value = "id", dataType = "Long"),
            @ApiImplicitParam(name = "password", value = "密码", dataType = "String")
    })
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.UPDATE)
    @RequestMapping(value = "/resetPsw", method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<Void> resetPsw(String token, Integer type, Long id, String password) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(type, DetailedErrorType.PARAM_IS_NULL, tokenUser.getLang());
        Assert.notNull(id, DetailedErrorType.PARAM_IS_NULL, tokenUser.getLang());
        Assert.hasLength(password, DetailedErrorType.PARAM_IS_NULL, tokenUser.getLang());

        if (Objects.equals(type, UserConstant.ACCOUNT_CAR)) {
            return remoteCarService.resetPswForApi(id, password);
        } else if (Objects.equals(type, UserConstant.ACCOUNT_USER) ||
                Objects.equals(type, UserConstant.ACCOUNT_AGENT) ||
                Objects.equals(type, UserConstant.ACCOUNT_ADMIN)) {
            return remoteEnterpriseService.resetPasswordForApi(id, password);
        }
        return JsonResponseUtil.succ();
    }

    /* 获取代理商信息 */
    @ApiOperation("获取代理商信息")
    @ApiImplicitParam(name = "token", value = "用户Token", dataType = "String")
    @RequestMapping(value = "/getParentUserInfo", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<User> getParentUserInfo(String token) {
        JsonResult<GetParentUserInfoResDto> jsonResult = remoteEnterpriseService.getParentUserInfoForApi();
        if (JsonResponseUtil.isFail(jsonResult.getRet())) {
            return JsonResponseUtil.of(jsonResult, dto -> null);
        }

        return JsonResponseUtil.succ(UserConvertor.INSTANCE.fromGetParentUserInfoResDto(jsonResult.getData()));
    }

    @ApiOperation("转移用户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "被转移用户id", required = false, dataType = "必填"),
            @ApiImplicitParam(name = "targetUserId", value = "转移父级id", required = false, dataType = "必填")
    })
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.TRANS)
    @RequestMapping(value = "/tranUser", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> tranUser(String token, Long userId, Long targetUserId) {
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL);
        return remoteEnterpriseService.tranUserBatchForApi(Objects.toString(userId), targetUserId);
    }

    @ApiOperation("批量转移客户")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userIds", value = "需要转移的客户id", required = false),
            @ApiImplicitParam(name = "targetUserId", value = "转移目标客户", required = false)
    })
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.TRANS)
    @RequestMapping(value = "/tranUserBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> tranUserBatch(String token, String userIds, Long targetUserId) {
        return remoteEnterpriseService.tranUserBatchForApi(userIds, targetUserId);
    }

    @ApiOperation("获取用户基本信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户编号（默認自身）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "head", value = "1: 加载头像 0 ：不加载头像", required = false, dataType = "boolean")
    })
    @GetMapping("/info")
    public JsonResult<UserVo> getUserById(Long userId, Boolean head) {
        TokenUser userToken = getTokenUser();
        JsonResult<RemoteUserVo> jsonResult = remoteUserService.getByUserIdApi(userToken, userId);
        if (Objects.isNull(jsonResult.getData())) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        UserVo userVo = BeanUtil.copyProperties(jsonResult.getData(), UserVo.class);
        if (Objects.isNull(head) || !head) {
            userVo.setImageURL(null);
        }
        userVo.setPassword(null);
        return JsonResponseUtil.succ(userVo);
    }
}
