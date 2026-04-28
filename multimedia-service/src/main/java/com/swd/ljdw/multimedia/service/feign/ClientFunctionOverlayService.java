package com.swd.ljdw.multimedia.service.feign;

import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceBalanceVo;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
public interface ClientFunctionOverlayService {

    Boolean validVoiceUnlimited(Long carId, Long funcId, String time);

    List<ClientVoiceBalanceVo> getAvailableVoices(Long carId, Long funcId, String time);

    int updateVoiceTime(Long voiceUsedTime, Date updateTime, Long functionOverlayId);

    ClientVoiceBalanceVo getVoiceBalance(Long carId, Long funcId, String time);

}
