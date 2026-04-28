package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.mid.CarDto;
import com.swd.ljdw.user.entity.pojo.PunchTimeRedisRule;
import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import com.swd.ljdw.user.entity.pojo.vo.PunchTimeRuleVo;
import com.swd.ljdw.user.mapper.core.PunchTimeRuleDao;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.PunchTimeRuleService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.ListUtils;
import com.swd.ljdw.user.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 *
 *
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
@Service("punchTimeRuleService")
public class PunchTimeRuleServiceImpl implements PunchTimeRuleService {

    @Autowired
    private PunchTimeRuleDao punchTimeRuleDao;

    @Autowired
    private CarService carService;

    @Autowired
    private RedisService redisService;

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    @Override
    public List<PunchTimeRule> getList(PunchTimeRule punchTimeRule){
        return  punchTimeRuleDao.getList(punchTimeRule);
    }

    @Override
    public Integer getListCount(PunchTimeRule punchTimeRule){
        return  punchTimeRuleDao.getListCount(punchTimeRule);
    }

    @Override
    public void update(PunchTimeRule punchTimeRule){
        punchTimeRuleDao.update(punchTimeRule);
    }

    @Override
    public PunchTimeRule selectById(Long ruleId){
        return punchTimeRuleDao.selectById(ruleId);
    }

    @Override
    public void insert(PunchTimeRule punchTimeRule){
         punchTimeRuleDao.insert(punchTimeRule);
    }

    @Override
    public void removeByIds(List<Long> ruleIds){
         punchTimeRuleDao.removeByIds(ruleIds);
    }

    @Override
    public Integer getRuleListCount(PunchTimeRule punchTimeRule) {
        return punchTimeRuleDao.getListCount(punchTimeRule);
    }

    @Override
    public List<PunchTimeRule> getRuleList(PunchTimeRule punchTimeRule) {
        return punchTimeRuleDao.getList(punchTimeRule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JsonResult bindRule(PunchTimeRuleVo timeRuleVo) {
        List<Long> carIds = timeRuleVo.getCarIds();
        List<CarDto> carDtos = new ArrayList<>(carIds.size());
        if (carIds.size() > 1990) {
            List<List<Long>> subList = ListUtils.subList(carIds, 1990);
            for (List<Long> sub : subList) {
                carDtos.addAll(carService.getBaseByCarIds(sub));
            }
        } else {
            carDtos.addAll(carService.getBaseByCarIds(carIds));
        }
        List<PunchTimeRule> punchTimeRules = timeRuleVo.getPunchTimeRules();
        List<PunchTimeRule> ruleList = new ArrayList<>(carIds.size() * punchTimeRules.size());

        List<String> imeis = new ArrayList<>(carDtos.size());

        for (CarDto carDto : carDtos) {
            if (!CarConstant.PUNCH_TYPES.contains(carDto.getMachineType())) {
                continue;
            }
            for (PunchTimeRule rule : punchTimeRules) {
                PunchTimeRule timeRule = new PunchTimeRule(carDto.getImei(), Boolean.FALSE,
                        DateTimeUtil.getUTCNowTime(), rule.getStartTime(), rule.getEndTime());
                ruleList.add(timeRule);
            }
            imeis.add(carDto.getImei());
        }

        //全量移除已存在的
        if (imeis.size() > 1990) {
            List<List<String>> subImeis = ListUtils.subList(imeis, 1990);
            for (List<String> sub : subImeis) {
                this.removeByImeis(sub);
            }
        } else {
            this.removeByImeis(imeis);
        }

        //分批入库
        if (ruleList.size() > 280) {
            List<List<PunchTimeRule>> subList = ListUtils.subList(ruleList, 280);
            for (List<PunchTimeRule> subRule : subList) {
                punchTimeRuleDao.addBatch(subRule);
            }
        } else if(ruleList.size() > 0){
            punchTimeRuleDao.addBatch(ruleList);
        }
        //保存到Redis
        if(ruleList.size() > 0){
            Map<String, List<PunchTimeRedisRule>> imeiMap = new HashMap<>();
            for (PunchTimeRule punchTimeRule : ruleList) {
                if(punchTimeRule.getDeleted() != null && punchTimeRule.getDeleted()){
                    continue;
                }
                String imei = punchTimeRule.getImei();
                PunchTimeRedisRule redisRule = new PunchTimeRedisRule(punchTimeRule.getImei(), punchTimeRule.getStartTime(), punchTimeRule.getEndTime());
                if(!imeiMap.containsKey(imei)){
                    List<PunchTimeRedisRule> redisRules = new ArrayList<>();
                    redisRules.add(redisRule);
                    imeiMap.put(imei, redisRules);
                }else {
                    imeiMap.get(imei).add(redisRule);
                }
            }
            for (String imei : imeiMap.keySet()) {
                List<PunchTimeRedisRule> sortRules = imeiMap.get(imei).stream().sorted().collect(Collectors.toList());
                String value = JSONObject.toJSONString(sortRules);
                redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.PUNCH_RULE_TIME, value);
            }
        }
        return JsonResponseUtil.succ();
    }

    @Override
    public void removeByImeis(List<String> imeis) {
        if (CollUtil.isEmpty(imeis)) {
            return;
        }
        punchTimeRuleDao.removeByImeis(imeis);
    }

    @Override
    public void addBatch(List<PunchTimeRule> punchTimeRules) {
        if (CollUtil.isEmpty(punchTimeRules)) {
            return;
        }
        if (punchTimeRules.size() > 280) {
            List<List<PunchTimeRule>> subList = ListUtils.subList(punchTimeRules, 280);
            for (List<PunchTimeRule> subRule : subList) {
                punchTimeRuleDao.addBatch(subRule);
            }
        } else {
            punchTimeRuleDao.addBatch(punchTimeRules);
        }
    }

    @Override
    public List<PunchTimeRule> getByImei(String imei) {
        return punchTimeRuleDao.getByImei(imei);
    }

//    @Override
//    public List<PunchTimeRule> getByImeis(List<String> imeis){
//        return punchTimeRuleDao.getByImeis(imeis);
//    }

}