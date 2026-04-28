
package com.swd.ljdw.general.service.mq.remote.honor.service;


import com.swd.ljdw.general.entity.dto.mq.push.honor.HonorPushDTO;
import com.swd.ljdw.general.service.mq.remote.honor.response.BaseHonorResponse;

/**
 * 荣耀推送服务
 */
public interface IHonorPushRequestService {
    /**
     * 下发消息
     */
    BaseHonorResponse pushMessage(HonorPushDTO pushDTO);
}
