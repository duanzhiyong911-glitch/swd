package com.swd.ljdw.general.controller.openapi;

import com.google.api.client.util.Lists;
import com.swd.ljdw.api.feign.device.RemoteSearchService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.api.pojo.device.api.TreeCar;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2025/2/19
 */
@RestController
@Slf4j
@Api(value = "开放api查询接口")
@RequestMapping("openapi/search")
public class OpenApiSearchController extends AbstractController {
    @Autowired
    private RemoteSearchService remoteSearchService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    /* 根据imei号批量搜索 */
    @ApiOperation(value = "根据IMEI号后几位搜索车辆信息", notes = "根据IMEI号后几位搜索车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/queryByImeiBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarDto>> queryByImeiBatch(String token, String imeis) {
        Assert.hasLength(imeis, DetailedErrorType.PARAM_IS_NULL);
        return remoteSearchService.selectByImeiBatchForApi(imeis);
    }

    /* 搜索返回最后状态数据 */
    @ApiOperation(value = "按状态查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "目标客户"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级"),
            @ApiImplicitParam(name = "name", value = "名称"),
            @ApiImplicitParam(name = "mapType", value = "地图类型, 默认百度")
    })
    @RequestMapping(value = "/searchCarWithStatus", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<TreeCar>> searchCarWithStatus(String token, Long targetUserId,
                                                         @RequestParam(required = false,  defaultValue = "false") Boolean recursion,
                                                         String name,
                                                         @RequestParam(required = false, defaultValue = "1") Integer mapType) {
        TokenUser userToken = getTokenUser();
        Assert.notNull(targetUserId, ErrorTranslateCode.USER_ID_ISNULL);
        Assert.hasLength(name, ErrorTranslateCode.PARAMETER_IS_NULL);
        return remoteSearchService.searchCars(userToken.getEntId(), targetUserId, recursion, name, mapType);
    }

    @ApiOperation(value = "根据用户名或imei查询设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "登录凭证", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "用户名或imei", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/searchByNameOrImei",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<TreeCar>> searchByNameOrImei(String token, String name) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(name, ErrorTranslateCode.PARAMETER_IS_NULL);
        return remoteSearchService.searchByNameOrImei(userToken.getEntId(), name, userToken.getUserType());
    }

    /* 获取车辆父id列表 */
    @ApiOperation(value = "获取车辆父id列表", notes = "获取车辆父id列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户Token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "车辆ID", required = true, dataType = "Long", paramType = "query")
    })
    @RequestMapping(value = "/getCarParentId",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<Long>> getCarParentId(String token, Long carId) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.notNull(carId, ErrorTranslateCode.CAR_ID_ISNULL);
        return remoteSearchService.getCarParentId(userToken.getEntId(), carId);
    }

    /* 获取用户父id列表 */
    @ApiOperation(value = "获取用户父id列表", notes = "根据目标用户id获取该用户的所有父id列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户Token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id", required = true, dataType = "Long", paramType = "query")
    })
    @RequestMapping(value = "/getUserParentId",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<Long>> getUserParentId(String token, Long targetUserId) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.notNull(targetUserId, ErrorTranslateCode.USER_ID_ISNULL);
        return remoteSearchService.getUserParentId(userToken.getEntId(), targetUserId);
    }

    /* 查询用户或者车辆 */
    @ApiOperation(value = "查询用户或车辆", notes = "根据输入的关键字查询用户或车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户token", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "condition", value = "查询条件", dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/queryUserOrCar",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<String>> queryUserOrCar(String token, String condition) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        List<String> nameList = Lists.newArrayList();
        List<User> users = remoteSearchService.queryByUserNameOrName(userToken.getEntId(), condition);
        List<CarDto> cars = remoteSearchService.queryByMachineNameOrImei(userToken.getEntId(), condition);
        users.forEach(user -> nameList.add(user.getName()));
        cars.forEach(car -> nameList.add(car.getMachineName()));
        return JsonResponseUtil.succ(nameList);
    }

    /* 查询用户或者车辆，按查询分类 */

    /***
     * 1 设备， 2 用户
     * @param type
     * @param condition
     * @return
     */
    @ApiOperation(value = "根据类型和条件查询设备或用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "查询类型，1：设备，2：用户", dataType = "int", required = true),
            @ApiImplicitParam(name = "condition", value = "查询条件，支持模糊查询用户名或imei", dataType = "String", required = true),
            @ApiImplicitParam(name = "size", value = "指定返回结果数量", dataType = "int", required = false)
    })
    @RequestMapping(value = "/queryUserOrCarByType",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<String>> queryUserOrCarByType(Integer type, String condition, Integer size) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        List<String> nameList = new ArrayList<>();
        RemoteEnterprise baseEntById = remoteEnterpriseService.getEnterpriseByEntId(userToken.getEntId()).getData();
        Boolean isAdmin = baseEntById.getParentId().equals(UserConstant.ADMIN_PARENT_ID);
        if (type != null) {
            if (type == 2) {
                List<String> usersList = remoteEnterpriseService.queryByUserNameOrNameType(isAdmin, userToken.getEntId(), condition, size);
                nameList.addAll(usersList);
            } else {
                List<String> carsList = remoteSearchService.queryByMachineNameOrImeiType(isAdmin, userToken.getEntId(), condition);
                nameList.addAll(carsList);
            }
        } else {
            List<String> usersList = remoteEnterpriseService.queryByUserNameOrNameType(isAdmin, userToken.getEntId(), condition, size);
            List<String> carsList = remoteSearchService.queryByMachineNameOrImeiType(isAdmin, userToken.getEntId(), condition);
            nameList.addAll(usersList);
            nameList.addAll(carsList);
        }
        return JsonResponseUtil.succ(nameList);
    }

    /* 根据设备名称或者IMEI号查询 */
    @ApiOperation(value = "根据IMEI号后几位搜索车辆", notes = "根据IMEI号后几位搜索车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户Token", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/queryByMachineNameOrImei",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<CarDto>> queryByMachineNameOrImei(String token, String condition) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        List<CarDto> cars = remoteSearchService.queryByMachineNameOrImei(userToken.getUserId(), condition);
        return JsonResponseUtil.succ(cars);
    }

    /* 根据设备名称或者IMEI号查询分页 */
    @ApiOperation(value = "根据设备名称或者IMEI号查询分页", notes = "根据设备名称或者IMEI号查询设备列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户Token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "每页记录数", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageNO", value = "页码", required = false, dataType = "Integer", paramType = "query")
    })
    @RequestMapping(value = "/queryByMachineNameOrImeiPage",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<CarDto>> queryByMachineNameOrImeiPage(String token, String condition, Integer rowCount, Integer pageNO) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        if (rowCount == null || rowCount <= 0) {
            rowCount = 20;
        }
        if (pageNO == null||pageNO <= 0) {
            pageNO = 1;
        }
        List<CarDto> cars = new ArrayList<>();
        JsonResult<List<CarDto>> result = remoteSearchService.queryByMachineNameOrImeiPageAndCount(userToken.getEntType(), userToken.getEntId(), condition, rowCount, pageNO);
        Integer totalCount = result.getTotal();
        List<CarDto> dataCars = result.getData();
        if (totalCount > 0) {
            cars.addAll(dataCars);
        }
        return JsonResponseUtil.succ(cars, totalCount);
    }

    /* 根据用户名或者登录名查询 */
    @ApiOperation(value = "根据用户名或者登录名查询", notes = "根据用户名或者登录名查询用户列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户Token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "condition", value = "查询条件", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/queryByUserNameOrName",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<User>> queryByUserNameOrName(String token, String condition) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        return JsonResponseUtil.succ(remoteSearchService.queryByUserNameOrName(userToken.getEntId(), condition));
    }

    /* 根据客户名或者登录名查询分页 */
    @ApiOperation(value = "根据客户名或者登录名查询分页", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "condition", value = "搜索条件", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示的记录数", required = false, dataType = "Integer", paramType = "query"),
            @ApiImplicitParam(name = "pageNO", value = "当前页码", required = false, dataType = "Integer", paramType = "query")
    })
    @RequestMapping(value = "/queryByUserNameOrNamePage",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<User>> queryByUserNameOrNamePage(String token, String condition, Integer rowCount, Integer pageNO) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        if (rowCount == null) {
            rowCount = 20;
        }
        if (pageNO == null||pageNO.equals(0)) {
            pageNO = 1;
        }
        return remoteEnterpriseService.queryByUserNameOrNamePageAndCount(userToken.getEntId(), condition, rowCount, pageNO);
    }

    /**
     * 根据imei号后几位搜索
     *
     * @param token     用户token
     * @param condition 搜索条件（imei后几位）
     * @return 搜索结果（车辆信息）
     */
    @ApiOperation(value = "根据imei号后几位搜索车辆信息", notes = "根据imei号后几位搜索车辆信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "用户token", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "condition", value = "搜索条件（imei后几位）", required = true, dataType = "String", paramType = "query")
    })
    @RequestMapping(value = "/queryTop1ByImei", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarDto> queryTop1ByImei(String token, String condition) {
        TokenUser userToken = getTokenUser();
        /* 校验 */
        Assert.hasLength(condition, ErrorTranslateCode.PARAMETER_IS_NULL);
        condition = condition.trim();
        CarDto car = remoteSearchService.queryTop1ByImei(userToken, condition);
        return JsonResponseUtil.succ(car);
    }
}
