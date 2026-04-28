package com.swd.ljdw.user.service.impl;


import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.ActivityRelation;
import com.swd.ljdw.user.mapper.core.ActivityRelationDao;
import com.swd.ljdw.user.service.ActivityRelationService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.util.CommomUtil;
import com.swd.ljdw.user.util.HMapUtils;
import com.swd.ljdw.user.util.ListUtils;
import com.swd.ljdw.user.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 活动公告
 */
@Service("activityRelationService")
public class ActivityRelationServiceImpl implements ActivityRelationService {

    @Autowired
    private ActivityRelationDao activityRelationDao;

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private EmployeeService employeeService;

    /**
     * 获取列表
     */
    @Override
    public List<ActivityRelation> getList(Map<String, Object> params) {
        return activityRelationDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params) {
        return activityRelationDao.getListCount(params);
    }

    @Override
    public void updateTitle(ActivityRelation activityRelation) {
        activityRelationDao.updateTitle(activityRelation);
    }


    @Override
    public ActivityRelation selectById(Long activityId) {
        return activityRelationDao.selectById(activityId);
    }

    @Override
    public void insertBatch(List<ActivityRelation> activityRelations) {
        if (CollectionUtils.isEmpty(activityRelations)) {
            return;
        }
        activityRelations.forEach(e->{
            if(e.getReadFlag()==null){
                e.setReadFlag(false);
            }
        });
        activityRelationDao.insertBatch(activityRelations);
    }

    @Override
    public void addActivity(Long activityId, String title, List<Long> entIds) {
        List<ActivityRelation> activityRelations = new ArrayList<>(entIds.size());
//        List<User> users = userService.getByUserIdBatch(entIds);
        List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(entIds);
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return;
        }
        Set<Long> collect = entIds.stream().collect(Collectors.toSet());
        // 不用修改，参数从前端传过来，长度可控
        List<Employee> employeeList = employeeService.getSupperAdminOfEnt(collect);
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        for (Employee enterprise : employeeList) {
            activityRelations.add(new ActivityRelation(activityId, enterprise.getEmployeeId(), FkIdType.EMPLOYEE, enterprise.getNickName(), title, utcNowTime));
        }
        System.out.println( CommomUtil.getHandleBatchSize(ActivityRelation.class));
        List<List<ActivityRelation>> subList = ListUtils.subList(activityRelations, CommomUtil.getHandleBatchSize(ActivityRelation.class));
        for (List<ActivityRelation> relations : subList) {
            this.insertBatch(relations);
        }
    }

    @Override
    public void updateReadAll(ActivityRelation activityRelation) {
        activityRelationDao.updateReadByUser(activityRelation);
    }

    @Override
    public void updateReadById(ActivityRelation relation) {
        if (relation.getRelationId() == null) {
            return;
        }
        activityRelationDao.updateReadByUser(relation);
    }

    @Override
    public Integer getUnReadCount(Long userId, Integer userType) {
        Map<String, Object> map = new HMapUtils()
                .put("fkId", userId)
                .put("fkIdType", FkIdType.fromUserType(userType))
                .put("readFlag", Boolean.FALSE);
        return activityRelationDao.getListCount(map);
    }

    @Override
    public List<ActivityUserMsgDigestVo> getUnReadAct(Long userId, Integer userType) {
        Map<String, Object> params = new HashMap<>();
        params.put("fkId", userId);
        params.put("fkIdType", FkIdType.fromUserType(userType));
        params.put("readFlag", Boolean.FALSE);
        return activityRelationDao.getUnReadAct(params);
    }

    @Override
    public void deleteByActivityId(Long activityId, List<Long> removeUserIds) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("activityId", activityId);
        List<List<Long>> subList = ListUtils.subList(removeUserIds, 500);
        for (List<Long> sub : subList) {
            map.put("fkIds", StringUtil.getCollectToString(sub));
            activityRelationDao.deleteByActivityId(map);
        }
    }

    @Override
    public void deleteBatchByUser(Long userId, List<Long> activityIds) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("fkId", userId);
        map.put("activityIds", StringUtil.getCollectToString(activityIds));
        activityRelationDao.deleteBatchByUser(map);
    }

    @Override
    public List<ActivityRelation> getByActivityId(Long activityId) {
        return activityRelationDao.getByActivityId(activityId);
    }

    @Override
    public List<ActivityRelation> getBaseByActivityId(Long activityId) {
        return activityRelationDao.getBaseByActivityId(activityId);
    }

    @Override
    public void updateRead(Long userId, List<Long> activityIds) {
        Map<String, Object> map = new HashMap<>(4);
        map.put("fkId", userId);
        map.put("activityIds", StringUtil.getCollectToString(activityIds));
        activityRelationDao.updateRead(map);
    }
}