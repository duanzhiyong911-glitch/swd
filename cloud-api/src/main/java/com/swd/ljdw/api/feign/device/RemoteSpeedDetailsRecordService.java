package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


/**
 * @author 20438
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteSpeedDetailsRecordService.PATH)
public interface RemoteSpeedDetailsRecordService {
    
    String PATH = "/speedDetailsRecord";

    @PostMapping(value = "/getOverSpeed")
    JsonResult<List<SpeedingDetailsRecord>> getOverSpeed(@RequestBody RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto);

    @PostMapping(value = "/getOverSpeedCount")
    JsonResult<Integer> getOverSpeedCount(@RequestBody RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto);

    @PostMapping(value = "/getExportTaskOverSpeedList")
    JsonResult<List<SpeedingDetailsRecord>> getExportTaskOverSpeedList(@RequestBody RemoteSpeedDetailsExportDto remoteSpeedDetailsExportDto);
    
}
