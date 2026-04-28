package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteSaasCarBatchProcessDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteSaasCarBatchProcessService.PATH)
public interface RemoteSaasCarBatchProcessService {

    String PATH = "/carBatchProcess";

    /**
     * 根据车辆批次id查询
     * @param carBatchId 车辆批次id
     * @param operateType 操作类型
     * @return List<RemoteSaasCarBatchProcessDto>
     */
    @GetMapping(value = "/getByCarBatchId")
    JsonResult<List<RemoteSaasCarBatchProcessDto>> getByCarBatchId(@RequestParam("carBatchId") Long carBatchId,
                                                                   @RequestParam("operateType") Integer operateType);

    @PostMapping("/deleteByCarBatchId")
    JsonResult<Boolean> deleteByCarBatchId(@RequestParam("carBatchId") Long carBatchId,
                                           @RequestParam("operateType") Integer operateType);
}
