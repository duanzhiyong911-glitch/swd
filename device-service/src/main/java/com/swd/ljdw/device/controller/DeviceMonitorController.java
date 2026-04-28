package com.swd.ljdw.device.controller;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.userCarBound.ToClientUserCarBound;
import com.swd.ljdw.device.entity.pojo.vo.DeviceAndStatusVO;
import com.swd.ljdw.device.entity.pojo.vo.ToClientCarStatusVo;
import com.swd.ljdw.device.enums.FriendListEnum;
import com.swd.ljdw.device.enums.SceneTypeEnum;
import com.swd.ljdw.device.feign.ToClientUserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import net.sf.geographiclib.Geodesic;
import net.sf.geographiclib.GeodesicData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 设备接口
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-15 14:47:36
 */
@Api(tags = "C端APP-设备监控")
@RestController
@RequestMapping("/device/monitor")
public class DeviceMonitorController extends AbstractController {
    @Autowired
    private ToClientCarService toClientCarService;
    @Autowired
    private ToClientFriendService toClientFriendService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private CarService carService;
    @Autowired
    private ToClientUserCarBoundService toClientUserCarBoundService;
    @Autowired
    private ToClientUserService toClientUserService;


    @ApiOperation("获取当前用户所有设备的详情和状态（v1.7修改）（1.4.0）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer"),
    })
    @GetMapping("/getAll")
    public JsonResult<List<DeviceAndStatusVO>> getDeviceMonitorList(Integer mapType) {
        ToClientUser user = getToClientUser();
        //单车设备
        List<DeviceAndStatusVO> result = new ArrayList<>();
        if (UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
            DeviceAndStatusVO deviceAndStatusVO = toClientCarService.getDeviceAndStatusVO(mapType, user);
            deviceAndStatusVO.setListType(FriendListEnum.DEVICE.getType());
            result.add(deviceAndStatusVO);
            return JsonResponseUtil.succ(result);
        }
        //查询用户好友
        List<DeviceAndStatusVO> friendTree = toClientFriendService.getToClientFriendAndStatusList(user.getUserId(), user.getUserType(), mapType);
        //查询用户设备
        List<DeviceAndStatusVO> deviceTree = toClientCarService.getDeviceAndStatusVOList(user.getUserId(), user.getUserType(), mapType);
        //result.addAll(friendTree);
        result.addAll(deviceTree);
        // 返回列表排序：自己 好友 设备
        sort(result);
        return JsonResponseUtil.succ(result);
    }

    /**
     * 排序
     * 规则：
     * 1、设备排序从上到下：
     * 1-1、我（在线运动/在线静止/离线）；
     * 1-2、好友-在线运动→设备-在线运动→好友-在线静止→设备-在线静止→设备-在线未定位→好友-离线→设备-离线→设备-过期→设备-未激活；
     * 同一个状态排序：运动状态的好友按步数排序，运动状态的设备按速度排序，静止状态的好友/设备按静止时长排序（从小到大），离线的好友/设备按离线时长排序（从小到大）；
     *
     * 自己
     * 好友/设备：
     * 	有状态：
     * 		在线：
     * 			好友在线运动：步数
     * 			设备在线运动：速度
     * 			好友在线静止：静止时长，从小到大
     * 			设备在线静止：静止时长，从小到大
     * 			设备在线未定位：
     * 		离线：
     * 			好友离线：离线时长，从小到大
     * 			设备离线：离线时长，从小到大
     * 			设备过期：
     * 		设备未激活
     * 	无状态
     * @param result
     */
    private void sort(List<DeviceAndStatusVO> result) {
        result.sort((o1, o2) -> {
            //自己排最前面
            if (o1.getListType() == 0) {
                return 1;
            } else if (o2.getListType() == 0) {
                return 1;
            } else {
                //好友和设备状态排序
                ToClientCarStatusVo o1CarStatusVo = o1.getCarStatusVo();
                ToClientCarStatusVo o2CarStatusVo = o2.getCarStatusVo();

                if (o1CarStatusVo != null && o2CarStatusVo == null) {
                    //设备无状态排后面
                    return -1;
                } else if (o1CarStatusVo == null && o2CarStatusVo != null) {
                    //设备有状态排前面
                    return 1;
                } else if (o1CarStatusVo == null) {
                    return 0;
                }
                //都有状态：
                //在线离线排序
                Integer o1Online = o1CarStatusVo.getOnline();
                Integer o2Online = o2CarStatusVo.getOnline();
                //判空
                if(o1Online == null || o2Online == null){
                    return o2Online == null ? -1 : 1;
                }
                if (o1Online.equals(o2Online)) {
                    if (o1Online.equals(1)) {
                        //在线
                        Integer o1CarMotionStatus = o1CarStatusVo.getCarMotionStatus();
                        Integer o2CarMotionStatus = o2CarStatusVo.getCarMotionStatus();
                        //判空
                        if(o1CarMotionStatus == null || o2CarMotionStatus == null){
                            return o2CarMotionStatus == null ? -1 : 1;
                        }
                        if (o1CarMotionStatus.equals(o2CarMotionStatus)) {
                            //设备类型
                            Integer o1ListType = o1.getListType();
                            Integer o2ListType = o2.getListType();
                            //判空
                            if(o1ListType == null || o2ListType == null){
                                return o2ListType == null ? -1 : 1;
                            }
                            if (o1ListType.equals(o2ListType)) {
                                if (o1ListType.equals(1)) {
                                    //好友：比步数
                                    int stepNumber2 = o2CarStatusVo.getStepNumber() == null ? -1 : o2CarStatusVo.getStepNumber();
                                    int stepNumber1 = o1CarStatusVo.getStepNumber() == null ? -1 : o1CarStatusVo.getStepNumber();
                                    return stepNumber2 - stepNumber1;
                                } else {
                                    //设备: 比速度
                                    int speed2 = o2CarStatusVo.getSpeed() == null ? -1 : o2CarStatusVo.getSpeed();
                                    int speed1 = o1CarStatusVo.getSpeed() == null ? -1 : o1CarStatusVo.getSpeed();
                                    return speed2 - speed1;
                                }
                            } else {
                                //好友先于设备
                                return o1ListType - o2ListType;
                            }
                        } else {
                            //运动-静止-未定位
                            return o1CarMotionStatus - o2CarMotionStatus;
                        }
                    } else if (o1Online.equals(0)) {
                        //离线
                        if(o2.getExpired() == 1){
                            return -1;
                        }
                        //设备类型
                        Integer o1ListType = o1.getListType();
                        Integer o2ListType = o2.getListType();
                        //判空
                        if(o1ListType == null || o2ListType == null){
                            return o2ListType == null ? -1 : 1;
                        }
                        if (o1ListType.equals(o2ListType)) {
                            long o2HeartTime = o2CarStatusVo.getHeartTime() == null ? -1 : o2CarStatusVo.getHeartTime();
                            long o1HeartTime = o1CarStatusVo.getHeartTime() == null ? -1 : o1CarStatusVo.getHeartTime();
                            return (int) (o2HeartTime - o1HeartTime);
                        } else {
                            //好友先于设备
                            return o1ListType - o2ListType;
                        }
                    } else {
                        //未激活
                        return -1;
                    }
                } else {
                    return o2Online - o1Online;
                }
            }
        });
    }

    @ApiOperation("获取当前用户所有设备的状态（1.4.0）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer"),
    })
    @GetMapping("/getAllCarStatus")
    public JsonResult<List<ToClientCarStatusVo>> getAllCarStatus(Integer mapType) {
        ToClientUser user = getToClientUser();
        //单车设备
        List<ToClientCarStatusVo> result = new ArrayList<>();
        if (UserConstant.ACCOUNT_CAR.equals(user.getUserType())) {
            ToClientCarStatusVo deviceAndStatusVO = toClientCarService.getDeviceStatusVO(mapType, user);
            result.add(deviceAndStatusVO);
            return JsonResponseUtil.succ(result);
        }
        //查询用户好友
        List<ToClientCarStatusVo> toClientFriendStatusList = toClientFriendService.getToClientFriendStatusList(user.getUserId(), mapType);
        //查询用户设备
        List<ToClientCarStatusVo> toClientCarStatusVoList = toClientCarService.getDeviceStatusVOList(user.getUserId(), mapType);
        //result.addAll(toClientFriendStatusList);
        result.addAll(toClientCarStatusVoList);
        return JsonResponseUtil.succ(result);
    }

    @ApiOperation("获取单个设备的详情和状态(v1.7修改)（1.4.0）")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "deviceId", value = "设备id (非单车登录必传)", dataType = "Long"),
            @ApiImplicitParam(name = "sceneType", value = "应用场景类型，1：手机、2：人员、3：牛羊、4：车载无线、5：车载有线带录音、6：车载有限无录音、7宠物"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", dataType = "Integer", required = true)
    })
    @GetMapping("/getOne")
    public JsonResult<DeviceAndStatusVO> getDeviceMonitorList(Long deviceId, Integer sceneType, Integer mapType) {
        ToClientUser toClientUser = getToClientUser();
        if (SceneTypeEnum.PHONE.getSceneType().equals(sceneType)) {
            //查询好友设备信息和状态
            DeviceAndStatusVO toClientFriendAndStatus = toClientFriendService.getToClientFriendAndStatus(toClientUser.getUserId(), deviceId, mapType);
            //当前登录用户的手机设备id
            String cacheDeviceId = redisService.get(RedisUtil.getTerHashId(toClientUser.getImei()), "id");
            if (Long.parseLong(cacheDeviceId) == deviceId) {
                toClientFriendAndStatus.setListType(FriendListEnum.MYSELF.getType());
            } else {
                toClientFriendAndStatus.setListType(FriendListEnum.FRIEND.getType());
            }
            ToClientCarStatusVo carStatusVo = toClientFriendAndStatus.getCarStatusVo();
            //计算与好友的距离
            if (ObjectUtil.isNotEmpty(carStatusVo)) {
                Double distance = calculateDistance(mapType, toClientUser.getUserId(), carStatusVo.getLonc(), carStatusVo.getLatc());
                if (distance != -1d) {
                    carStatusVo.setExData(carStatusVo.getExData() + ";" + "distance=" + distance);
                }
            }
            return JsonResponseUtil.succ(toClientFriendAndStatus);
        } else {
            if (!UserConstant.ACCOUNT_CAR.equals(toClientUser.getUserType())) {
                //非单车用户
                toClientUser.setCarId(deviceId);
                //设备所属B端用户
                ToClientUser boundUserByCarId = this.getBoundUserByCarId(toClientUser.getCarId());
                toClientUser.setUserId(boundUserByCarId.getUserId());
            }
            //查询设备信息和状态
            DeviceAndStatusVO deviceAndStatusVO = toClientCarService.getDeviceAndStatusVO(mapType, toClientUser);
            deviceAndStatusVO.setListType(FriendListEnum.DEVICE.getType());
            CarDto byCarId = carService.getByCarId(toClientUser.getCarId());
            deviceAndStatusVO.setUserId(byCarId.getUserId());
            return JsonResponseUtil.succ(deviceAndStatusVO);
        }
    }

    private ToClientUser getBoundUserByCarId(Long carId) {
        ToClientUserCarBound userCarBound = toClientUserCarBoundService.getBoundCarByCarId(carId);
        return toClientUserService.getByUserId(userCarBound.getUserId());
    }

    private Double calculateDistance(Integer mapType, Long userId, Double lon, Double lac) {
        //获取当前登录用户手机的定位信息
        String imei = carService.getImei(userId);
        String terHashId = RedisUtil.getTerHashId(imei);
        String pos = redisService.get(terHashId, RedisConstant.REDIS_TER_LAST_POS);
        if (StringUtil.isEmpty(pos)) {
            return -1d;
        }
        Position position = JSON.parseObject(pos, Position.class);
        calibrateService.calPosition(position, mapType);
        Geodesic geodesic = Geodesic.WGS84;
        // 计算两个点之间的大圆距离
        GeodesicData geodesicData = geodesic.Inverse(lac, lon, position.getLatc(), position.getLonc());
        // 计算两点之间的距离
        return geodesicData.s12;
    }
}
