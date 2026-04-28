package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.convertor.PushRuleConvertor;
import com.swd.ljdw.alarm.entity.dto.req.PushRuleDto;
import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.alarm.entity.po.PushRule;
import com.swd.ljdw.alarm.mapper.core.PushRuleMapper;
import com.swd.ljdw.alarm.service.PushRuleService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.LangConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2023/8/4
 */
@Service
public class PushRuleServiceImpl implements PushRuleService {
    @Autowired
    private PushRuleMapper pushRuleMapper;

    /**
     * 获取列表
     *
     * @author saiuna
     * @since 2021-04-26 15:54:22
     * @param userId
     * @param userType
     */
    @Override
    public List<PushRuleVo> getRule(Long userId, Integer userType) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("userType", userType);
        return PushRuleConvertor.INSTANCE.toVoList(pushRuleMapper.getList(map));
    }

    @Override
    public PushRuleVo selectById(Long pushRuleId){
        return PushRuleConvertor.INSTANCE.toVo(pushRuleMapper.selectById(pushRuleId));
    }

    @Override
    public PushRuleVo getByPushType(Long fkId, Integer fkIdType, Integer pushType) {
        Map<String, Object> map = new HashMap<>();
        map.put("fkId", fkId);
        map.put("fkIdType", fkIdType);
        map.put("pushType", pushType);
        return PushRuleConvertor.INSTANCE.toVo(pushRuleMapper.getByPushType(map));
    }


    @Override
    public void addBatch(List<PushRule> pushRules) {
        if (CollectionUtils.isEmpty(pushRules)) {
            return;
        }
        PushRule rule = pushRules.get(0);

        String utcNowTime = DateTimeUtil.getUTCNowTime();

        Set<Integer> pushTypeSet = new HashSet<>();
        Iterator<PushRule> iterator = pushRules.iterator();
        List<Integer> pushTypeList = new ArrayList<>();
        //去重
        while (iterator.hasNext()) {
            PushRule pushRule = iterator.next();
            if (!pushTypeSet.add(pushRule.getPushType())) {
                iterator.remove();
                continue;
            }
            pushTypeList.add(pushRule.getPushType());
            pushRule.setCreateTime(utcNowTime);
            pushRule.setUpdateTime(utcNowTime);
        }

        //数据库去重
        Map<String, Object> map = new HashMap<>();
        map.put("userId", rule.getFkId());
        map.put("userType", rule.getFkIdType());
        map.put("pushTypes", pushTypeList);
        List<PushRule> pushRuleDb = pushRuleMapper.getByPushTypes(map);
        if (pushRuleDb.size() > 0) {
            Set<Integer> existTypeSet = new HashSet<>();
            pushRuleDb.forEach(pushRule -> existTypeSet.add(pushRule.getPushType()));
            Iterator<PushRule> iterator2 = pushRules.iterator();
            while (iterator2.hasNext()) {
                if (existTypeSet.contains(iterator2.next().getPushType())) {
                    iterator2.remove();
                }
            }
        }
        if (pushRules.size() > 0) {
            pushRuleMapper.addBatch(pushRules);
        }
    }

    @Override
    public void update(PushRuleDto pushRuleDto){
        if (pushRuleDto.getPushRuleId() == null) {
            return;
        }
        pushRuleDto.setUpdateTime(DateTimeUtil.getUTCNowTime());
        pushRuleMapper.update(PushRuleConvertor.INSTANCE.fromDto(pushRuleDto));
    }

    @Override
    public void banEmailBatch(Long userId, Integer userType, Boolean emailFlag, List<Long> pushRuleIds) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("userType", userType);
        map.put("emailFlag", emailFlag);
        map.put("pushRuleIds", pushRuleIds);
        map.put("updateTime", DateTimeUtil.getUTCNowTime());
        pushRuleMapper.banEmailBatch(map);
    }

    @Override
    public void updateEmailBatch(Long userId, Integer userType, String email, String lang, List<Long> pushRuleIds) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("userType", userType);
        map.put("email", email);
        map.put("pushRuleIds", pushRuleIds);
        map.put("updateTime", DateTimeUtil.getUTCNowTime());
        if (StringUtils.isNotBlank(lang)) {
            map.put("lang", LangConstant.getLanCode(lang));
        }
        pushRuleMapper.updateEmailBatch(map);
    }
}
