package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.constant.ClientType;
import com.swd.ljdw.device.entity.dto.*;
import com.swd.ljdw.device.entity.dto.req.BatchControlReqDto;
import com.swd.ljdw.device.entity.dto.res.BatchControlResDto;
import com.swd.ljdw.device.entity.pojo.*;
import com.swd.ljdw.device.entity.pojo.gateway.TerControl;
import com.swd.ljdw.device.entity.pojo.vo.OrderTypeVo;
import com.swd.ljdw.device.entity.pojo.vo.UserCarVo;
import com.swd.ljdw.device.entity.pojo.vo.VoiceCheckOnlineVo;
import com.swd.ljdw.device.entity.pojo.vo.VoiceStatusVo;

import java.util.List;
import java.util.Set;

/**
 * 远程控制service
 *
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface RemoteControlService {

    /**
     * 发送指令
     *
     * @param remoteControl 远程控制
     * @return RemoteControlResDto
     */
    RemoteControlResDto control(RemoteControl remoteControl);


    /**
     * 发送指令，不需要token
     * @param remoteControl 远程控制实体
     * @return 指令流水号
     */
    String controlWithToken(RemoteControl remoteControl);

    /**
     * 获取操作结果
     *
     * @param serNO
     * @return
     */
    RemoteControl getControlRes(String serNO);

    RemoteControl getCmdCache(String serNO);

    void editCmdCache(String serNO, RemoteControl remoteControlCahe);

    MqMsg<TerControl> getCmdMqMsgCache(String serNo);

    void editCmdMqMsgCache(String serNO, MqMsg mqMsgCache);

    JsonResult<String> voiceControl(TokenUser tokenUser, RemoteControl remoteControl);

    VoiceCheckOnlineVo checkOnLine(RemoteControl remoteControl, CarDto car, UserCarVo userCarVo);

    /**
     * 获取音视频列表
     *
     * @param serNO 指令序列号
     * @return VideoListResDto
     */
    VideoListResDto getVideoListRes(String serNO);

    /**
     * 根据设备型号查询指令列表
     * @param langCode 语言编码
     * @param carId 车辆id
     * @param clientType 客户端类型
     * @return 指令列表
     */
    List<OrderTypeVo> getNormalOrderList(TokenUser user, Long carId, ClientType clientType);

    /**
     * 根据设备型号查询指令列表
     *
     * @param langCode   语言编码
     * @param carId      车辆id
     * @param clientType 客户端类型
     * @return 指令
     */
    OrderResDto getVoiceOrder(String langCode, Long carId, ClientType clientType);

    /**
     * 根据指令id获取指令参数列表
     *
     * @param langCode 语言编码
     * @param carId    车辆id
     * @param orderId  指令id
     * @return 指令参数列表
     */
    List<OrderParameterResDto> getOrderParameterList(String langCode, Long carId, Long orderId);

    /**
     * 根据指令id和参数获取指令白话文
     *
     * @param orderParameterReqDto
     * @param user
     * @return 指令白话文
     */
    RemoteControl getOrder(OrderParameterReqDto orderParameterReqDto, TokenUser user);

    /**
     * 获取录音状态
     * @param carId 设备id
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @param retryCount 重试次数
     * @return VoiceStatusVo
     */
    VoiceStatusVo getVoiceStatus(Long carId, Integer voiceQuality, Integer retryCount);

    /**
     * 下发锁车门指令
     *
     * @param controlLockDoorReqDto 锁车门DTO
     * @return RemoteControlResDto
     */
    RemoteControlResDto lockDoorControl(ControlLockDoorReqDto controlLockDoorReqDto);

    Set<String> getAllCmdMqMsgCacheSerNo();

    void delCmdAndMsgCache(String serNO);

    void addOfflineCmdMqMsg(String imei, MqMsg<TerControl> mqMsg);

    void delOfflineCmdMqMsg(String imei);

    List<MqMsg<TerControl>> getAllOfflineCmdMqMsg();

    PageVO<OrderConfigResDto> getOrderConfigPage(String langCode, GetOrderConfigReqDto dto);

    void copyOrderConfig(CopyOrderConfigReqDto dto);

    GetOrderConfigResDto get(String langCode, Long orderId);

    void updateOrderConfig(UpdateOrderConfigReqDto dto);

    void deleteOrderConfig(DeleteOrderConfigReqDto dto);

    void insertOrderConfig(InsertOrderConfigReqDto dto);

    BatchControlResDto controlCustomList(TokenUser tokenUser, BatchControlReqDto reqDto);
}