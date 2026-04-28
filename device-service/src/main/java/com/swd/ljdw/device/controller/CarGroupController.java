package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarGroupService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteCarGroupService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.convertor.CarGroupConvertor;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.device.service.CarGroupService;
import com.swd.ljdw.device.service.CarManagerService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 车辆分组
 *
 * @author Leon 2017年2月24日 下午5:51:05
 */

@Api(tags = "车辆分组")
@RestController
@RequestMapping(RemoteCarGroupService.PATH)
public class CarGroupController extends AbstractController implements RemoteCarGroupService {

    @Autowired
    private CarGroupService carGroupService;
    @Autowired
    private CarService carService;
    @Autowired
    private CarManagerService carManagerService;

    @ApiOperation("获取分组信息")
    @GetMapping("/getAll")
    public JsonResult<List<CarGroupDto>> getAll() {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(carGroupService.getAllCarGroup(tokenUser));
    }

    @ApiOperation("获取分组信息")
    @GetMapping("/listCarGroupByEntId")
    public JsonResult<List<CarGroupDto>> listCarGroupByEntId(@RequestParam(required = false) Long entId) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(carGroupService.listCarGroupByEntId(tokenUser, entId));
    }

    /* 添加 */
    @ApiOperation("添加车辆分组")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carGroup", value = "车辆分组", dataType = "CarGroupDto", dataTypeClass = CarGroupDto.class)
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.INSERT)
    // @RequiresPermissions("device:group:add")
    @PostMapping("/add")
    public JsonResult<Long> add(@RequestBody CarGroupDto carGroup) {
        TokenUser tokenUser = getTokenUser();
        /* 校验 */
        Assert.hasLength(carGroup.getName(), DetailedErrorType.PARAM_IS_NULL);
        // 设备名称最多只能输入50个字符
        if (carGroup.getName().length() > BatchLimitConstant.MAX_COUNT_50) {
            throw new BaseException(ErrorTranslateCode.GROUP_NAME_LENGTH_LIMIT);
        }
        return JsonResponseUtil.succ(carGroupService.insert(tokenUser, carGroup));
    }

    @OperationLog(module = BusinessType.CAR, action = OperationType.INSERT)
    @RequiresPermissions("device:group:add")
    @ApiOperation(value = "批量添加")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carGroupsString", value = "车辆组字符串", dataType = "String", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/addBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> addBatch(String carGroupsString) {
        TokenUser user = getTokenUser();
        //校验
        Assert.isNotBank(carGroupsString, DetailedErrorType.PARAM_IS_NULL);
        List<CarGroupMsgDto> carGroups = JSON.parseArray(carGroupsString, CarGroupMsgDto.class);
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        for (CarGroupMsgDto carGroup : carGroups) {
            Assert.notNull(carGroup.getName(), DetailedErrorType.PARAM_IS_NULL);
            Assert.notNull(carGroup.getUserId(), DetailedErrorType.PARAM_IS_NULL);
            carGroup.setObjectId(objectDto.getObjectId());
            carGroup.setObjectType(objectDto.getObjectType());
        }
        carGroupService.addBatch(carGroups);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("修改")
    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    // @RequiresPermissions("device:group:update")
    @PostMapping("/update")
    public JsonResult<Integer> update(@RequestBody CarGroupUpdateReqDto carGroupDto) {
        //校验
        Assert.notNull(carGroupDto.getCarGroupId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carGroupDto.getName(), DetailedErrorType.PARAM_IS_NULL);
        // 设备名称最多只能输入50个字符
        if (carGroupDto.getName().length() > BatchLimitConstant.MAX_COUNT_50){
            throw new BaseException(ErrorTranslateCode.GROUP_NAME_LENGTH_LIMIT);
        }
        carGroupService.update(CarGroupConvertor.INSTANCE.saveDtoFromUpdateReqDto(carGroupDto));
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "修改分组排序")
    @PostMapping( "/updateSort")
    public JsonResult<Integer> updateSort(@RequestBody CarGroupDragSortDto carGroupDragSortDto) {
        TokenUser tokenUser = getTokenUser();
        if (Objects.isNull(carGroupDragSortDto.getSource())||
                Objects.isNull(carGroupDragSortDto.getSource().getCarGroupId())||
                Objects.isNull(carGroupDragSortDto.getTarget())||
                Objects.isNull(carGroupDragSortDto.getTarget().getCarGroupId())){

            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        carGroupService.updateSort(carGroupDragSortDto, tokenUser);
        return JsonResponseUtil.succ();
    }

    @OperationLog(module = BusinessType.CAR, action = OperationType.UPDATE)
    @RequiresPermissions("device:group:update")
    @ApiOperation(value = "批量修改分组接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carGroups", value = "车辆分组信息", dataType = "String", dataTypeClass = String.class)
    })
    @RequestMapping(value = "/updateBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> updateBatch(String carGroups) {
        if (StringUtils.isBlank(carGroups)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        List<CarGroupDto> carGroupDtoList = JSON.parseArray(carGroups, CarGroupDto.class);
        for (CarGroupDto carGroupDto : carGroupDtoList) {
            //校验
            Assert.notNull(carGroupDto.getCarGroupId(), DetailedErrorType.PARAM_IS_NULL);
            Assert.hasLength(carGroupDto.getName(), DetailedErrorType.PARAM_IS_NULL);
        }
        carGroupService.updateBatch(carGroupDtoList);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carGroupId", value = "车辆分组id", dataType = "Integer", dataTypeClass = Integer.class)
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.DELETE)
    // @RequiresPermissions("device:group:delete")
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> del(@RequestParam Long carGroupId) {
        TokenUser tokenUser = getTokenUser();
        //校验
        Assert.notNull(carGroupId, DetailedErrorType.PARAM_IS_NULL);
        List<CarGroupSimpleDto> carGroupDtos = carService.getCarByGroupId(tokenUser.getEntId(), carGroupId);
        carGroupService.del(carGroupId, tokenUser);
        if (CollectionUtils.isNotEmpty(carGroupDtos)) {
            List<Long> carIds = carGroupDtos.stream().map(CarGroupSimpleDto::getCarId).collect(Collectors.toList());
            carManagerService.updateCarJoin(carIds);
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation("划拨分组")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carGroupId", value = "目标分组id", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "设备id", required = true, dataType = "Long")
    })
    @RequiresPermissions("device:transfer:group:batch")
    @PostMapping(value = "/moveCarToGroup")
    public JsonResult<Integer> moveCarToGroup(@RequestParam Long carGroupId,@RequestParam Long carId) {
        TokenUser user = getTokenUser();
        //划拨到默认分组
        carGroupService.moveCarToGroup(carGroupId, carId, user);
        carManagerService.updateCarJoin(Lists.newArrayList(carId));
        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量转移分组接口")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carGroupId", value = "分组id", required = true, dataType = "int", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "carIds", value = "车辆id列表，多个车辆以英文逗号分隔 (与imei列表二选一，都传以车辆id列表为准)", dataType = "string", dataTypeClass = String.class),
            @ApiImplicitParam(name = "imeis", value = "imei列表，多个车辆以英文逗号分隔 (与车辆id列表二选一，都传以车辆id列表为准)", dataType = "string", dataTypeClass = String.class)
    })
    @OperationLog(module = BusinessType.CAR, action = OperationType.TRANS)
    @RequestMapping(value = "/moveCarToGroupBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> moveCarToGroupBatch(Long carGroupId, String carIds, String imeis) {
        TokenUser tokenUser = getTokenUser();
        //校验
        Assert.notNull(carGroupId, DetailedErrorType.PARAM_IS_NULL);
        List<Long> carIdList = null;
        if (StringUtil.isNotBlank(carIds)) {
            carIdList = StringUtil.getLongList(carIds);
        } else if (StringUtil.isNotBlank(imeis)) {
            carIdList = carService.getByImeiBatch(imeis.split(","));
        }
        Assert.notEmptyCollect(carIdList, DetailedErrorType.PARAM_IS_NULL);
        Assert.maxSizeLimitCollect(carIdList, ErrorTranslateCode.COLLECTION_MAX_SIZE_LIMIT_ERRROR, BatchLimitConstant.MAX_COUNT_500);
        //划拨到默认分组
        carGroupService.moveCarToGroupBatch(carGroupId, carIdList, tokenUser);
        carManagerService.updateCarJoin(carIdList);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "获取分组及设备（基本）信息", notes = "默认展开默认分组下的所有设备")
    @ApiImplicitParam(name = "req", value = "分组请求对象", dataType = "CarGroupReq", dataTypeClass = CarGroupReq.class)
    @GetMapping("/getBaseCarGroups")
    public JsonResult<List<CarGroupDto>> getBaseCarGroups(CarGroupReq req) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        String lang = user.getLang();
        Long userId = user.getUserId();
        if (req.getCarGroupId() != null && req.getCarGroupId() < 0) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (req.getTargetUserId() != null && !req.getTargetUserId().equals(user.getUserId())) {
            if (!user.getUserType().equals(UserConstant.ACCOUNT_ADMIN)) {
                //鉴权
                authUserOperaCar(user.getUserType(), user.getUserId(), UserConstant.ACCOUNT_AGENT, req.getTargetUserId());
            }
            userId = req.getTargetUserId();
        }
        if (Objects.isNull(req.getObjectId())||Objects.isNull(req.getObjectType())){
            req.setObjectId(objectDto.getObjectId());
            req.setObjectType(objectDto.getObjectType());
        }
        req.setUserId(userId);
        return JsonResponseUtil.succ(carGroupService.getCarGroups(req, lang));
    }

    @ApiOperation("根据车辆id查询, 不传组织ID，返回登录用户组织的分组")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "userId", value = "用户id")
    })
    @PostMapping(value = "/listCarGroupByEntIds")
    public JsonResult<List<CarGroupDto>> listCarGroupByEntIds(@RequestBody ListCarGroupsByEntIdsReq req) {
        return JsonResponseUtil.succ(carGroupService.getByEntIds(req));
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.api.CarGroupDto> getByCarGroupIdApi(Long carGroupId){
        return JsonResponseUtil.succ(BeanUtil.copyProperties(carGroupService.getByCarGroupId(carGroupId), com.swd.ljdw.api.pojo.device.api.CarGroupDto.class));
    }

    @Override
    public JsonResult<com.swd.ljdw.api.pojo.device.api.CarGroupDto> getByCarGroupId(Long carGroupId) {
        CarGroupDto carGroupDto = carGroupService.getByCarGroupId(carGroupId);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(carGroupDto, com.swd.ljdw.api.pojo.device.api.CarGroupDto.class));
    }
}