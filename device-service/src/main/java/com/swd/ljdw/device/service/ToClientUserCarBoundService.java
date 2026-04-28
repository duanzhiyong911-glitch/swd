package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundQueryDto;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBound;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBoundDto;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarUnboundDto;
import com.swd.ljdw.device.entity.pojo.userCarBound.UserCarBoundForNickNameDto;
import com.swd.ljdw.device.entity.pojo.vo.ValidCar;
import com.swd.ljdw.device.entity.pojo.vo.ValidImeiVo;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/1/16 10:06
 */
public interface ToClientUserCarBoundService extends IService<ToClientUserCarBound> {

    /**
     * 校验C端用户和车辆绑定关系
     *
     * @param userId 用户id
     * @param carId  车辆id
     * @return Boolean
     */
    Boolean authUserCarBound(Long userId, Long carId);

    /**
     * 获取C端用户绑定的车辆id
     *
     * @param userId 用户id
     * @return carIds
     */
    List<Long> getCarIdsByUserId(Long userId);

    /**
     * 获取昵称和被绑定的设备id
     *
     * @param userId 用户id
     * @return List<UserCarBoundForNickNameDto>
     */
    List<UserCarBoundForNickNameDto> getByUserId(Long userId);

//    /**
//     * 获取C端用户绑定的车辆
//     * @param userId 用户id
//     * @return ToClientTreeCar
//     */
//    List<ToClientTreeCar> getCarsByUserId(Long userId);

    /**
     * 用户绑定设备
     *
     * @param boundDto  用户绑定设备入参
     * @param tokenUser token用户
     */
    void boundCar(ToClientUserCarBoundDto boundDto, ToClientUser tokenUser);

    /**
     * 用户绑定设备
     *
     * @param boundDto  用户绑定设备入参
     * @param tokenUser token用户
     */
    void abroadBoundCar(ToClientUserCarBoundDto boundDto, ToClientUser tokenUser);

    /**
     * 用户解绑设备
     *
     * @param unboundDto 用户解绑设备入参
     * @param tokenUser  token用户
     */
    void unboundCar(ToClientUserCarUnboundDto unboundDto, ToClientUser tokenUser);

    /**
     * 批量更新
     *
     * @param carIds     设备ids
     * @param userId     用户id
     * @param isBound    是否绑定
     * @param updateTime 更新时间
     */
    int batchUpdate(List<Long> carIds, Long userId, Integer isBound, String updateTime);

    /**
     * 获取绑定的设备
     * @param carId 设备id
     * @return ToClientUserCarBound
     */
    ToClientUserCarBound getBoundCarByCarId(Long carId);
//
//    /**
//     * 根据车辆id获取绑定用户
//     *
//     * @param carId 车辆id
//     * @return ToClientUser
//     */
//    ToClientUser getBoundUserByCarId(Long carId);

    /**
     * 服务商解绑设备
     *
     * @param carUnboundDto 服务商解绑设备入参
     */
    void unboundCarByServiceProvider(ClientServiceProviderCarUnboundDto carUnboundDto, ToClientUser tokenUser);

    /**
     * 设备关联用户
     *
     * @param boundDto
     * @param carUser
     * @return
     */
    RelateUserDto relateUser(ToClientRelateUserDto boundDto, ToClientUser carUser);


    /**
     * 通过用户id和设备id更新设备昵称
     *
     * @param userId
     * @param carId
     * @param nickName
     * @return
     */
    Integer updateByUserIdAndCarId(Long userId, Long carId, String nickName);

    /**
     * 获取设备昵称
     *
     * @param userId 当前登录用户id
     * @param carId  设备id
     * @return 昵称
     */
    String getNickName(Long userId, Long carId);


    /**
     * 设备转移服务商变更
     * @param targetServiceUserId 转移目标服务商用户id
     * @param carId 转移设备id
     * @param carOldServiceUserId 转移前设备服务商id
     */
    void equipmentTransferUpdateServiceProvider(Long targetServiceUserId, Long carId, Long carOldServiceUserId);

    /**
     * 校验登录账号是否绑定设备
     * @return
     */
    Integer validBoundCar(Long userId);

    ValidImeiVo validImei(String imei);

    ValidCar validCarId(String imei);

    List<ToClientUserCarBound> getBoundUserByCarIdList(List<Long> carIds);

    Long getBoundUserIdByCarId(Long carId);

    List<ToClientUserCarBound> getBoundList(RemoteClientUserCarBoundQueryDto queryDto);

}
