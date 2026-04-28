package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.general.SmsReqDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteSmsService.PATH)
public interface RemoteSmsService {

    String PATH = "/base/sms";

    /**
     * 发送短信
     * @param smsReqDto 短信入参
     */
    @PostMapping("/sendSmsMsg")
    JsonResult<Void> save(SmsReqDto smsReqDto);

}
