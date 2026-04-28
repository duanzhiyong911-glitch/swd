package com.swd.ljdw.user.controller.fleet;

import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.pojo.PlaceGroup;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.UserConfigDao;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * @author huangjd
 * @date 2024/7/5 15:59
 */
@Api(tags = "车队版用户偏好")
@RestController
@RequestMapping("/fleet/placeGroup")
public class FleetPlaceGroupController extends AbstractController {

    @Autowired
    private PlaceGroupService placeGroupService;
    @Autowired
    private UserConfigDao userConfigDao;
    @Autowired
    private UserService userService;


    @ApiOperation(value = "根据对象查询", httpMethod = "GET", response = JsonResult.class)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "targetObjectId", value = "目标对象ID", dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "objectType", value = "目标对象类型 1.组织 2.部门 3.个人", dataType = "Integer", dataTypeClass = Integer.class, paramType = "query")
    })
    @GetMapping(value = "/getByObject")
    public JsonResult<List<PlaceGroup>> getByObject(Integer mapType, Long targetObjectId, Integer objectType) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(placeGroupService.getPalceAndGroupByObjectType(userToken, mapType, targetObjectId, objectType));
    }

    @ApiOperation(value = "根据地点名称搜索地点分组", notes = "根据地点名称搜索地点分组及其下面的地点")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "name", value = "地点名称", required = true, dataType = "String", dataTypeClass = String.class, paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "地图类型（默认为百度地图）", dataType = "int", dataTypeClass = Integer.class, paramType = "query"),
            @ApiImplicitParam(name = "targetObjectId", value = "目标对象id", dataType = "long", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "objectType", value = "目标对象类型  1.组织 2.部门 3.个人", dataType = "long", dataTypeClass = Long.class, paramType = "query")
    })
    @GetMapping(value = "/query")
    public JsonResult<List<PlaceGroup>> query(String name, @RequestParam(defaultValue = "1", required = false) Integer mapType, Long targetObjectId, Integer objectType) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(placeGroupService.query(name, mapType, targetObjectId, objectType, userToken));
    }

    @ApiOperation(value = "查询所有分组", notes = "查询指定对象下的所有地点分组")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetObjectId", value = "目标对象id", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "objectType", value = "目标对象类型 1.组织 2.部门 3.个人", required = true, dataType = "Long", dataTypeClass = Long.class, paramType = "query")
    })
    @GetMapping(value = "/getAll")
    public JsonResult<List<PlaceGroup>> getAll(Long targetObjectId, Integer objectType) {
        TokenUser userToken = getTokenUser();
        if(targetObjectId == null && objectType == null){
            ObjectDto objectDto = UserUtils.getObjectDto(userToken);
            targetObjectId = objectDto.getObjectId();
            objectType = objectDto.getObjectType();
        }
        return JsonResponseUtil.succ(placeGroupService.getByObject(targetObjectId, objectType));
    }

    @ApiOperation("添加分组")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "placeGroup", value = "分组信息", dataType = "PlaceGroup", dataTypeClass = PlaceGroup.class, paramType = "body")
    })
    @PostMapping(value = "/add")
    @Transactional(rollbackFor = Exception.class)
    public JsonResult<Long> add(@RequestBody PlaceGroup placeGroup) {
        TokenUser userToken = getTokenUser();
        if (StringUtil.isBlank(placeGroup.getName())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        if (placeGroup.getName().length() > BatchLimitConstant.MAX_COUNT_100) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        placeGroup.setSequence(placeGroup.getSequence() == null?1:placeGroup.getSequence());
        placeGroup.setRemark(placeGroup.getRemark() == null?"":placeGroup.getRemark());
        ObjectDto objectDto = UserUtils.getObjectDto(userToken);
        placeGroup.setObjectId(objectDto.getObjectId());
        placeGroup.setObjectType(objectDto.getObjectType());
        List<PlaceGroup> placeGroups = placeGroupService.getByObjectTypeAndName(userToken.getUserType(), userToken.getUserId(), placeGroup.getName());
        if (!placeGroups.isEmpty()) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        return JsonResponseUtil.succ(placeGroupService.insert(placeGroup));
    }

    @ApiOperation("修改地点分组信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "placeGroup", value = "地点分组", required = true, dataType = "PlaceGroup", dataTypeClass = PlaceGroup.class, paramType = "body")
    })
    @PostMapping(value = "/update")
    public JsonResult<Void> update(@RequestBody PlaceGroup placeGroup) {
        TokenUser tokenUser = getTokenUser();
        Optional.ofNullable(placeGroup.getPlaceGroupId()).orElseThrow(()->new BaseException(DetailedErrorType.PARAM_IS_NULL));
        PlaceGroup placeGroupDB = placeGroupService.getById(placeGroup.getPlaceGroupId());
        Optional.ofNullable(placeGroupDB).orElseThrow(()->new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
        if (placeGroup.getName() != null) {
            placeGroupDB.setName(placeGroup.getName());
        }
        if (placeGroup.getSequence() != null) {
            placeGroupDB.setSequence(placeGroup.getSequence());
        }
        if (placeGroup.getRemark() != null) {
            placeGroupDB.setRemark(placeGroup.getRemark());
        }
        placeGroupService.update(placeGroupDB);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "删除场所分组")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "placeGroupId", value = "场所分组ID", dataType = "Integer", dataTypeClass = Integer.class, required = true)
    })
    @PostMapping(value = "/del")
    public JsonResult<Void> del(@RequestParam Integer placeGroupId) {
        placeGroupService.delete(placeGroupId);
        return JsonResponseUtil.succ();
    }

}
