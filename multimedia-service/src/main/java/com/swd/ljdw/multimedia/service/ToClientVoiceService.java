package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.dto.Voice;
import com.swd.ljdw.multimedia.entity.pojo.*;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:11
 */
public interface ToClientVoiceService {

    String voiceControl(ToClientRemoteControlDto toClientRemoteControlDto);


    /**
     * 扣除普通录音时长
     * @param voice 录音
     */
    void gatewayGeneralVoiceUsedTime(Voice voice);

    /**
     * 扣除高清录音时长
     * @param voice 录音
     */
    void gatewayHDVoiceUsedTime(Voice voice);

    /**
     * 获取智能录音状态
     * @param carId        车辆id
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @param retryCount   重试次数
     * @return ToClientOrderLogVo
     */
    ToClientOrderLogVo getVoiceStatus(Long carId, Integer voiceQuality, Integer retryCount);

    /**
     * 删除录音
     * @param toClientUser C端用户
     * @param toClientVoiceDelDto 录音删除dto
     */
    void del(ToClientUser toClientUser, ToClientVoiceDelDto toClientVoiceDelDto);

    /**
     * 删除全部录音
     * @param toClientUser C端用户
     * @param toClientVoiceDto 录音dto
     */
    void delAll(ToClientUser toClientUser, ToClientVoiceDto toClientVoiceDto);

    /**
     * 获取录音删除列表
     * @param clientVoiceDeletedDto C端录音删除dto
     * @return ClientVoiceDeletedVo
     */
    List<ClientVoiceDeletedVo> getDeletedVoiceList(@RequestBody ClientVoiceDeletedDto clientVoiceDeletedDto);

    List<VoiceShareVo> voiceShare(List<String> voices);

    void updateVoiceRedisState(String voiceId, Integer state);
}
