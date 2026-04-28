package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.ClientVoiceBalanceVo;
import com.swd.ljdw.device.entity.pojo.ToClientFunctionVo;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
public interface ClientFunctionOverlayService {

    ToClientFunctionVo getVoiceBalance(Long carId, Integer voiceQuality, Long userId);

    void updateExpTime(Long id, Date expTime);

    List<ClientVoiceBalanceVo> getAvailableVoices(Long carId, Long funcId, String time);

}
