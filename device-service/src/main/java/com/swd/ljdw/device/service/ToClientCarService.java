package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceUpdateDto;
import com.swd.ljdw.device.entity.dto.ToClientCarDto;
import com.swd.ljdw.device.entity.dto.ToClientCarStatusDto;
import com.swd.ljdw.device.entity.dto.ToClientCarStatusListDto;
import com.swd.ljdw.device.entity.dto.ToClientTreeCar;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.ToClientCar;
import com.swd.ljdw.device.entity.po.ToClientCarGroup;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.appToClient.car.ToClientCarServiceDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientCarServiceDetailVo;
import com.swd.ljdw.device.entity.pojo.vo.DeviceAndStatusVO;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarServiceVo;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarStatusVo;

import java.util.Date;
import java.util.List;

/**
 * @Description C端APP-车辆业务
 * @Author ZCone
 * @Since 2022/11/12 11:07
 */
public interface ToClientCarService {

    /**
     * 异步添加车辆服务信息
     * @param toClientCarServiceDto 车辆服务信息入参
     */
    void asyncHandleAndSave(ToClientCarServiceDto toClientCarServiceDto);


    /**
     * 获取车辆信息详情
     * @param carId 车辆id
     * @return toClientCar
     */
    ToClientCar getCarInfoNew(Long carId);

    /**
     * 获取车辆信息详情
     * @param carIds 车辆ids
     * @return List<ToClientCar>
     */
    List<DeviceAndStatusVO> getCarInfoNew(List<Long> carIds);

    /**
     * 获取车辆状态
     * @param carStatusDto 车辆状态入参
     * @param toClientUser C端用户
     * @return toClientCarStatusVo
     */
    ToClientCarStatusVo getCarStatus(ToClientCarStatusDto carStatusDto, ToClientUser toClientUser);

    /**
     * 修改车辆信息详情
     * @param toClientCarDto 车辆信息入参
     * @param user           C端用户
     */
    void updateCarInfo(ToClientCarDto toClientCarDto, ToClientUser user);


    /**
     * 处理C端车辆导入时添加服务信息
     * @param toClientCarServiceDto 车辆服务信息入参
     */
    void handleAndSave(ToClientCarServiceDto toClientCarServiceDto);

    /**
     * 处理C端车辆导入时添加功能
     * @param toClientCarServiceDto 车辆服务信息入参
     * @return
     */
    Long handleAndSaveCarFunc(ToClientCarServiceDto toClientCarServiceDto);


    /**
     * 根据车辆id获取车辆服务信息
     * @param carId 车辆id
     * @return ToClientCarServiceVo
     */
    ToClientCarServiceVo getByCarId(Long carId);

    /**
     * 删除车辆服务信息
     * @param carId 车辆id
     */
    void deleteCarServiceInfo(Long carId);

    /**
     * 获取C端标识的车辆id
     * @param imei imei号
     * @return Long
     */
    ToClientCarServiceVo getToClientCarIdByImei(String imei);

    /**
     * 获取设备分组，统计设备数量
     * @param carStatusListDto 车辆状态列表入参
     * @return ToClientCarGroup
     */
    ToClientCarGroup getToClientCarGroup(ToClientCarStatusListDto carStatusListDto);

    /**
     * 获取车辆详情和车辆状态
     * @param userId 用户id
     * @param userType 用户类型
     * @param mapType 地图类型
     * @return ToClientCarStatusListVo
     */
    List<ToClientTreeCar> getToClientCarAndStatus(Long userId, Integer userType, Integer mapType);

    /**
     * 获取单个车辆详情和车辆状态
     *
     * @param mapType 地图类型
     * @param user    当前登录用户
     * @return List<DeviceAndStatusVO>
     */
    DeviceAndStatusVO getDeviceAndStatusVO(Integer mapType, ToClientUser user);

    /**
     * 获取单个车辆车辆状态
     * @param mapType
     * @param user
     * @return
     */
    ToClientCarStatusVo getDeviceStatusVO(Integer mapType, ToClientUser user);

    /**
     * 查询用户设备和状态
     * @param userId 用户id
     * @param userType  用户类型
     * @param mapType 地图类型
     * @return List<DeviceAndStatusVO>
     */
    List<DeviceAndStatusVO> getDeviceAndStatusVOList(Long userId, Integer userType, Integer mapType);

    /**
     * 查询用户设备状态
     * @param userId 用户id
     * @param mapType 地图类型
     * @return List<DeviceAndStatusVO>
     */
    List<ToClientCarStatusVo> getDeviceStatusVOList(Long userId, Integer mapType);

    /**
     * 根据设备类型查询场景
     * @param machineType 设备类型
     * @return 场景
     */
    Integer getSceneType(Integer machineType);

    ClientCarServiceDetailVo getCarServiceDetail(Long carId);

    /**
     * 保存C端设备导入记录
     * @param carServiceDto 设备服务dto
     */
    void saveImportRecord(ToClientCarServiceDto carServiceDto,Long packLogId);

    /**
     * 处理服务延长
     * @param car 车辆
     */
    void handleServiceExtension(Car car);

    /**
     * 处理mq车辆删除
     * @param car 车辆
     */
    void handleMqCarDelete(Car car);

    /**
     * 处理设备运动状态
     *
     * @param toClientCarStatusVo 设备状态实体
     */
    void handleMotionStatus(ToClientCarStatusVo toClientCarStatusVo);

    /**
     * 处理手机运动状态
     * @param toClientCarStatusVo 设备状态实体
     */
    void handlePhoneMotionStatus(ToClientCarStatusVo toClientCarStatusVo);

    void selectCarService(String utcDate);

    void updateExpTime(Long carId, Date expTime);

    void updateCarServiceInfo(Long carId);

}
