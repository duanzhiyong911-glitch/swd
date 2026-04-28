package com.swd.ljdw.general.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.general.SysLogReqDto;
import com.swd.ljdw.api.pojo.general.SysLogResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.convertor.SysLogConvertor;
import com.swd.ljdw.general.entity.po.LoginLog;
import com.swd.ljdw.general.entity.po.SysLog;
import com.swd.ljdw.general.mapper.sharding.SysLogMapper;
import com.swd.ljdw.general.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Service("sysLogService")
public class SysLogServiceImpl implements SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    @Autowired
    private LoginLogService loginLogService;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    private static final int BATCH_SIZE = 1000;

    private static final int CLEAR_INVALID_LIMIT = 5000;
    private static final int CLEAR_INVALID_MONTHS = 6;
    @Autowired
    private LanguageTransService languageTransService;

    /**
     * @Date 2022/4/1 16:56
     * @Author XQC
     * @Description 服务调用
     */
    @Override
    public void save(SysLog sysLog) {
        sysLogMapper.save(sysLog);
    }

    @Override
    public JsonResult<List<SysLogResDto>> getList(SysLogReqDto params, TokenUser user) {
        if(Objects.equals(BusinessType.LOGIN, params.getModuleTitle())){
            //登录日志只有查询和成功
            List<SysLog> sysLogList = Collections.emptyList();
            int total = 0;
            String actionName = params.getActionName();
            if(!Objects.equals(Boolean.FALSE, params.getSuccess())
                        && (StringUtils.isBlank(actionName) || Objects.equals(OperationType.LOGIN, actionName))){
                Page<LoginLog> page = Page.of(params.getPageIndex(), params.getPageSize());
                IPage<SysLog> loginLogPage = loginLogService.queryPage(page, params, user);
                sysLogList = loginLogPage.getRecords();
                total = Math.toIntExact(loginLogPage.getTotal());
            }
            return JsonResponseUtil.succ(SysLogConvertor.INSTANCE.toVoList(sysLogList), total, params.getPageIndex(), params.getPageSize());
        }

        Long targetEntId = params.getEntId();
        if (Objects.isNull(targetEntId)) {
            targetEntId = user.getEntId();
        }
        if (!Objects.equals(targetEntId, user.getEntId())) {
            // 鉴权
            authService.checkEntAuth(user, targetEntId);
        }

        List<List<Long>> partition;
        if (Objects.equals(params.getSubUser(), Boolean.TRUE)) {
            List<Long> allChildId = userService.queryEntChildrenIdList(targetEntId);
            partition = Lists.partition(allChildId, BATCH_SIZE);
        } else {
            partition = Collections.singletonList(Collections.singletonList(targetEntId));
        }
        Page<SysLog> page = Page.of(params.getPageIndex(), params.getPageSize());
        IPage<SysLog> sysLogPage = sysLogMapper.getList(page, params, partition);
        List<SysLog> logs = sysLogPage.getRecords();
        List<Long> enterpriseIdList = logs.stream()
                .map(SysLog::getEntId)
                .collect(Collectors.toList());
        List<RemoteEnterpriseBriefInfoDto> enterpriseList = userService.getEnterpriseByEntIdList(enterpriseIdList);
        Map<Long, RemoteEnterpriseBriefInfoDto> enterpriseMap = enterpriseList.stream()
                .collect(Collectors.toMap(RemoteEnterpriseBriefInfoDto::getEntId, Function.identity(), (oldVal, newVal) -> oldVal));

        for (SysLog log : logs) {
            if (!Objects.equals(user.getRootEntEmployee(), Boolean.TRUE)) {
                log.setParams(null);
            }
            RemoteEnterpriseBriefInfoDto remoteEnterpriseBriefInfoDto = enterpriseMap.get(log.getEntId());
            if (Objects.nonNull(remoteEnterpriseBriefInfoDto)) {
                log.setEntType(userService.isSwdAdmin(log.getEntId()) ? 5 : remoteEnterpriseBriefInfoDto.getEntType());
            } else if (Objects.equals(FkIdType.DEVICE, log.getFkIdType())) {
                log.setEntType(4);
            }
        }
        return JsonResponseUtil.succ(SysLogConvertor.INSTANCE.toVoList(logs), Math.toIntExact(sysLogPage.getTotal()), params.getPageIndex(), params.getPageSize());
    }


    @Override
    public void clearInvalid() {
        LocalDateTime invalidDateTime = LocalDateTime.now().minusMonths(CLEAR_INVALID_MONTHS);
        String invalidDateTimeStr = invalidDateTime.format(DateTimeUtil.GENERAL_FORMATTER);
        int count;
        do {
            count = sysLogMapper.clearInvalidLimit(invalidDateTimeStr, CLEAR_INVALID_LIMIT);
            log.info("清除无效sysLog {}条", count);
        } while (count > 0);
    }
}
