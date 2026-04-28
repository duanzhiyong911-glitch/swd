package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteCarStatusService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.CarConvertor;
import com.swd.ljdw.user.convertor.CarPastConvertor;
import com.swd.ljdw.user.convertor.GetDeptManagementPageResDtoConvertor;
import com.swd.ljdw.user.convertor.MachineTypeConvertor;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.CarPastDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeStaDto;
import com.swd.ljdw.user.entity.dto.res.department.GetDeptManagementResDto;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.util.BeanUtil;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private RemoteCarService remoteCarService;

    @Autowired
    private RemoteCarStatusService carStatusService;

    @Override
    public RemoteExpireCarCountOverviewResDto getExpireCarCount(TokenUser user) {
        JsonResult<RemoteExpireCarCountOverviewResDto> jsonResult = remoteCarService.getExpireCarCount(user);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public RemoteExpireCarCountOverviewResV2Dto getExpireCarCountV2(TokenUser user) {
        JsonResult<RemoteExpireCarCountOverviewResV2Dto> jsonResult = remoteCarService.getExpireCarCountV2(user);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public CarDto getByImei(String imei) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByImeiFeign(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public List<CarDto> getByImeis(List<String> imeis) {
        RemoteCarImeiReqDto reqDto = new RemoteCarImeiReqDto();
        reqDto.setImeis(imeis);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByImeis(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarDto> getCarListByEntIds (List<Long> entIds) {
        RemoteCarImeiReqDto reqDto = new RemoteCarImeiReqDto();
        reqDto.setEntIds(entIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarListByEntIds(reqDto);
        return Optional
                .ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public CarDto getByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdFeign(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public CarDto getByCarIdServiceTime(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdServiceTime(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public List<CarDto> getByUserId(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public Integer queryExpireCount(Long userId, Integer serviceState) {
        RemoteExpireCarCountReqDto reqDto = new RemoteExpireCarCountReqDto(userId, serviceState);
        JsonResult<RemoteExpireCarCountResDto> jsonResult = remoteCarService.queryExpireCount(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteExpireCarCountResDto::getExpireCarCount)
                .orElse(0);
    }

    @Override
    public Integer queryExpireCarPageCount(Long userId, Boolean recursion, Integer serviceState, Integer type, Integer startTime, Integer endTime) {
        RemoteExpireCarCountReqDto reqDto = new RemoteExpireCarCountReqDto();
        reqDto.setUserId(userId);
        reqDto.setRecursion(recursion);
        reqDto.setServiceState(serviceState);
        reqDto.setType(type);
        reqDto.setStartTime(startTime);
        reqDto.setEndTime(endTime);
        JsonResult<RemoteExpireCarCountResDto> jsonResult = remoteCarService.queryExpireCarPageCount(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteExpireCarCountResDto::getExpireCarCount)
                .orElse(0);
    }

    @Override
    public List<CarPastDto> getList(List<Long> carIds) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIds);
        JsonResult<List<RemoteCarPastResDto>> jsonResult = remoteCarService.getList(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarPastConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public Integer queryExpireCarCount(Long parentId, Long userId, Boolean recursion, Integer serviceState) {
        RemoteExpireCarCountReqDto reqDto = new RemoteExpireCarCountReqDto(userId, parentId, recursion, serviceState);
        JsonResult<RemoteExpireCarCountResDto> jsonResult = remoteCarService.queryExpireCarCount(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteExpireCarCountResDto::getExpireCarCount)
                .orElse(0);
    }

    @Override
    public List<CarDto> getActiveImeiAndCarIdByUser(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getActiveImeiAndCarIdByUser(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    @Deprecated
    public List<MachineTypeStaDto> getMachineTypeSta(List<Long> entIds, Boolean isSub) {
        RemoteMachineTypeStaReqDto reqDto = new RemoteMachineTypeStaReqDto(entIds, isSub);
        JsonResult<List<RemoteMachineTypeStaResDto>> jsonResult = remoteCarService.getMachineTypeSta(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(MachineTypeConvertor.INSTANCE::remoteStaDtoListToStaDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<CarDto> getBaseByCarIds(List<Long> carIds) {
        RemoteCarIdReqDto reqDto = new RemoteCarIdReqDto();
        reqDto.setCarIds(carIds);
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getBaseByCarIds(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public Integer getOnlineStatusCar(Long targetUserId, Boolean subFlage, Integer status, User user) {
        RemoteOnlineStatusReqDto reqDto = new RemoteOnlineStatusReqDto();
        reqDto.setTargetUserId(targetUserId);
        reqDto.setSubFlage(subFlage);
        reqDto.setStatus(status);
        reqDto.setUser(BeanUtil.copyToEntity(user, com.swd.ljdw.commons.pojo.User.class));
        JsonResult<RemoteOnlineStatusResDto> jsonResult = remoteCarService.getOnlineStatusCar(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteOnlineStatusResDto::getStatusCount)
                .orElse(0);
    }

    @Override
    public List<String> getImeisByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId) {
        RemotePunchRecordReqDto reqDto = new RemotePunchRecordReqDto(machineTypes, entId, active, subFlag, groupId);
        JsonResult<RemotePunchRecordResDto> jsonResult = remoteCarService.getImeisByMachineType(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemotePunchRecordResDto::getImeis)
                .orElse(Collections.emptyList());
    }

    @Override
    public List<com.swd.ljdw.api.pojo.location.third.CarDto> listCarDtoByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId) {
        RemotePunchRecordReqDto reqDto = new RemotePunchRecordReqDto(machineTypes, entId, active, subFlag, groupId);
        JsonResult<RemoteListCarDtoByMachineTypeResDto> jsonResult = remoteCarService.listCarDtoByMachineType(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteListCarDtoByMachineTypeResDto::getCarDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public int selectDeviceType(String imei) {
        JsonResult<RemoteDeviceTypeResDto> jsonResult = remoteCarService.selectDeviceType(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(RemoteDeviceTypeResDto::getDeviceType)
                .orElse(0);
    }

    @Override
    public void updatePlatformTime(RemotePlatformUpdateReqDto platformUpdateReqDto) {
        remoteCarService.updatePlatformTime(platformUpdateReqDto);
    }

    @Override
    public void resetPsw(Long carId, String password) {
        remoteCarService.resetPsw(carId, password);
    }

    @Override
    public void updatePsw(Long carId, String password) {
        remoteCarService.updatePsw(carId, password);
    }

    @Override
    @Deprecated
    public List<RemoteCarResDto> getCarsByUserAndId(RemoteCarsByUserAndIdReqDto reqDto) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsByUserAndId(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }

    @Override
    @Deprecated
    public List<GetDeptManagementResDto> statisticByDepartment(List<Long> deptIdList) {
        JsonResult<List<RemoteCarStatisticResDto>> jsonResult = remoteCarService.statisticByDepartment(deptIdList);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(GetDeptManagementPageResDtoConvertor.INSTANCE::fromRemoteCarStatisticResDtoList)
                .orElse(Collections.emptyList());
    }

    @Override
    public boolean hasDevice(Long deptId) {
        JsonResult<Boolean> jsonResult = remoteCarService.hasDevice(deptId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElseThrow(() -> new BaseException(DetailedErrorType.DATA_NOT_EXISTS));
    }

    @Override
    public Map<Long, EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(List<Long> entIdList) {
        EnterpriseDeviceCountReqDto enterpriseDeviceCountReqDto = new EnterpriseDeviceCountReqDto();
        enterpriseDeviceCountReqDto.setEntIdList(entIdList);
        JsonResult<List<EnterpriseDeviceCountResDto>> jsonResult = remoteCarService.getEnterpriseDeviceCount(enterpriseDeviceCountReqDto);
        List<EnterpriseDeviceCountResDto> enterpriseDeviceCountResDtos = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(enterpriseDeviceCountResDtos)) {
            return Collections.emptyMap();
        }
        return enterpriseDeviceCountResDtos.stream()
                .collect(Collectors.toMap(EnterpriseDeviceCountResDto::getEntId, v -> v, (oldVal, newVal) -> oldVal));
    }
    
    @Override
    public Map<Long, EnterpriseDeviceCountResDto> getEnterpriseDeviceAllCount() {
        JsonResult<List<EnterpriseDeviceCountResDto>> jsonResult = remoteCarService.getEnterpriseDeviceAllCount();
        List<EnterpriseDeviceCountResDto> enterpriseDeviceCountResDtos = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(enterpriseDeviceCountResDtos)) {
            return Collections.emptyMap();
        }
        return enterpriseDeviceCountResDtos.stream()
                .collect(Collectors.toMap(EnterpriseDeviceCountResDto::getEntId, v -> v, (oldVal, newVal) -> oldVal));
    }

    @Override
    public Map<Long, Integer> getDepartmentDeviceCount(List<Long> deptIdList) {
        DepartmentDeviceCountReqDto departmentDeviceCountReqDto = new DepartmentDeviceCountReqDto();
        departmentDeviceCountReqDto.setDeptIdList(deptIdList);
        JsonResult<List<DepartmentDeviceCountResDto>> jsonResult = remoteCarService.getDepartmentDeviceCount(departmentDeviceCountReqDto);
        List<DepartmentDeviceCountResDto> departmentDeviceCountResDtos = Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
        if (CollectionUtils.isEmpty(departmentDeviceCountResDtos)) {
            return Collections.emptyMap();
        }
        return departmentDeviceCountResDtos.stream()
                .collect(Collectors.toMap(DepartmentDeviceCountResDto::getDeptId, DepartmentDeviceCountResDto::getDeviceCount, (oldVal, newVal) -> oldVal));
    }
    @Override
    public Integer getCountByEntId(Long entId) {
        JsonResult<Integer> countByEntId = remoteCarService.getCountByEntId(entId);
        return Optional.ofNullable(countByEntId)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Map<Long, Integer> getCountByEntIdList(List<Long> enterpriseList) {
        RemoteCountByEntIdReqDto countByEntIdReqDto = new RemoteCountByEntIdReqDto();
        countByEntIdReqDto.setEntIdList(enterpriseList);
        JsonResult<List<EntCountResDto>> countByEntIdList = remoteCarService.getCountByEntIdList(countByEntIdReqDto);
        List<EntCountResDto> resDtoList = Optional.ofNullable(countByEntIdList)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
        return resDtoList.stream()
                .collect(Collectors.toMap(EntCountResDto::getEntId, EntCountResDto::getCount));
    }

    @Override
    public Integer existsBound(Long userId, Long carId) {
        JsonResult<Integer> jsonResult = remoteCarService.existsBound(userId, carId);
        return Optional.ofNullable(jsonResult).map(JsonResult::getData).orElse(null);
    }

    @Override
    public CarDto getCarDtoByCarId(Long carId) {
        JsonResult<RemoteCarResDto> jsonResult = remoteCarService.getByCarIdServiceTime(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(CarConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public Integer getAllCount(TokenUser user) {
        JsonResult<Integer> jsonResult = remoteCarService.getAllCount(user);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public List<CarStatusResDto> getStatusByCarIds(List<Long> carIds, Integer mapType) {
        JsonResult<List<CarStatusResDto>> statusByCarIds = carStatusService.getStatusByCarIds(carIds, mapType);
        return Optional.ofNullable(statusByCarIds)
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
    public List<RemoteCarResDto> getCarsWithSub(Long userId) {
        JsonResult<List<RemoteCarResDto>> jsonResult = remoteCarService.getCarsWithSub(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(Collections.emptyList());
    }
}
