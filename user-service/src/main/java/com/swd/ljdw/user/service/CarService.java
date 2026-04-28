package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.dto.mid.CarPastDto;
import com.swd.ljdw.user.entity.dto.mid.MachineTypeStaDto;
import com.swd.ljdw.user.entity.dto.res.department.GetDeptManagementResDto;
import com.swd.ljdw.user.entity.pojo.User;
import lombok.NonNull;

import java.util.List;
import java.util.Map;

/**
 * @author zcone
 */
public interface CarService {

    /**
     * 通过carIds查询过期，即将过期设备数量
     */
    RemoteExpireCarCountOverviewResDto getExpireCarCount(TokenUser user);

    RemoteExpireCarCountOverviewResV2Dto getExpireCarCountV2(TokenUser user);

    /**
     * 根据imei号查找
     * @param imei
     * @return
     */
    CarDto getByImei(String imei);


    /**
     * 根据imei批量查询
     * @param imeis
     * @return
     */
    List<CarDto> getByImeis(List<String> imeis);

    /**
     * 根据车辆id查找
     * @param carId
     * @return
     */
    CarDto getByCarId(Long carId);

    CarDto getByCarIdServiceTime(Long carId);

    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    List<CarDto> getByUserId(Long userId);

    Integer queryExpireCount(Long userId, Integer serviceState);

    /**
     * 根据条件查询过期总数
     * @param userId
     * @param recursion
     * @param serviceState
     * @param type
     * @param startTime
     * @param endTime
     * @return
     */
    Integer queryExpireCarPageCount(Long userId,Boolean recursion,Integer serviceState,Integer type,Integer startTime,Integer endTime);

    /**
     * 获取用户
     * @author: saiuna
     * @Date: 2020/11/13  17:34
     */
    List<CarPastDto> getList(List<Long> carId);

    /**
     * 根据条件查询过期总数 升级版
     * @author: saiuna
     * @Date: 2020/12/4  10:09
     * @Date: 2020/12/4  10:09
     */
    Integer queryExpireCarCount(Long parentId, Long userId,Boolean recursion,Integer serviceState);

    /**
     * 仅获取imei 和carId
     * @Date: 2021/2/22  11:42
     */
    List<CarDto> getActiveImeiAndCarIdByUser(Long userId);

    /**
     * 获取设备类型统计
     * @author saiuna
     * @Date: 2021/2/23  10:38
     */
    List<MachineTypeStaDto> getMachineTypeSta(List<Long> userIds, Boolean isSub);

    /**
     * 获取基础车辆信息  >> imei,carId, 时间字段
     * @author saiuna
     * @Date: 2021/2/23  18:42
     */
    List<CarDto> getBaseByCarIds(List<Long> carIds);

    /**
     * 统计在线当前用户下在线、离线、未使用数量
     * @param status  设备状态 1： 在线 2: 离线： 3：未激活
     * @param user
     */
    Integer getOnlineStatusCar(Long targetUserId, Boolean subFlage, Integer status, User user);

    /***
     * 主要根据设备类型来获取相关设备
     * @param machineTypes 不可为空
     * @param active
     * @param subFlag 是否包含下级
     * @param groupId 车辆分组
     * @return
     */
    List<String> getImeisByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId);

    List<com.swd.ljdw.api.pojo.location.third.CarDto> listCarDtoByMachineType(@NonNull List<Integer> machineTypes, Long entId, Boolean active, Boolean subFlag, Integer groupId);
    /**
     * 根据imei查找设备类型
     * @param imei
     * @return
     */
    int selectDeviceType(String imei);

    void updatePlatformTime(RemotePlatformUpdateReqDto platformUpdateReqDto);

    void resetPsw(Long carId, String password);

    void updatePsw(Long carId, String password);

    List<RemoteCarResDto> getCarsByUserAndId(RemoteCarsByUserAndIdReqDto reqDto);

    List<GetDeptManagementResDto> statisticByDepartment(List<Long> deptIdList);

    boolean hasDevice(Long deptId);

    Map<Long, EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(List<Long> entIdList);
    
    Map<Long, EnterpriseDeviceCountResDto> getEnterpriseDeviceAllCount();

    Map<Long, Integer> getDepartmentDeviceCount(List<Long> deptIdList);
    Integer getCountByEntId(Long entId);

    Map<Long, Integer> getCountByEntIdList(List<Long> enterpriseList);

    Integer existsBound(Long userId, Long carId);

    CarDto getCarDtoByCarId(Long carId);

    Integer getAllCount(TokenUser user);

    List<CarStatusResDto> getStatusByCarIds(List<Long> carIds, Integer mapType);

	List<CarDto> getCarListByEntIds (List<Long> longs);

    List<RemoteCarResDto> getBySubFlag(Long entId, Integer subFlag, String parentLink);

    List<RemoteCarResDto> getCarsWithSub(Long userId);
}
