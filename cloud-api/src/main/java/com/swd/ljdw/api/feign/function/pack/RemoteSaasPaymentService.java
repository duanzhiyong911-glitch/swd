package com.swd.ljdw.api.feign.function.pack;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.function.pack.RemoteCallbackDTO;
import com.swd.ljdw.api.pojo.function.pack.RemoteGetSaasOrderReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author Jaffer
 */
@FeignClient(name = ServiceName.FUNCTION_PACKAGE_SERVICE, path = RemoteSaasPaymentService.PATH)
public interface RemoteSaasPaymentService {
    String PATH = "/saas/payment";

    /**
     * 查询续费的设备id列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 设备id列表
     */
    @GetMapping("/callback")
    JsonResult<String> callback(@RequestBody RemoteCallbackDTO callbackDTO);

}
