package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.po.VoiceMessagePo;

import java.util.List;
import java.util.Map;

/**
 * 录音 service
 * @author Leon
 * 2018年5月23日 上午10:51:52
 */
public interface VoiceMessageService {


	/**
	 * 批量删除
	 * @author: saiuna
	 * @Date: 2020/11/20  18:01
	 * @param params
	 */
	void deleteBatch(Map<String, Object> params);

	/**
	 * 添加
	 * @author: saiuna
	 * @Date: 2020/11/20  18:01
	 */
	void insert(RemoteVoiceMessageDto record);

	VoiceMessagePo selectById(Long id);

	void updateById(RemoteVoiceMessageDto remoteVoiceMessageDto);

	List<VoiceMessagePo> getListByMap(Map<String, Object> params);

	Integer getListByMapCount(Map<String, Object> params);

	Integer getUnReadCount(Map<String, Object> map);

	/**
	 * 独立事务 保存指令操作信息
	 * @author: saiuna
	 * @Date: 2020/11/18  18:19
	 */
	void saveIndependent(RemoteVoiceMessageDto remoteVoiceMessageDto);

	/**
	 * 设置消息为已读
	 * @author: saiuna
	 * @Date: 2020/11/23  14:50
	 * @param map
	 */
    void updateReadByCarId(Map<String, Object> map);


    /**
     * 根据carId删除消息
     * @author: saiuna
     * @Date: 2020/11/23  15:00
     */
	void deleteByCarId(Map<String, Object> map);

	/**
	 * 获取录音文件和消息的未读数量
	 * @author: saiuna
	 * @Date: 2020/11/24  9:27
	 */
	List<VoiceCountDto> getVoiceFileAndMessageUnReadCount(VoiceMessageOverviewDto overview, Map<Long, String> carIdImeiMap);

	Integer updateReadAll(TokenUser user);


	/**
	 * 获取每个车辆的最新的一条消息
	 * @author: saiuna
	 * @Date: 2020/11/24  9:29
	 */
	List<VoiceMessagePo> getGroupLastMessageWith(TokenUser user);

	/**
	 * 检查上一个指令为自动录音且未结束时 或上一个手动录音指令未结束时不能执行
	 * @author: saiuna
	 * @Date: 2020/11/24  18:15
	 */
	Boolean checkDeviceIsRecording(String imei);

	/**
	 * 解锁
	 * @author: saiuna
	 * @Date: 2020/11/25  14:47
	 */
	void unLockDevice(String imei);

	/**
	 * 上锁
	 * @author: saiuna
	 * @Date: 2020/11/25  14:49
	 */
	void lockDevice(String imei, Integer lockTime);

	/**
	 * 根据录音类型在解锁时设置相应的时间
	 * @author: saiuna
	 * @Date: 2020/11/25  14:59
	 */
	void lockDeviceByVoiceType(Integer voiceType, String imei,Integer durationTime);

	/**
	 * 获取上一次的自动录音数据
	 * @author: saiuna
	 * @Date: 2020/11/26  14:01
	 */
	RemoteVoiceMessageDto getLastTimeAutoRecordByCarId(Long carId);

	/**
	 * 获取消息记录的最初一条信息
	 * @author: saiuna
	 * @Date: 2020/12/8  12:21
	 */
	String getFirstTime(Long carId);

	/**
	 * 获取待处理的录音消息
	 * @author: saiuna
	 * @Date: 2020/12/23  17:24
	 */
    VoiceMessagePo getVoiceReordResultByMap(Map<String, Object> map);

    /**
     * @author: saiuna
     * @Date: 2020/12/24  10:54
     */
	void updateDeviceLockTime(String imei, int seconds);

	/**
	 * 获取上一条手动录音类型
	 * @author: saiuna
	 * @Date: 2020/12/29  18:00
	 */
	RemoteVoiceMessageDto getLastTimeManualRecordByCarId(Long carId);

    /**
     * 独立更新
     * @author: saiuna
     * @Date: 2020/12/31  18:11
     */
    void syncUpdateById(RemoteVoiceMessageDto message);

    /**
     * 根据imei删除所有录音消息-重置用
     * @author: saiuna
     * @Date: 2021/1/12  16:54
     */
    void deleteByImei(String imei);

	void updateReadByCarId(Long carId, Long userId, Integer userType);

	int updateReadByCarIdAll( Long userId, Integer userType);
	/**
	 * 判断startTime~endTime区间内，设备carId是否存在录音，如果存在，返回当天第一条存在录音文件的录音指令id
	 * @param carId		设备carId
	 * @param startTime 查询起始时间
	 * @param endTime   查询截止时间
	 * @return VoiceMessagePo
	 */
	VoiceMessagePo checkExistVoice(Long carId, String startTime, String endTime);

	/**
	 * 获取下发的录音指令id
	 * @param serNo 指令流水号
	 * @date 2022/02/09
	 * @author LiuYadai
	 * @return Long
	 */
	Long getOrderVoiceMessageId(String serNo);

	/**
	 * 按时间分页查询历史录音指令
	 * @param VoiceMessagePoDto 查询入参
	 * @date 2022/02/09
	 * @author LiuYadai
	 * @return List<VoiceMessagePo>
	 */
	List<VoiceMessagePo> getListByVoiceMessageDto(VoiceMessageDto voiceMessageDto);

	/**
	 * 处理VoiceMessagePoList，将其装换为voiceMsgVoList
	 * @param VoiceMessagePoList	待处理的录音指令列表
	 * @date 2022/02/09
	 * @author LiuYadai
	 * @return List<VoiceMsgVo>
	 */
	List<VoiceMsgDto> packageVoiceMsgVoListByVoiceMsgList(List<VoiceMessagePo> VoiceMessagePoList);

	void deleteByCarIdIsNotUserId(List<Long> carIds);


	/**
	 * 成功的手动录音消息在未来的10分钟内有录音持续上传则继续更新updateTime
	 * */
	void dealSuccessfulManualRecord();

	/**
	 * msgType=5、6 延时处理的消息
	 *  1. 15分钟内有录音 消息发送成功
	 *  2. 15分钟后无录音 消息发送失败
	 * */
	void dealDelayedManualRecord();


	VoiceMessagePo getLastMessage(Map<String, Object> paramsMap);

	Integer updateVoiceMessageByMap(Map<String,Object> params);
}