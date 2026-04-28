package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 录音消息
 */
@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteVoiceMessageRelevancyService.PATH)
public interface RemoteVoiceMessageRelevancyService {

    String PATH = "/web/voiceMessageRelevancy";

    /**
     * 根据imei号查询录音消息关联信息
     * 传入imei和userId
     * @return
     */
    @PostMapping("/findByImei")
    JsonResult<RemoteVoiceMessageRelevancyDto> findByImei(@RequestBody RemoteVoiceMessageRelevancyDto remoteVoiceMessageRelevancyDto);


    /**
     * 添加录音消息关联信息
     * @param remoteVoiceMessageRelevancyDto 入参
     * @return
     */
    @PostMapping("/insertVoiceMessageRelevancy")
    JsonResult<RemoteVoiceMessageRelevancyDto> insertVoiceMessageRelevancy(@RequestBody RemoteVoiceMessageRelevancyDto remoteVoiceMessageRelevancyDto);

}
