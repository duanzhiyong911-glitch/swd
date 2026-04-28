package com.swd.ljdw.general.service;

import com.swd.ljdw.api.pojo.general.SmsReqDto;
import com.swd.ljdw.commons.result.JsonResult;

/**
 * @author zcone
 */
public interface SmsService {

    JsonResult<Void> sendSmsMsg(SmsReqDto smsReqDto, String lang);

}