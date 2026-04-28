package com.swd.ljdw.api.feign.multimedia;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 录音
 */
@FeignClient(name = ServiceName.MULTIMEDIA_SERVICE, path = RemoteVoiceService.PATH)
public interface RemoteVoiceService {

    String PATH = "/voice";

    /**
     * 根据imei号删除录音
     * @param VoiceDto
     * @return
     */
    @PostMapping("/delByImei")
    JsonResult<Void> delByImei(@RequestBody RemoteVoiceDto VoiceDto);

    /**
     * 更新录音逻辑删除
     * @param carId 设备id
     * @param deleted 逻辑删除：1.是 0.否
     */
    @PostMapping("/updateDeleted")
    JsonResult<Void> updateDeleted(@RequestParam("carId") Long carId, @RequestParam("deleted") Integer deleted);

}
