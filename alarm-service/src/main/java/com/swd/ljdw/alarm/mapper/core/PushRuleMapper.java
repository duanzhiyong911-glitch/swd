package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.PushRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 邮箱推送规则
 * 
 * @author saiuna
 * @date 2021-04-26 15:54:22
 */
@Mapper
public interface PushRuleMapper {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-26 15:54:22
     */
    List<PushRule> getList(Map<String, Object> params);

    void update(PushRule pushRule);

    void updateEmailBatch(Map<String, Object> params);

    void banEmailBatch(Map<String, Object> params);

    PushRule selectById(@Param("pushRuleId") Long pushRuleId);

    void addBatch(@Param("list") List<PushRule> pushRule);

    List<PushRule> getByPushTypes(Map<String, Object> map);

    PushRule getByPushType(Map<String, Object> map);
}
