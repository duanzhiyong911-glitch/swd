package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import com.swd.ljdw.user.entity.pojo.vo.PunchTimeRuleVo;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public interface PunchTimeRuleService  {


    /**
     * 获取  列表
     *
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    List<PunchTimeRule> getList(PunchTimeRule punchTimeRule);

    Integer getListCount(PunchTimeRule punchTimeRule);


    void update(PunchTimeRule punchTimeRule);

    PunchTimeRule selectById(Long ruleId);

    void insert(PunchTimeRule punchTimeRule);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    void removeByIds(List<Long> ruleIds);


    /**
     * 获取上班时间的设置 数量
     * @author saiuna
     * @Date: 2021/4/6  11:02
     */
    Integer getRuleListCount(PunchTimeRule punchTimeRule);

    /**
     * 获取上班时间的设置 列表
     * @author saiuna
     * @Date: 2021/4/6  11:03
     */
    List<PunchTimeRule> getRuleList(PunchTimeRule punchTimeRule);

    /**
     * 批量绑定打卡时间
     * @author saiuna
     * @Date: 2021/4/6  16:39
     */
    JsonResult bindRule(PunchTimeRuleVo timeRuleVo);


    /**
     * 根据imei批量删除
     * @author saiuna
     * @Date: 2021/4/6  18:18
     */
    void removeByImeis(List<String> imeis);

    /**
     * 批量添加
     * @author saiuna
     * @Date: 2021/4/6  19:02
     */
    void addBatch(List<PunchTimeRule> punchTimeRules);

    List<PunchTimeRule> getByImei(String imei);

    /**
     * 通过Imeis获取
     * @param imeis
     * @return
     */

//    List<PunchTimeRule> getByImeis(List<String> imeis);
}

