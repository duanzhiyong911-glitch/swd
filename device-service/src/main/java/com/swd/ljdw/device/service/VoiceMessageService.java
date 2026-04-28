package com.swd.ljdw.device.service;


import com.swd.ljdw.device.entity.dto.mid.VoiceMessageDto;

import java.util.List;

/**
 * 录音 service
 *
 * @author Leon
 * 2018年5月23日 上午10:51:52
 */
public interface VoiceMessageService {

    void updateById(VoiceMessageDto voiceMessageDto);

    /**
     * 独立事务 保存指令操作信息
     * @author: saiuna
     * @Date: 2020/11/18  18:19
     */
    void saveIndependent(VoiceMessageDto voiceMessageDto);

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
     * @param seconds  秒
     * @author: saiuna
     * @Date: 2020/12/24  10:54
     */
    void updateDeviceLockTime(String imei, int seconds);

    /**
     * 获取上一次的自动录音数据
     * @author: saiuna
     * @Date: 2020/11/26  14:01
     */
    VoiceMessageDto getLastTimeAutoRecordByCarId(Long carId);

    /**
     * 获取上一条手动录音类型
     * @author: saiuna
     * @Date: 2020/12/29  18:00
     */
    VoiceMessageDto getLastTimeManualRecordByCarId(Long carId);

    /**
     * 独立更新
     * @author: saiuna
     * @Date: 2020/12/31  18:11
     */
    void syncUpdateById(VoiceMessageDto message);

    /**
     * 根据车辆编号删除消息记录 -保留设备消息记录删除其他用户记录
     * @author: saiuna
     * @Date: 2020/11/23  15:04
     */
    void deleteByCarIdIsNotUserId(List<Long> carIds);

    VoiceMessageDto getVoiceRecordResultByMap(String serNo);

    VoiceMessageDto getLastMessage(String imei, Integer msgType);

    Integer updateVoiceMessageByMap(Integer msgType,String serNo,Integer state);
}