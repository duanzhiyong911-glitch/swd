package com.swd.ljdw.device.controller;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteCarMaintenanceMsgService;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceMsgResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceRemoveReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarMaintenanceUpdateReqDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.constant.CarMaintenanceConstant;
import com.swd.ljdw.device.entity.dto.CarMaintenanceMsgDto;
import com.swd.ljdw.device.entity.dto.CommomMsgReqDto;
import com.swd.ljdw.device.entity.pojo.CarMaintenance;
import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;
import com.swd.ljdw.device.feign.PositionTotalArchiveService;
import com.swd.ljdw.device.service.CarMaintenanceMsgService;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author saiuna
 * @date 2021-04-27 09:55:31
 */
@Api(tags = "车辆保养信息")
@RestController
@RequestMapping(RemoteCarMaintenanceMsgService.PATH)
public class CarMaintenanceMsgController extends AbstractController implements RemoteCarMaintenanceMsgService {
    @Autowired
    private CarMaintenanceMsgService carMaintenanceMsgService;
    @Autowired
    private PositionTotalArchiveService positionTotalArchiveService;
    /**
     * 列表
     * @author saiuna
     * @date 2021-04-27 09:55:31
     */
    @ApiOperation("获取保养提醒消息")
    @GetMapping("/list")
    public JsonResult<List<CarMaintenanceMsgDto>> getMaintenanceMsgList(CommomMsgReqDto req){
        TokenUser user = getTokenUser();

        Map<String, Object> params = JSON.parseObject(JSON.toJSONString(req), HashMap.class);
        params.put("fkId", user.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(user.getUserType()));
        if(StringUtil.isNotBlank(req.getState())){
            List<Integer> states = Arrays.stream(req.getState().split(",")).map(Integer::parseInt).collect(Collectors.toList());
            params.remove("state");
            params.put("states", states);
        }
        Integer count = carMaintenanceMsgService.getListCount(params);

        List<CarMaintenanceMsgDto> maintenanceMsgs = new ArrayList<>(Math.min(count, req.getPageSize()));
        if (count > 0) {
            maintenanceMsgs = carMaintenanceMsgService.getList(params);
            for (CarMaintenanceMsgDto carMaintenanceMsg : maintenanceMsgs){
                PositionTotalArchive positionTotalArchive = positionTotalArchiveService.selectById(carMaintenanceMsg.getCarId());
                carMaintenanceMsg.setMileages(new BigDecimal(positionTotalArchive.getMileages()));
                carMaintenanceMsg.setUserName(user.getNickName());
                checkMaintenanceStatus(carMaintenanceMsg);
            }
        }
        return JsonResponseUtil.succ(maintenanceMsgs, count, req);
    }

    private void checkMaintenanceStatus(CarMaintenanceMsgDto maintenance) {
        //判断保养状态
        if (maintenance.getState() != null){
            //判断是否禁用
            if (CarMaintenanceConstant.NOT_DISABLE.equals(maintenance.getDisable())){
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.WARNED_STATUS);
            }else {
                maintenance.setMaintenanceStatus(CarMaintenanceConstant.EXPIRED_STATUS);
            }
        }
    }

    @ApiOperation("保养提醒详情")
    @ApiImplicitParam(name = "detailId", value = "输入的是maintainMsgId：e5301cf8-9777-46c7-a339-056479ee1702", required = true, dataType = "String", dataTypeClass = String.class)
    @GetMapping("/info")
    public JsonResult<CarMaintenance> getMaintenanceMsgInfo(@RequestParam("detailId") String detailId){
        CarMaintenance carMaintenance =carMaintenanceMsgService.getInfoByMaintainMsgId(detailId);
        return JsonResponseUtil.succ(carMaintenance);
    }

    @ApiOperation("批量已读保养提醒消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "多个id", required = false, dataType = "String", dataTypeClass = String.class),
    })
    @PutMapping("/updateReadByIds")
    public JsonResult updateReadByIds(String ids) {
        if (StringUtil.isBlank(ids)) {
            return JsonResponseUtil.succ();
        }
        TokenUser user = getTokenUser();
        carMaintenanceMsgService.updateReadBatch(ids, user.getUserId(),FkIdType.fromUserType(user.getUserType()));
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新-全部已读保养提醒消息")
    @PutMapping("/updateReadAll")
    public JsonResult updateReadAll() {
        TokenUser user = getTokenUser();
        carMaintenanceMsgService.updateReadAll(user.getUserId(),FkIdType.fromUserType(user.getUserType()),null);
        return JsonResponseUtil.succ();
    }

    /**
     * 删除
     * @author saiuna
     * @date 2021-04-27 09:55:31
     */
    @ApiOperation(value = "根据多个id删除", notes = "")
    @ApiImplicitParam(name = "maintainMsgIds", value = "保养消息ID", dataType = "String", dataTypeClass = String.class)
    @OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
    @DeleteMapping(value = "/deleteByIds")
    public JsonResult deleteByIds(String maintainMsgIds){
        if (StringUtil.isBlank(maintainMsgIds)) {
            return JsonResponseUtil.succ();
        }
        TokenUser user = getTokenUser();
        String[] ids = maintainMsgIds.split(",");

        carMaintenanceMsgService.removeByIds(Arrays.asList(ids), user.getUserId(), FkIdType.fromUserType(user.getUserType()));
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "根据多个id删除", notes = "")
    @ApiImplicitParam(name = "maintainMsgIds", value = "保养消息ID", required = true)
    @GetMapping(value = "/new/deleteByIds")
    public JsonResult<Void> deleteById(@RequestParam("maintainMsgIds") String maintainMsgIds){
        if (StringUtil.isBlank(maintainMsgIds)) {
            return JsonResponseUtil.succ();
        }
        TokenUser user = getTokenUser();
        String[] ids = maintainMsgIds.split(",");

        carMaintenanceMsgService.removeByIds(Arrays.asList(ids), user.getUserId(), FkIdType.fromUserType(user.getUserType()));
        return JsonResponseUtil.succ();
    }

    @OperationLog(module = BusinessType.MESSAGE, action = OperationType.DELETE)
    @ApiOperation(value = "删除所有消息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "readFlag", value = "是否已读", dataType = "Boolean", dataTypeClass = Boolean.class),
    })
    @DeleteMapping(value = "/deleteAll")
    public JsonResult deleteAll(Boolean readFlag) {
        TokenUser user = getTokenUser();
        carMaintenanceMsgService.deleteAll(user.getUserId(),FkIdType.fromUserType(user.getUserType()),readFlag);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping(value = "/getListCount")
    public JsonResult<RemoteCarMaintenanceMsgResDto> getListCount(@RequestBody RemoteCarMaintenanceMsgReqDto reqDto) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", reqDto.getUserId());
        params.put("fkIdType", FkIdType.fromUserType(reqDto.getUserType()));
        params.put("readFlag", reqDto.getReadFlag());
        Integer listCount = carMaintenanceMsgService.getListCount(params);
        return JsonResponseUtil.succ(new RemoteCarMaintenanceMsgResDto(listCount));
    }

    @Override
    @PostMapping(value = "/deleteAll")
    public JsonResult<Void> deleteAll(@RequestBody RemoteCarMaintenanceMsgReqDto reqDto) {
        carMaintenanceMsgService.deleteAll(reqDto.getUserId(), reqDto.getUserType(), reqDto.getReadFlag());
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping(value = "/removeByIds")
    public JsonResult<Void> removeByIds(@RequestBody RemoteCarMaintenanceRemoveReqDto reqDto) {
        carMaintenanceMsgService.removeByIds(reqDto.getMaintainMsgIds(), reqDto.getUserId(), reqDto.getUserType());
        return JsonResponseUtil.succ();
    }

    @Override
    @GetMapping(value = "/updateAllReadByUser")
    public JsonResult<Void> updateAllReadByUser(Long userId, Integer userType) {
        carMaintenanceMsgService.updateAllReadByUser(userId, userType);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping(value = "/updateReadByIdsBatch")
    public JsonResult<Void> updateReadByIdsBatch(@RequestBody RemoteCarMaintenanceUpdateReqDto reqDto) {
        carMaintenanceMsgService.updateReadByIdsBatch(reqDto.getIds(), reqDto.getUserId(), reqDto.getUserType());
        return JsonResponseUtil.succ();
    }

}
