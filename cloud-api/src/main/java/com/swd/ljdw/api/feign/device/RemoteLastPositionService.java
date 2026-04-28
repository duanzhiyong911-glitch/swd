package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.LastPosDto;
import com.swd.ljdw.api.pojo.device.RemoteInsertLastPosBatchReqDto;
import com.swd.ljdw.api.pojo.device.RemoteLastPosReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteLastPositionService.PATH)
public interface RemoteLastPositionService {

    String PATH = "/lastPos";

    /**
     * 更新最后点位静止时长和速度
     * @param reqDto 最后点位入参
     */
    @PostMapping("/updateStopDtAndSpeed")
    JsonResult<Void> updateStopDtAndSpeed(@RequestBody RemoteLastPosReqDto reqDto);

    @PostMapping("/insertLastPosBatch")
    JsonResult<Void> insertLastPosBatch(@RequestBody RemoteInsertLastPosBatchReqDto remoteLastPosReqDto);

    /**
     * 获取时间范围查询内有点位的imei
     */
    @PostMapping("/getHasLastPositionImeiList")
    JsonResult<List<String>> getHasLastPositionImeiList(@RequestBody RemoteLastPosReqDto reqDto);

    @PostMapping("/getByImeis")
    JsonResult<List<LastPosDto>> getByImeis(@RequestBody List<String> imeis);

    @GetMapping("/getByImei")
    JsonResult<LastPosDto> getByImei(@RequestParam("imei") String imei);

}
