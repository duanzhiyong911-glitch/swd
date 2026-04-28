package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.device.api.TransferBatchReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 16:29
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarManagerService.PATH)
public interface RemoteCarManagerService {

    String PATH = "/carManager";

    /**
     * 批量添加设备
     * @param carAddReqDto 车辆添加入参
     * @return RemoteCarAddResDto
     */
//    @PostMapping(value = "/addBatch")
//    JsonResult<List<MutiError>> addBatch(@RequestBody RemoteCarAddReqDto carAddReqDto);

    @PostMapping("/carAddBatch")
    JsonResult<List<MutiError>> carAddBatch(@RequestBody RemoteCarAddBatchReqDto reqDto);

    @ApiOperation("批量转移")
    @PostMapping("/transferBatch")
    JsonResult<Void> transferBatch(@RequestBody TransferBatchReqDto reqDto);

    /**
     * 批量转移设备
     * @param carTransferReqDto 车辆转移入参
     * @return Void
     */
    @PostMapping(value = "/transferBatchFeign")
    JsonResult<Void> transferBatchFeign(@RequestBody RemoteCarTransferReqDto carTransferReqDto);

    @PostMapping("/resetDevice")
    JsonResult<Void> resetDevice(@RequestBody RemoteClientResetDeviceDto remoteClientResetDeviceDto);

}
