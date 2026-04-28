package com.swd.ljdw.alarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchAddOrUpdateDto;
import com.swd.ljdw.api.pojo.alarm.api.CarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.alarm.service.CarPathPlanAlarmSwitchService;
import com.swd.ljdw.api.feign.alarm.RemoteCarPathPlanAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.RemoteCarPathPlanAlarmSwitchQueryDto;
import com.swd.ljdw.api.pojo.alarm.RemoteQueryIdsReq;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/7
 */
@Api(tags = "路线告警开关")
@RequestMapping(RemoteCarPathPlanAlarmSwitchService.PATH)
@RestController
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class CarPathPlanAlarmSwitchController extends AbstractController implements RemoteCarPathPlanAlarmSwitchService {

    @Autowired
    private CarPathPlanAlarmSwitchService carPathPlanAlarmSwitchService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;


    /**
     * 删除路线告警
     * */
    @Override
    @ApiOperation(value = "删除路线告警")
    @ApiImplicitParam(name = "id", value = "id")
    @DeleteMapping("/delete")
    public JsonResult<Void> delete(Long id){
        carPathPlanAlarmSwitchService.deleteById(id);
        return JsonResponseUtil.succ();
    }

    /**
     * 批量删除路线告警
     */
    @Override
    @ApiOperation(value = "批量删除路线告警")
    @ApiImplicitParam(name = "ids", value = "多个id")
    @DeleteMapping("/deleteBatch")
    public JsonResult<Void> deleteBatch(@RequestBody Long[] ids){
        carPathPlanAlarmSwitchService.deleteByIds(Arrays.asList(ids));
        return JsonResponseUtil.succ();
    }

    /**
     * 列表查询路线告警
     * */
    @Override
    @ApiOperation(value = "列表查询路线告警")
    @ApiImplicitParam(name = "dto", value = "路线告警查询DTO")
    @PostMapping("/list/query")
    public JsonResult<List<CarPathPlanAlarmVo>> queryList(@RequestBody CarPathPlanAlarmSwitchQueryDto dto){
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        dto.setObjectId(objectDto.getObjectId());
        dto.setObjectType(objectDto.getObjectType());
        IPage<CarPathPlanAlarmVo> pageVO = carPathPlanAlarmSwitchService.queryList(dto);
        return JsonResponseUtil.succ(pageVO.getRecords(), Math.toIntExact(pageVO.getTotal()));
    }

    @Override
    @PostMapping("/queryListFeign")
    public JsonResult<List<CarPathPlanAlarmVo>> queryListFeign(@RequestBody RemoteCarPathPlanAlarmSwitchQueryDto dto) {
        CarPathPlanAlarmSwitchQueryDto queryDto = BeanUtil.copyToEntity(dto, CarPathPlanAlarmSwitchQueryDto.class);
        queryDto.setPageIndex(1);
        queryDto.setPageSize(1000);
        IPage<CarPathPlanAlarmVo> pageVO = carPathPlanAlarmSwitchService.queryList(queryDto);
        return JsonResponseUtil.succ(pageVO.getRecords());
    }

    /**
     * 单路线告警查询
     * */
    @Override
    @ApiOperation(value = "单路线告警查询")
    @ApiImplicitParam(name = "id", value = "id")
    public JsonResult<CarPathPlanAlarmVo> query(Long id){
        return JsonResponseUtil.succ(carPathPlanAlarmSwitchService.query(id));
    }

    @Override
    @ApiOperation(value = "单路线告警查询")
    @ApiImplicitParam(name = "req", value = "req")
    public JsonResult<Map<Long, CarPathPlanAlarmVo>> queryIds(RemoteQueryIdsReq req){
        return JsonResponseUtil.succ(carPathPlanAlarmSwitchService.queryIds(req.getIds()));
    }

    @Override
    @ApiOperation(value = "单路线告警查询")
    public JsonResult<CarPathPlanAlarmVo> queryApi(@RequestParam("id") Long id){
        return this.query(id);
    }

    /**
     * 新增路线告警
     * */
    @Override
    @ApiOperation(value = "新增路线告警")
    @ApiImplicitParam(name = "dto", value = "车辆路径规划报警开关添加或更新参数")
    @PostMapping("/add")
    public JsonResult<Void> add(@RequestBody CarPathPlanAlarmSwitchAddOrUpdateDto dto){
        dto.checkParam();
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        // 校验版本
        List<RemoteValidCarVersionRespDto> invalidCar = remoteCarFunctionService.validCarVersion(
                new RemoteValidCarVersionReqDto(dto.getCarIds(), 1005L)).getData();

        List<Long> validateCarIds = invalidCar.stream().map(RemoteValidCarVersionRespDto::getCarId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(validateCarIds)) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    tokenUser.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        carPathPlanAlarmSwitchService.addOrUpdate(dto,false, getTokenUser());
        return JsonResponseUtil.succ();
    }

    /**
     * 更新路线告警
     * */
    @Override
    @ApiOperation(value = "更新路线告警")
    @ApiImplicitParam(name = "dto", value = "车辆路径规划报警开关添加或更新参数")
    @PutMapping("/update")
    public JsonResult<Void> update(@RequestBody CarPathPlanAlarmSwitchAddOrUpdateDto dto){
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        // 校验版本
        List<RemoteValidCarVersionRespDto> invalidCar = remoteCarFunctionService.validCarVersion(
                new RemoteValidCarVersionReqDto(dto.getCarIds(), 1005L)).getData();

        List<Long> validateCarIds = invalidCar.stream().map(RemoteValidCarVersionRespDto::getCarId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(validateCarIds)) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    tokenUser.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        carPathPlanAlarmSwitchService.addOrUpdate(dto, true, getTokenUser());
        return JsonResponseUtil.succ();
    }
}
