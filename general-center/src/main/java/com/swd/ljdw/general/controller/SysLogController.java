package com.swd.ljdw.general.controller;

import com.swd.ljdw.api.feign.general.RemoteSysLogService;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.api.pojo.general.SysLogResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.service.SysLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 系统日志
 *
 * @author: saiuna
 * @Date: 2020/9/7  18:07
 */
@Slf4j
@Api(tags = "系统日志")
@RestController
@RequestMapping(RemoteSysLogService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class SysLogController extends AbstractController implements RemoteSysLogService {

    @Autowired
    private SysLogService sysLogService;

    /**
     * 列表
     */
    @Override
    @ApiOperation("获取日志列表")
    public JsonResult<List<SysLogResDto>> list(SysLogReqDto params) {
        TokenUser user = getTokenUser();

        Assert.notNull(params.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(params.getEndTime(), DetailedErrorType.PARAM_IS_NULL);

        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date begin = format.parse(params.getStartTime());
            Date end = format.parse(params.getEndTime());
            if (begin.getTime() > end.getTime()){
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        } catch (Exception e) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }

        return sysLogService.getList(params, user);
    }

}
