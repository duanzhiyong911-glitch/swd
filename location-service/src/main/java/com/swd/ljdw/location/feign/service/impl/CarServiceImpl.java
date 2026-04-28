package com.swd.ljdw.location.feign.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.user.RemoteDepartmentService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.CarConvertor;
import com.swd.ljdw.location.feign.dto.CarGroupReqDto;
import com.swd.ljdw.location.feign.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private RemoteCarService carService;
    @Autowired
    private RemoteDepartmentService remoteDepartmentService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;

    @Autowired
    private RemoteUserService userService;
    @Override
    public CarDto getByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public String getImei(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteCarResDto::getImei)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<CarDto> queryByUserIdAndGroupIdPage(Long userId, Long carGroupId) {
        RemoteCarsByUserIdPageReqDto dto = new RemoteCarsByUserIdPageReqDto();
        dto.setObjectId(userId);
        dto.setCarGroupId(carGroupId);
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.queryByUserIdAndGroupIdPage(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarDto> getCarByUserAndGroupId(Long objectId, Integer objectType, Long groupId, Boolean active) {
        RemoteCarsByUserIdPageReqDto dto = new RemoteCarsByUserIdPageReqDto();
        dto.setObjectId(objectId);
        dto.setObjectType(objectType);
        dto.setCarGroupId(groupId);
        dto.setActive(active);
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.queryByUserIdAndGroupIdPage(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> getCarByEntIdAndGroupId(Long objectId, Integer objectType, Long groupId, Boolean active) {
        RemoteCarsByUserIdPageReqDto dto = new RemoteCarsByUserIdPageReqDto();
        dto.setObjectId(objectId);
        dto.setObjectType(objectType);
        dto.setCarGroupId(groupId);
        dto.setActive(active);
        return carService.queryByUserIdAndGroupIdPage(dto);
    }

    @Override
    public CarDto getBasebyImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getByImeiServiceTime(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public CarDto getBasebyCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getByCarIdServiceTime(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public CarDto getByImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getByImeiFeign(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public List<String> getActiveImeisByUser(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getActiveImeiAndCarIdByUser(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(items->items.stream().map(RemoteCarResDto::getImei).collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarDto> getByUserId(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

//    @Override
//    public List<CarDto> getByUserIds(List<Long> userIds) {
//        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getByObjectIds(new RemoteCarReqDto(userIds, null));
//        return Optional.ofNullable(jsonResult)
//                .map(JsonResult::getData)
//                .map(CarConvertor.INSTANCE::dtoListToVoList)
//                .orElse(Collections.emptyList());
//    }

    @Override
    public List<CarDto> getCarsWithSub(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getCarsWithSub(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarDto> getCarsByBaseCndition(CarGroupReqDto req) {
        RemoteCarGroupReqDto reqDto = new RemoteCarGroupReqDto();
        reqDto.setTargetUserId(req.getTargetUserId());
        reqDto.setCarGroupId(req.getCarGroupId());
        reqDto.setImei(req.getImei());
        reqDto.setUserId(req.getUserId());
        reqDto.setMachineName(req.getMachineName());
        reqDto.setAllGroupFlag(req.getAllGroupFlag());
        reqDto.setMachineTypeId(req.getMachineTypeId());
        reqDto.setMachineTypeIds(req.getMachineTypeIds());
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getCarsByBaseCondition(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarDto getNewCarbyUser(Long userId) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getNewCarByUser(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public CarDto getNewCarbyObjectId(Long objectId, Integer objectType) {
        JsonResult<RemoteCarResDto> jsonResult = carService.getNewCarbyObjectId(objectId, objectType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteResDtoToDto)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public Integer getActiveCountByUserId(Long userId) {
        JsonResult<Integer> jsonResult = carService.getActiveCountByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }


    @Override
    public Integer getActiveCountByEntId(Long entId) {
        JsonResult<Integer> jsonResult = carService.getActiveCountByEntId(entId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<CarDto> getActiveByUserId(Long userId,int pageIndex, int pageSize) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getActiveCarMsg(userId, pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }


    @Override
    public List<CarDto> getActiveByEntId(Long entId, Integer pageIndex, Integer pageSize) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getActiveByEntId(entId, pageIndex, pageSize);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }


    @Override
    public Integer getActiveImeisCount() {
        JsonResult<Integer> jsonResult = carService.getActiveImeisCountFeign();
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }
    
    @Override
    public List<String> getActiveImeisByPage(Map<String, Object> page) {
        JsonResult<List<String>> jsonResult = carService.getActiveImeisByPageFeign(page);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    
    @Override
    public List<CarDto> getCarUserByCarIds(List<Long> carIds){
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIds);
        JsonResult<List<RemoteCarResDto>> baseByCarIds = carService.getBaseByCarIds(reqDto);
        List<RemoteCarResDto> remoteCarResDtos = Optional.ofNullable(baseByCarIds)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        if(CollUtil.isEmpty(remoteCarResDtos)){
            return Collections.emptyList();
        }
        Set<Long> entIds = new HashSet<>();
        List<CarDto> result = new ArrayList<>();
        for (RemoteCarResDto item : remoteCarResDtos) {
            Long entId = item.getEntId();
            CarDto carDto = CarConvertor.INSTANCE.remoteResDtoToDto(item);
            entIds.add(entId);
            carDto.setName(null);
            result.add(carDto);
        }
        List<Long> entIdList = new ArrayList<>(entIds);
        JsonResult<List<RemoteEnterpriseDto>> byUserIdBatch = enterpriseService.getEntListByEntIds(entIdList);
        List<RemoteEnterpriseDto> remoteUserResDtos = Optional.ofNullable(byUserIdBatch)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        if(CollUtil.isNotEmpty(remoteUserResDtos)){
            Map<Long, String> entIdName = remoteUserResDtos.stream().collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (v1, v2) -> v1));
            for (RemoteCarResDto item : remoteCarResDtos) {
                Long entId = item.getEntId();
                String name = entIdName.get(entId);
                item.setUserName(name);
            }
        }
        return result;
    }

    @Override
    public List<CarDto> getByImeis(List<String> imeis) {
        RemoteCarImeiReqDto remoteCarImeiReqDto = new RemoteCarImeiReqDto();
        remoteCarImeiReqDto.setImeis(imeis);
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getByImeis(remoteCarImeiReqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(item->BeanUtil.copyToList(item, CarDto.class))
                .orElse(Collections.emptyList());
    }

    @Override
    public List<String> getImeisByUser(Long userId, Boolean isActice){
        JsonResult<List<String>> jsonResult = carService.getActiveImeisByUser(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    public JsonResult<List<RemoteCarResDto>> queryAllImeisByEntIdAndGroupId(Long entId, Long groupId, Integer pageNO, Integer rowCount){
        RemoteCarsByEntIdPageReqDto remoteCarsByDeptIdPageReqDto = new RemoteCarsByEntIdPageReqDto();
        remoteCarsByDeptIdPageReqDto.setEntId(entId);
        remoteCarsByDeptIdPageReqDto.setCarGroupId(groupId);
        remoteCarsByDeptIdPageReqDto.setPageIndex(pageNO);
        remoteCarsByDeptIdPageReqDto.setPageSize(rowCount);

        JsonResult<List<RemoteCarResDto>> jsonResult = carService.queryByEntIdAndGroupIdPage(remoteCarsByDeptIdPageReqDto);
//        return Optional.ofNullable(jsonResult)
//                .map(JsonResult::getData)
//                .orElse(Collections.emptyList());
        return jsonResult;
    }


    @Override
    public List<RemoteCarResDto> getAllDeviceByEntId(long entId, Integer pageIndex, Integer pageSize){
        return carService.queryAllCarsByEnIdFixPage(entId,pageIndex,pageSize);
    }

    @Override
    public List<Long> queryAllCarIdsByDeptIdAndGroupId(long deptId,Long groupId){
        JsonResult<List<Long>> listJsonResult = carService.queryAllCarIdsByEntIdAndGroupId(deptId, groupId);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }


    @Override
    public RemoteFleetCarSta queryOfflineCarByImei(String imei){
        JsonResult<RemoteFleetCarSta> listJsonResult = carService.queryOfflineCarByImei(imei);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarDto> getCarsByObjectTypeLimit(List<Long> objectIds, Integer objectType, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes){
        RemoteGetCarsByObjectTypeLimitDto reqDto = new RemoteGetCarsByObjectTypeLimitDto();
        reqDto.setObjectIds(objectIds);
        reqDto.setObjectType(objectType);
        reqDto.setIsActive(isActive);
        reqDto.setOffset(offset);
        reqDto.setPageSize(pageSize);
        reqDto.setMachineTypes(machineTypes);
        JsonResult<List<CarDto>> listJsonResult = carService.getCarsByObjectTypeLimit(reqDto);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarDto> getCarsBySubFlagLimit(Long entId, Boolean isActive, Integer offset, Integer pageSize, List<Integer> machineTypes, Integer subFlag, String parentLink){
        RemoteGetCarsBySubFlagLimitDto reqDto = new RemoteGetCarsBySubFlagLimitDto();
        reqDto.setEntId(entId);
        reqDto.setIsActive(isActive);
        reqDto.setOffset(offset);
        reqDto.setPageSize(pageSize);
        reqDto.setMachineTypes(machineTypes);
        reqDto.setSubFlag(subFlag);
        reqDto.setParentLink(parentLink);
        JsonResult<List<CarDto>> listJsonResult = carService.getCarsBySubFlagLimit(reqDto);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarDto> queryByObjectTypeAndNameAndImei(List<Long> objectIds, Integer objectType, String searchContent, Integer pageSize, Integer pageIndex){
        RemoteQueryByObjectTypeAndNameAndImeiDto reqDto = new RemoteQueryByObjectTypeAndNameAndImeiDto();
        reqDto.setObjectIds(objectIds);
        reqDto.setObjectType(objectType);
        reqDto.setSearchContent(searchContent);
        reqDto.setPageSize(pageSize);
        reqDto.setPageIndex(pageIndex);
        JsonResult<List<CarDto>> listJsonResult = carService.queryByObjectTypeAndNameAndImei(reqDto);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<CarDto> queryBySubFlagAndNameAndImei(Long entId, String searchContent, Integer pageSize, Integer pageIndex, Integer subFlag, String parentLink){
        RemoteQueryBySubFlagAndNameAndImeiDto reqDto = new RemoteQueryBySubFlagAndNameAndImeiDto();
        reqDto.setEntId(entId);
        reqDto.setSearchContent(searchContent);
        reqDto.setPageSize(pageSize);
        reqDto.setPageIndex(pageIndex);
        reqDto.setSubFlag(subFlag);
        reqDto.setParentLink(parentLink);
        JsonResult<List<CarDto>> listJsonResult = carService.queryBySubFlagAndNameAndImei(reqDto);
        return Optional.ofNullable(listJsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }


    @Override
    public List<CarDto> getCarsByUserIdMachineTypeId(List<Long> allChildId, Integer machineTypeId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = carService.getCarsByUserIdMachineTypeId(allChildId, machineTypeId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::dtoListToVoList)
                .orElse(Collections.emptyList());
    }

}
