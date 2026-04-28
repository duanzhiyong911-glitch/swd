package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.multimedia.RemoteVoiceMessageService;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageReqDto;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.constant.VoiceConstant;
import com.swd.ljdw.device.convertor.VoiceMessageConvertor;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageDto;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.VoiceMessageService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 录音消息
 * @author: saiuna
 * @Date: 2020/11/18  18:12
 */
@Service("voiceMessageServiceImpl")
public class VoiceMessageServiceImpl implements VoiceMessageService {

    @Autowired
    private RemoteVoiceMessageService remoteVoiceMessageService;
    @Autowired
    private RedisService redisService;

    @Override
    public void updateById(VoiceMessageDto voiceMessageDto) {
        remoteVoiceMessageService.updateById(VoiceMessageConvertor.INSTANCE.dtoToRemoteDto(voiceMessageDto));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveIndependent(VoiceMessageDto voiceMessageDto) {
        remoteVoiceMessageService.saveIndependent(VoiceMessageConvertor.INSTANCE.dtoToRemoteDto(voiceMessageDto));
    }

    @Override
    public Boolean checkDeviceIsRecording(String imei) {
        String s = redisService.get(RedisUtil.getVoiceLockKey(imei));
        return StringUtil.isNotBlank(s);
    }

    @Override
    public void unLockDevice(String imei) {
        redisService.del(RedisUtil.getVoiceLockKey(imei));
    }

    @Override
    public void lockDevice(String imei, Integer lockTime) {
        if (lockTime >= 0) {
            redisService.setNx(RedisUtil.getVoiceLockKey(imei), imei, lockTime, TimeUnit.SECONDS);
        } else {
            redisService.setIfAbsent(RedisUtil.getVoiceLockKey(imei), imei);
        }
    }

    @Override
    public void lockDeviceByVoiceType(Integer voiceType, String imei,Integer durationTime) {

        if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
            if (durationTime != null){
                //锁的时间
                int lockTime = durationTime + RedisConstant.REDIS_VOICE_EXPIRE_TIME_TO_CLIENT;
                redisService.add(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + imei,durationTime.toString(),lockTime);
                this.lockDevice(imei, lockTime);
            }else {
                this.lockDevice(imei, RedisConstant.REDIS_VOICE_EXPIRE_TIME);
            }
        }

        if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType){
            this.lockDevice(imei, -1);
        }
    }

    @Override
    public void updateDeviceLockTime(String imei, int seconds) {
        redisService.setNx(RedisUtil.getVoiceLockKey(imei), imei, seconds, TimeUnit.SECONDS);
    }

    @Override
    public VoiceMessageDto getLastTimeAutoRecordByCarId(Long carId) {
        RemoteVoiceMessageReqDto reqDto = new RemoteVoiceMessageReqDto();
        reqDto.setCarId(carId);
        JsonResult<RemoteVoiceMessageDto> jsonResult = remoteVoiceMessageService.getLastTimeAutoRecordByCarId(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(VoiceMessageConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public VoiceMessageDto getLastTimeManualRecordByCarId(Long carId) {
        RemoteVoiceMessageReqDto reqDto = new RemoteVoiceMessageReqDto();
        reqDto.setCarId(carId);
        JsonResult<RemoteVoiceMessageDto> jsonResult = remoteVoiceMessageService.getLastTimeManualRecordByCarId(reqDto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(VoiceMessageConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void syncUpdateById(VoiceMessageDto voiceMessageDto) {
        remoteVoiceMessageService.syncUpdateById(VoiceMessageConvertor.INSTANCE.dtoToRemoteDto(voiceMessageDto));
    }

    @Override
    public void deleteByCarIdIsNotUserId(List<Long> carIds) {
        RemoteVoiceMessageReqDto dto = new RemoteVoiceMessageReqDto();
        dto.setCarIds(carIds);
        remoteVoiceMessageService.deleteByCarIdIsNotUserId(dto);
    }

    @Override
    public VoiceMessageDto getVoiceRecordResultByMap(String serNo) {
        JsonResult<RemoteVoiceMessageDto> jsonResult = remoteVoiceMessageService.getVoiceRecordResultByMap(serNo);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(VoiceMessageConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public VoiceMessageDto getLastMessage(String imei, Integer msgType) {
        JsonResult<RemoteVoiceMessageDto> jsonResult = remoteVoiceMessageService.getLastMessage(imei,msgType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(VoiceMessageConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public Integer updateVoiceMessageByMap(Integer msgType,String serNo,Integer state) {
        return remoteVoiceMessageService.updateVoiceMessageByMap(msgType,serNo,state);
    }
}
