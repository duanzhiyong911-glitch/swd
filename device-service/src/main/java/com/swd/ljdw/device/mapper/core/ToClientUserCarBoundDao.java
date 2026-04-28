package com.swd.ljdw.device.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBound;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBoundDto;
import com.swd.ljdw.device.entity.pojo.userCarBound.UserCarBoundForNickNameDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/1/16 9:31
 */
@Mapper
public interface ToClientUserCarBoundDao extends BaseMapper<ToClientUserCarBound> {

    /**
     * 校验C端用户和车辆绑定关系
     * @param map 参数map
     * @return ToClientUserCarBound
     */
    ToClientUserCarBound authUserCarBound(Map<String, Object> map);

    /**
     * 获取C端用户绑定的车辆id
     * @param userId 用户id
     * @return carIds
     */
    List<Long> getCarIdsByUserId(Long userId);

//    /**
//     * 获取C端用户绑定的车辆
//     * @param userId 用户id
//     * @return ToClientTreeCar
//     */
//    List<ToClientTreeCar> getCarsByUserId(Long userId);

    /**
     * 更新
     * @param userCarBound 用户绑定设备
     */
    void update(ToClientUserCarBound userCarBound);

    /**
     * 批量更新
     * @param carIds 设备ids
     * @param userId 用户id
     * @param isBound 是否绑定
     * @param updateTime 更新时间
     */
    int batchUpdate(@Param("carIds") List<Long> carIds, @Param("userId") Long userId, @Param("isBound") Integer isBound, @Param("updateTime") String updateTime);

    /**
     * 新增
     * @param userCarBound 用户绑定设备
     */
    int insert(ToClientUserCarBound userCarBound);

    /**
     * 根据用户id和设备id获取
     * @param userCarBoundDto 用户绑定设备入参
     * @return ToClientUserCarBound
     */
    ToClientUserCarBound getByUserIdAndCarId(ToClientUserCarBoundDto userCarBoundDto);

    /**
     * 根据用户id和设备id获取绑定关系
     * @param userCarBoundDto 用户绑定设备入参
     * @return ToClientUserCarBound
     */
    ToClientUserCarBound getBoundCarByUserIdAndCarId(ToClientUserCarBoundDto userCarBoundDto);

    /**
     * 获取绑定的设备
     * @param carId 设备id
     * @return ToClientUserCarBound
     */
    ToClientUserCarBound getBoundCarByCarId(Long carId);
//
//    /**
//     * 根据车辆id获取绑定用户
//     * @param carId 车辆id
//     * @return ToClientUser
//     */
//    ToClientUser getBoundUserByCarId(@Param("carId") Long carId);




    /**
     * 获取昵称和被绑定的设备id
     * @param userId 用户id
     * @return List<UserCarBoundForNickNameDto>
     */
    List<UserCarBoundForNickNameDto> getByUserId(Long userId);

    /**
     * 通过用户id和设备id更新设备昵称
     * @param userId
     * @param carId
     * @param nickName
     * @return
     */
    Integer updateByUserIdAndCarId(@Param("userId") Long userId,@Param("carId") Long carId,@Param("nickName") String nickName);

    /**
     * 获取设备昵称
     * @param userId 当前登录用户id
     * @param carId 设备id
     * @return 昵称
     */
    String getNickName(Long userId, Long carId);

    List<ToClientUserCarBound> getBoundUserByCarIdList(@Param("carIds")List<Long> carIds);

    Long getBoundUserIdByCarId(@Param("carId") Long carId);

    Integer exists(@Param("userId") Long userId, @Param("carId") Long carId);
}
