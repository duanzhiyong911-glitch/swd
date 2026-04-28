package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public interface PunchTimeRuleDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    List<PunchTimeRule> getList(PunchTimeRule punchTimeRule);

    Integer getListCount(PunchTimeRule punchTimeRule);

    void update(PunchTimeRule punchTimeRule);

    PunchTimeRule selectById(@Param("ruleId") Long ruleId);

    void insert(PunchTimeRule punchTimeRule);

    void removeByIds(@Param("array") List<Long> ruleIds);

    void removeByImeis(@Param("array") List<String> imeis);

    /**
     * 批量添加
     * @author saiuna
     * @Date: 2021/4/6  18:56
     */
    void addBatch(@Param("ruleList") List<PunchTimeRule> ruleList);

    List<PunchTimeRule> getByImei(@Param("imei") String imei);

//    List<PunchTimeRule> getByImeis(@Param("imeis") List<String> imeis);
}
