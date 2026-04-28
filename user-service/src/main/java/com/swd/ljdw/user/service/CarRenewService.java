package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarRenewMsgResDto;
import com.swd.ljdw.commons.result.JsonResult;

import java.util.List;

/**
 * @author zcone
 */
public interface CarRenewService {

    JsonResult<List<RemoteCarRenewMsgResDto>> getRenewMsgByDetailId(RemoteCarRenewMsgReqDto reqDto);

}
