package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 21:01
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarRenewService.PATH)
public interface RemoteCarRenewService {

    String PATH = "/car/renew";

    /**
     * 获取批量续费消息摘要详情
     * @param carRenewMsgReqDto 车辆续费消息入参
     * @return RemoteCarRenewMsgResDto
     */
    @PostMapping(value = "/getRenewMsgByDetailId")
    JsonResult<List<RemoteCarRenewMsgResDto>> getRenewMsgByDetailId(@RequestBody RemoteCarRenewMsgReqDto carRenewMsgReqDto);

}
