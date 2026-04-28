package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteAccHistoryDto;
import com.swd.ljdw.api.pojo.device.RemoteAccHistoryVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteAccHistoryService.PATH)
public interface RemoteAccHistoryService {

    String PATH = "/accHistory";

    /**
     * 查询Acc历史详情
     */
    @PostMapping(value = "/query")
    JsonResult<List<RemoteAccHistoryVo>> query(@RequestBody RemoteAccHistoryDto remoteAccHistoryDto);

    /**
     * 查询详情总数
     */
    @PostMapping(value = "/queryCount")
    JsonResult<Integer> queryCount(@RequestBody RemoteAccHistoryDto remoteAccHistoryDto);


}
