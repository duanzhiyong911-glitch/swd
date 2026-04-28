package com.swd.ljdw.multimedia.service.feign;

import com.swd.ljdw.multimedia.entity.dto.OrderLog;
import com.swd.ljdw.multimedia.entity.dto.VoiceControlDto;

/**
 * @author zcone
 */
public interface OrderLogService {


    /**
     * 持久化发送日志
     * @param voiceControlDto
     */
    void insertOnlineByRemote(VoiceControlDto voiceControlDto);

    /**
     * 获取最新一条录音指令记录
     * @param carId 车辆id
     * @param state 状态
     * @return OrderLog
     */
    OrderLog getVoiceLastLog(Long carId, Integer state);

}
