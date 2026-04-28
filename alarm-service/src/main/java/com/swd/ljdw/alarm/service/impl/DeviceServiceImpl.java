package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Maps;
import com.swd.ljdw.alarm.constant.ControlTypeConstant;
import com.swd.ljdw.alarm.constant.TerControlCmd;
import com.swd.ljdw.alarm.convertor.*;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.api.feign.device.*;
import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.CarBusinessPathPlanVo;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Service
public class DeviceServiceImpl implements DeviceService {
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private RemoteStructureService remoteStructureService;
    @Autowired
    private RemoteCarStatusService remoteCarStatusService;
    @Autowired
    private RemoteSearchService remoteSearchService;
    @Autowired
    private RemoteOrderLogService remoteOrderLogService;
    @Autowired
    private RemoteMachineTypeService remoteMachineTypeService;
    @Autowired
    private RemoteRemoteControlService remoteRemoteControlService;
    @Autowired
    private RemoteLastPositionService remoteLastPositionService;
    @Autowired
    private RemoteDepartmentService remoteDepartmentService;
    @Autowired
    private RemoteCarRemindMsgService remoteCarRemindMsgService;
    @Autowired
    private RemoteCarMaintenanceMsgService remoteCarMaintenanceMsgService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public List<CarVo> getByCarIds(List<Long> carIdList) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIdList);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByCarIds(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public String getImeiByCarId(Long carId) {
        List<CarVo> carVoList = getByCarIds(Collections.singletonList(carId));
        return Optional.ofNullable(carVoList)
                .map(CollectionUtils::firstElement)
                .map(CarVo::getImei)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public CarVo getByCarId(Long carId) {
        List<CarVo> carVoList = getByCarIds(Collections.singletonList(carId));
        return Optional.ofNullable(carVoList)
                .map(CollectionUtils::firstElement)
                .orElse(null);
    }

    @Override
    public List<TreeCarVo> searchCars(Long entId, Boolean recursion, String name, Integer mapType) {
        RemoteSearchCarReqDto remoteSearchCarReqDto = new RemoteSearchCarReqDto();
        remoteSearchCarReqDto.setRecursion(recursion);
        remoteSearchCarReqDto.setName(name);
        remoteSearchCarReqDto.setMapType(mapType);
        remoteSearchCarReqDto.setEntId(entId);
        JsonResult<List<RemoteTreeCar>> jsonResult = remoteSearchService.searchCarWithStatus(remoteSearchCarReqDto);

        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(TreeCarConvertor.INSTANCE::remoteTreeCarListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarStatusVo> getStatusByCarIds(List<Long> carIds, Integer mapType) {
        JsonResult<List<CarStatusResDto>> jsonResult = remoteCarStatusService.getStatusByCarIds(carIds, mapType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarStatusConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }


    @Override
    public List<CarGroupVo> getCarGroupAndStatusV2(Long targetEntId, Long groupId, Integer mapType, Integer orderType, Long objectId, Integer objectType) {
        RemoteGetCarGroupReqDto remoteGetCarGroupReqDto = new RemoteGetCarGroupReqDto();
        remoteGetCarGroupReqDto.setTargetEntId(targetEntId);
        remoteGetCarGroupReqDto.setGroupId(groupId);
        remoteGetCarGroupReqDto.setMapType(mapType);
        remoteGetCarGroupReqDto.setOrderType(orderType);
        remoteGetCarGroupReqDto.setObjectId(objectId);
        remoteGetCarGroupReqDto.setObjectType(objectType);
        JsonResult<List<RemoteGetCarGroupResDto>> jsonResult = remoteStructureService.getCarGroupAndStatusV2(remoteGetCarGroupReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarGroupConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<MonitorGroupVo> getMonitorCarsByObjectType(Long objectId, Integer objectType, Long groupId, Integer mapType, Integer orderType) {
        RemotGetCarsByObjectTypeReq req = new RemotGetCarsByObjectTypeReq();
        req.setObjectId(objectId);
        req.setObjectType(objectType);
        req.setCarGroupIds(String.valueOf(groupId));
        req.setMapType(mapType);
        req.setOrderType(orderType);
        req.setCenterPointFlag(0);
        JsonResult<List<RemoteMonitorGroupVo>> jsonResult = remoteStructureService.getMonitorCarsByObjectType(req);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarFenceBoundServiceImpl::remoteToDto)
                .orElse(Collections.emptyList());
    }

//    @Override
//    public List<CarVo> getCarsByUserAndId(Long userId, String search, List<Long> carIdList) {
//        RemoteCarsByUserAndIdReqDto remoteCarsByUserAndIdReqDto = new RemoteCarsByUserAndIdReqDto();
//        remoteCarsByUserAndIdReqDto.setCarIds(carIdList);
//        remoteCarsByUserAndIdReqDto.setUserId(userId);
//        remoteCarsByUserAndIdReqDto.setSearch(search);
//        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByUserAndId(remoteCarsByUserAndIdReqDto);
//        return Optional.ofNullable(jsonResult)
//                .map(JsonResult::getData)
//                .map(CarConvertor.INSTANCE::dtoListToVoList)
//                .orElse(Collections.emptyList());
//    }

    @Override
    public List<CarVo> getCarsByObjectTypeAndId(Long objectId, Integer objectType, String search, List<Long> carIdList) {
        RemoteCarsByObjectTypeAndIdReq req = new RemoteCarsByObjectTypeAndIdReq();
        req.setCarIds(carIdList);
        req.setObjectId(objectId);
        req.setObjectType(objectType);
        req.setSearch(search);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByObjectTypeAndId(req);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<GroupFenceBoundVo> queryGroup(String search, List<Long> carIds) {
        RemoteCarFenceBoundGroupReqDto remoteCarFenceBoundGroupReqDto = new RemoteCarFenceBoundGroupReqDto();
        remoteCarFenceBoundGroupReqDto.setCarIds(carIds);
        remoteCarFenceBoundGroupReqDto.setSearch(search);
        JsonResult<List<RemoteCarFenceBoundGroupResDto>> jsonResult = remoteCarService.queryGroup(remoteCarFenceBoundGroupReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(GroupFenceBoundConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarBusinessPathPlanVo> getCarBusinessPathPlanByCarIds(List<Long> carIdList) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIdList);
        JsonResult<List<RemoteCarPathPlanResDto>> jsonResult = remoteCarService.getCarBusinessPathPlanByCarIds(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarBusinessPathPlanConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getCarByEntIdPage(Long entId, List<Long> inCarIds, List<Long> notInCarIds, Integer pageNO, Integer rowCount) {
        RemoteCarsByDeptPageReqDto remoteCarsByUserPageReqDto = new RemoteCarsByDeptPageReqDto();
        remoteCarsByUserPageReqDto.setEntId(entId);
        remoteCarsByUserPageReqDto.setInCarIds(inCarIds);
        remoteCarsByUserPageReqDto.setNotInCarIds(notInCarIds);
        remoteCarsByUserPageReqDto.setPageNO(pageNO);
        remoteCarsByUserPageReqDto.setRowCount(rowCount);
        return remoteCarService.getCarsByEntIdPage(remoteCarsByUserPageReqDto);
    }

    @Override
    public List<Long> getCarIdsByUserId(Long userId) {
        JsonResult<List<Long>> jsonResult = remoteCarService.getCarIdsByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<Long> getCarAlarmCarIdsByUser(Long objectId, Integer objectType, String searchValue, Boolean includeChild) {
        RemoteCarIdsByUserReqDto remoteCarIdsByUserReqDto = new RemoteCarIdsByUserReqDto();
        remoteCarIdsByUserReqDto.setObjectId(objectId);
        remoteCarIdsByUserReqDto.setObjectType(objectType);
        remoteCarIdsByUserReqDto.setSearchValue(searchValue);
        remoteCarIdsByUserReqDto.setIncludeChild(includeChild);
        JsonResult<List<Long>> jsonResult = remoteCarService.getCarAlarmCarIdsByUser(remoteCarIdsByUserReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public JsonResult<List<CarVo>> queryByUserIdAndGroupIdPage(Long userId, Long groupId, Integer rowCount, Integer pageNO, boolean active) {
        RemoteCarsByUserIdPageReqDto remoteCarsByUserIdPageReqDto = new RemoteCarsByUserIdPageReqDto();
        remoteCarsByUserIdPageReqDto.setObjectId(userId);
        remoteCarsByUserIdPageReqDto.setCarGroupId(groupId);
        remoteCarsByUserIdPageReqDto.setPageIndex(pageNO);
        remoteCarsByUserIdPageReqDto.setPageSize(rowCount);
        remoteCarsByUserIdPageReqDto.setActive(active);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByUserIdAndGroupIdPage(remoteCarsByUserIdPageReqDto);
        List<RemoteCarResDto> dtoList = jsonResult.getData();
        List<CarVo> carVoList = CarConvertor.INSTANCE.dtoListToVoList(dtoList);
        return JsonResponseUtil.succ(carVoList, jsonResult.getTotal());
    }

    @Override
    public JsonResult<List<CarVo>> queryByEntIdAndGroupIdPage(Long entId, Long groupId, Integer rowCount, Integer pageNO) {
        RemoteCarsByEntIdPageReqDto remoteCarsByDeptIdPageReqDto = new RemoteCarsByEntIdPageReqDto();
        remoteCarsByDeptIdPageReqDto.setEntId(entId);
        remoteCarsByDeptIdPageReqDto.setCarGroupId(groupId);
        remoteCarsByDeptIdPageReqDto.setActive(Boolean.TRUE);
        if(pageNO!=null&&pageNO>0)remoteCarsByDeptIdPageReqDto.setPageIndex(pageNO);
        if(rowCount!=null&&rowCount>0)remoteCarsByDeptIdPageReqDto.setPageSize(rowCount);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByEntIdAndGroupIdPage(remoteCarsByDeptIdPageReqDto);
        List<RemoteCarResDto> dtoList = jsonResult.getData();
        List<CarVo> carVoList = CarConvertor.INSTANCE.dtoListToVoList(dtoList);
        return JsonResponseUtil.succ(carVoList, jsonResult.getTotal());
    }

    @Override
    public JsonResult<List<CarVo>> queryByEntIdAndGroupIdAndVersionIdsPage(Long entId, Long groupId, Integer rowCount, Integer pageNO, List<Long> versionIds) {
        RemoteCarsByEntIdPageReqDto remoteCarsByDeptIdPageReqDto = new RemoteCarsByEntIdPageReqDto();
        remoteCarsByDeptIdPageReqDto.setEntId(entId);
        remoteCarsByDeptIdPageReqDto.setCarGroupId(groupId);
        remoteCarsByDeptIdPageReqDto.setActive(Boolean.TRUE);
        remoteCarsByDeptIdPageReqDto.setVersionIds(versionIds);
        if(pageNO!=null&&pageNO>0)remoteCarsByDeptIdPageReqDto.setPageIndex(pageNO);
        if(rowCount!=null&&rowCount>0)remoteCarsByDeptIdPageReqDto.setPageSize(rowCount);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByEntIdAndGroupIdAndVersionIdsPage(remoteCarsByDeptIdPageReqDto);
//        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryByEntIdAndGroupIdPage(remoteCarsByDeptIdPageReqDto);
        List<RemoteCarResDto> dtoList = jsonResult.getData();
        List<CarVo> carVoList = CarConvertor.INSTANCE.dtoListToVoList(dtoList);
        return JsonResponseUtil.succ(carVoList, jsonResult.getTotal());
    }

    @Override
    public List<CarVo> getAllDeviceByEntId(long entId, Integer pageIndex, Integer pageSize){
        List<RemoteCarResDto> result = remoteCarService.queryAllCarsByEnIdFixPage(entId,pageIndex,pageSize);
        return CarConvertor.INSTANCE.dtoListToVoList(result);
    }

    @Override
    public List<Long> queryAllCarIdsByEntIdAndGroupId(Long entId, Long carGroupId) {
        JsonResult<List<Long>> result = remoteCarService.queryAllCarIdsByEntIdAndGroupId(entId,carGroupId);
        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

//    @Override
//    public JsonResult<List<CarVo>> queryByUserIdAndGroupId(Long userId, Long groupId) {
//        return queryByUserIdAndGroupIdPage(userId, groupId, null, null);
//    }

    @Override
    public List<Long> getCarIdsByUser(Long userId, Boolean active) {
        RemoteCarsByUserReqDto remoteCarsByUserReqDto = new RemoteCarsByUserReqDto();
        remoteCarsByUserReqDto.setUserId(userId);
        remoteCarsByUserReqDto.setActive(active);
        List<RemoteCarResDto> carsByUser = getCarsByUser(remoteCarsByUserReqDto);
        return carsByUser.stream()
                .map(RemoteCarResDto::getCarId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> getCarIdsByUserAndLink(Long userId, Boolean subFlag) {
        RemoteCarsByUserReqDto remoteCarsByUserReqDto = new RemoteCarsByUserReqDto();
        remoteCarsByUserReqDto.setUserId(userId);
        remoteCarsByUserReqDto.setSubFlag(subFlag);
        List<RemoteCarResDto> carsByUser = getCarsByUser(remoteCarsByUserReqDto);
        return carsByUser.stream()
                .map(RemoteCarResDto::getCarId)
                .collect(Collectors.toList());
    }

    @Override
    public List<RemoteCarResDto> queryCarBasePage(Long userId, Boolean subFlag, Boolean active, Integer pageSize, int offset) {
        RemoteCarsByUserReqDto remoteCarsByUserReqDto = new RemoteCarsByUserReqDto(userId,userId,subFlag,active,PageUtils.toCurrentPage(offset, pageSize), pageSize, null);
        return getCarsByUser(remoteCarsByUserReqDto);
    }

    @Override
    public List<RemoteCarResDto> getCarsByUser(RemoteCarsByUserReqDto remoteCarsByUserReqDto) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByUser(remoteCarsByUserReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarVo getBasebyImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByImeiServiceTime(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoToVo)
                .orElse(null);
    }

    @Override
    public List<RemoteCarResDto> getBaseByCarIds(List<Long> carIds) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getBaseByCarIds(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteCarResDto> getByEntIds(List<Long> entIds) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByObjectIds(new RemoteCarReqDto(entIds, null));
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteCarResDto> getBySubFlag(Long entId, Integer subFlag, String parentLink) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getBySubFlag(entId, subFlag, parentLink);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteCarResDto> queryByCarIdBatch(List<Long> carIds) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByCarIds(reqDto);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public Long findMaxCarId() {
        JsonResult<Long> jsonResult = remoteCarService.getMaxId();
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public RemoteCarResDto getByImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByImeiFeign(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<RemoteCarResDto> getByImeis(List<String> imeis) {
        RemoteCarImeiReqDto reqDto = new RemoteCarImeiReqDto();
        reqDto.setImeis(imeis);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByImeis(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteOrderLogResDto> queryByUserPage(Integer userType, Long userId, List<Integer> orderTypes, Integer rowCount, Integer pageNO) {
        RemoteOrderLogReqDto remoteOrderLogReqDto = new RemoteOrderLogReqDto();
        remoteOrderLogReqDto.setUserType(userType);
        remoteOrderLogReqDto.setUserId(userId);
        remoteOrderLogReqDto.setOrderTypes(orderTypes);
        remoteOrderLogReqDto.setPageNO(pageNO);
        remoteOrderLogReqDto.setRowCount(rowCount);
        JsonResult<List<RemoteOrderLogResDto>> jsonResult = remoteOrderLogService.queryByUserPage(remoteOrderLogReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public RemoteOrderLogResDto getBySerNo(String serNo) {
        JsonResult<RemoteOrderLogResDto> jsonResult = remoteOrderLogService.getBySerNO(serNo);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteOrderLogResDto getTop1ByType(Integer userType, Long userId, List<Integer> orderTypes) {
        RemoteOrderLogReqDto remoteOrderLogReqDto = new RemoteOrderLogReqDto();
        remoteOrderLogReqDto.setUserType(userType);
        remoteOrderLogReqDto.setUserId(userId);
        remoteOrderLogReqDto.setOrderTypes(orderTypes);
        JsonResult<RemoteOrderLogResDto> jsonResult = remoteOrderLogService.getTop1ByType(remoteOrderLogReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<RemoteMachineTypeResDto> getAll() {
        JsonResult<List<RemoteMachineTypeResDto>> jsonResult = remoteMachineTypeService.getAll();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public void sendOilCmd(Integer userType, Long userId, Terminal ter) {
        Long carId = Long.valueOf(redisUtils.hget(RedisConstant.getTerHashId(ter.getImei()), RedisConstant.REDIS_TER_ID));
        RemoteRemoteControlReqDto remoteRemoteControlReqDto = new RemoteRemoteControlReqDto();
        remoteRemoteControlReqDto.setFkIdType(userType);
        remoteRemoteControlReqDto.setFkId(userId);
        remoteRemoteControlReqDto.setCarId(carId);
        remoteRemoteControlReqDto.setImei(ter.getImei());
        remoteRemoteControlReqDto.setControlType(ControlTypeConstant.CONTROL_TYPE_CONTROL);
        remoteRemoteControlReqDto.setParamName(TerControlCmd.getStopOilOrder(ter.getMachineTypeId()));
        remoteRemoteControlReqDto.setParamKv("{\"on\":0}");
        remoteRemoteControlReqDto.setSerNO(StringUtil.getUUID());
        remoteRemoteControlService.controlResFeign(remoteRemoteControlReqDto);
    }

    @Override
    public void updateStopDtAndSpeed(PositionDto positionDto) {
        RemoteLastPosReqDto remoteLastPosReqDto = new RemoteLastPosReqDto();
        remoteLastPosReqDto.setImei(positionDto.getImei());
        remoteLastPosReqDto.setStopDt(positionDto.getStopDt());
        remoteLastPosReqDto.setSpeed(positionDto.getSpeed());
        remoteLastPositionService.updateStopDtAndSpeed(remoteLastPosReqDto);
    }

    @Override
    public Integer updateCarRemindMsgReadByIdsBatch(List<String> ids, Long userId, Integer userType){
        RemoteCarRemindMsgUpdateReqDto remoteCarRemindMsgUpdateReqDto = new RemoteCarRemindMsgUpdateReqDto();
        remoteCarRemindMsgUpdateReqDto.setIds(ids);
        remoteCarRemindMsgUpdateReqDto.setUserId(userId);
        remoteCarRemindMsgUpdateReqDto.setUserType(userType);
        JsonResult<Integer> integerJsonResult = remoteCarRemindMsgService.updateReadByIdsBatch(remoteCarRemindMsgUpdateReqDto);
        return Optional.ofNullable(integerJsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));

    }

    @Override
    public Integer deleteByIdsBatch(String ids, Long userId, Integer userType) {
        RemoteCarRemindMsgDeleteReqDto remoteCarRemindMsgDeleteReqDto = new RemoteCarRemindMsgDeleteReqDto();
        remoteCarRemindMsgDeleteReqDto.setIds(ids);
        remoteCarRemindMsgDeleteReqDto.setUserId(userId);
        remoteCarRemindMsgDeleteReqDto.setUserType(userType);
        JsonResult<Integer> integerJsonResult = remoteCarRemindMsgService.deleteByIdsBatch(remoteCarRemindMsgDeleteReqDto);
        return Optional.ofNullable(integerJsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public Integer deleteAllByUser(Long userId, Integer userType, Boolean readFlag) {
        RemoteCarRemindMsgReqDto remoteCarRemindMsgReqDto = new RemoteCarRemindMsgReqDto();
        remoteCarRemindMsgReqDto.setUserId(userId);
        remoteCarRemindMsgReqDto.setUserType(userType);
        remoteCarRemindMsgReqDto.setReadFlag(readFlag);
        JsonResult<Integer> integerJsonResult = remoteCarRemindMsgService.deleteAllByUser(remoteCarRemindMsgReqDto);
        return Optional.ofNullable(integerJsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(SourceErrorType.SERVICE));
    }

    @Override
    public void removeCarMaintenanceByIds(List<String> maintainMsgIds, Long userId, Integer userType) {
        RemoteCarMaintenanceRemoveReqDto remoteCarMaintenanceRemoveReqDto = new RemoteCarMaintenanceRemoveReqDto();
        remoteCarMaintenanceRemoveReqDto.setMaintainMsgIds(maintainMsgIds);
        remoteCarMaintenanceRemoveReqDto.setUserId(userId);
        remoteCarMaintenanceRemoveReqDto.setUserType(userType);
        remoteCarMaintenanceMsgService.removeByIds(remoteCarMaintenanceRemoveReqDto);
    }

    @Override
    public void deleteAllMaintenanceMsg(Long userId, Integer userType, Boolean readFlag) {
        remoteCarMaintenanceMsgService.deleteAll(RemoteCarMaintenanceMsgReqDto
                .builder()
                .userId(userId)
                .userType(userType)
                .readFlag(readFlag)
                .build());
    }

    @Override
    public void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType) {
        remoteCarMaintenanceMsgService.updateReadByIdsBatch(RemoteCarMaintenanceUpdateReqDto
                .builder()
                .ids(ids)
                .userId(userId)
                .userType(userType)
                .build());
    }

//    @Override
//    public List<RemoteCarResDto> getByToken(Boolean includeSubFlag, TokenUser user) {
//        RemoteGetByTokenReqDto reqDto = new RemoteGetByTokenReqDto(includeSubFlag, user);
//        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByToken(reqDto);
//        return Optional.of(jsonResult)
//                .map(JsonResult::getData)
//                .orElse(Collections.emptyList());
//    }

    @Override
    public List<RemoteCarResDto> getByObjectIds(RemoteCarReqDto remoteCarReqDto) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByObjectIds(remoteCarReqDto);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<RemoteCarImeiDto> getDeviceByEnt(Long entId) {
        JsonResult<List<RemoteCarImeiDto>> jsonResult = remoteCarService.getDeviceByEnt(entId);
        return Optional.of(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public void insertLastPosBatch(HashMap<String, PositionDto> positionHashMap){
        HashMap<String, com.swd.ljdw.api.pojo.location.position.PositionDto> reqMap  = Maps.newHashMap();
        for (String key : positionHashMap.keySet()) {
            PositionDto positionDto = positionHashMap.get(key);
            com.swd.ljdw.api.pojo.location.position.PositionDto reqPositionDto = BeanUtil.copyProperties(positionDto, com.swd.ljdw.api.pojo.location.position.PositionDto.class);
            reqMap.put(key, reqPositionDto);
        }
        RemoteInsertLastPosBatchReqDto remoteLastPosReqDto = new RemoteInsertLastPosBatchReqDto();
        remoteLastPosReqDto.setPositionHashMap(reqMap);
        remoteLastPositionService.insertLastPosBatch(remoteLastPosReqDto);
    }
    
    @Override
    public List<Long> queryAllCarIdsByEntIdAndActive(Long targetUserId, boolean isActive) {
        JsonResult<List<Long>> carIds = remoteCarService.queryAllCarIdsByEntIdAndActive(targetUserId, isActive);
        return Optional.of(carIds)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public Integer queryByUserIdAndGroupIdPageCount(Long objectId, Integer objectType, Long carGroupId) {
        JsonResult<Integer> carIds = remoteCarService.queryByUserIdAndGroupIdPageCount(objectId,objectType,carGroupId);
        return Optional.of(carIds)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<CarVo> queryOnlyMachineNameByUserIdAndGroupIdPage(Long entId, Long groupId, Integer rowCount, Integer pageNO, boolean active) {
        RemoteCarsByUserIdPageReqDto remoteCarsByUserIdPageReqDto = new RemoteCarsByUserIdPageReqDto();
        remoteCarsByUserIdPageReqDto.setObjectId(entId);
        remoteCarsByUserIdPageReqDto.setCarGroupId(groupId);
        remoteCarsByUserIdPageReqDto.setPageIndex(pageNO);
        remoteCarsByUserIdPageReqDto.setPageSize(rowCount);
        remoteCarsByUserIdPageReqDto.setActive(active);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.queryOnlyMachineNameByUserIdAndGroupIdPage(remoteCarsByUserIdPageReqDto);
        List<RemoteCarResDto> dtoList = jsonResult.getData();
        return CarConvertor.INSTANCE.dtoListToVoList(dtoList);
    }

}
