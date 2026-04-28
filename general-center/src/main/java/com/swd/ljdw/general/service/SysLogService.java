package com.swd.ljdw.general.service;


import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.api.pojo.general.SysLogResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.po.SysLog;

import java.util.List;

/**
 * 操作日志
 * @author: saiuna
 * @Date: 2020/9/7  18:02
 */
public interface SysLogService {


    void save(SysLog sysLog);

    JsonResult<List<SysLogResDto>> getList(SysLogReqDto params, TokenUser user);

    void clearInvalid();

}
