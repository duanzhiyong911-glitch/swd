package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.req.PushRuleDto;
import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.alarm.entity.po.PushRule;

import java.util.List;

/**
 * 邮箱推送规则
 *
 * @author saiuna
 * @date 2021-04-26 15:54:22
 */
public interface PushRuleService {

    void update(PushRuleDto pushRuleDto);

    PushRuleVo selectById(Long pushRuleId);

    /**
     * 获取 邮箱推送规则 列表
     *
     * @author saiuna
     * @date 2021-04-26 15:54:22
     * @param userId
     * @param userType
     */
    List<PushRuleVo> getRule(Long userId, Integer userType);

    void updateEmailBatch(Long userId, Integer userType, String email, String lang, List<Long> pushRuleIds);

    void banEmailBatch(Long userId, Integer userType, Boolean emailFlag, List<Long> pushRuleIds);

    void addBatch(List<PushRule> pushRules);

    PushRuleVo getByPushType(Long userId, Integer userType, Integer pushType);
}

