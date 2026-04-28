package com.swd.ljdw.user.service.impl;

import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.Activity;
import com.swd.ljdw.user.entity.pojo.ActivityRelation;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.ActivityUserVo;
import com.swd.ljdw.user.mapper.core.ActivityDao;
import com.swd.ljdw.user.service.ActivityRelationService;
import com.swd.ljdw.user.service.ActivityService;
import com.swd.ljdw.user.service.EmployeeService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.ProclamatPushService;
import com.swd.ljdw.user.util.ListUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
@Service("activityService")
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityDao activityDao;
    @Autowired
    private ActivityRelationService activityRelationService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private ProclamatPushService proclamatPushService;

    /**
     * 获取列表
     * @author saiuna
     */
    @Override
    public List<Activity> getList(Map<String, Object> params){
        return activityDao.getList(params);
    }

    @Override
    public List<Activity> getListSearch(Map<String, Object> params) {
        return activityDao.getListSearch(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params) {
        return activityDao.getListCount(params);
    }

    @Override
    public Integer getListCountSearch(Map<String, Object> params) {
        return activityDao.getListCountSearch(params);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Activity activity, List<Long> entIds){
        Long activityId = activity.getActivityId();
        Activity selectById = this.selectById(activityId);
        if (selectById == null) {
            return;
        }
        activity.setUpdateTime(DateTimeUtil.getUTCNowTime());
        activityDao.update(activity);
        if (CollectionUtils.isEmpty(entIds)) {
           return;
        }
        List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(entIds);
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return;
        }
        Set<Long> collect = entIds.stream().collect(Collectors.toSet());
        // 不用修改，参数从前端获取，长度可控
        List<Employee> employeeList = employeeService.getSupperAdminOfEnt(collect);
        List<Long> userIds = employeeList.stream().map(Employee::getEmployeeId).collect(Collectors.toList());

        List<ActivityRelation> relations = activityRelationService.getByActivityId(activityId);
        Set<Long> userIdDbSet = new HashSet<>((int) (relations.size()/0.75) + 1);
        relations.forEach(relation -> userIdDbSet.add(relation.getFkId()));

        List<Long> uniqueUserIds = ListUtils.getUniqueCollection(userIds);
        List<Long> removeUserIds = new ArrayList<>();
        Set<Long> existsUserIdSet = new HashSet<>();

        Iterator<Long> iterator = uniqueUserIds.iterator();
        while (iterator.hasNext()) {
            Long userId = iterator.next();
            //移除相同的
            if (userIdDbSet.contains(userId)) {
                existsUserIdSet.add(userId);
                iterator.remove();
            }
        }

        for (ActivityRelation relation : relations) {
            if (!existsUserIdSet.contains(relation.getFkId())) {
                removeUserIds.add(relation.getFkId());
            }
        }

        //添加 不存在的
        if (uniqueUserIds.size() > 0) {
            String title = StringUtils.isBlank(activity.getTitle()) ?  selectById.getTitle() : activity.getTitle();
            activityRelationService.addActivity(activityId, title, uniqueUserIds);
        }

        //删除 待移除的
        if (removeUserIds.size() > 0) {
            activityRelationService.deleteByActivityId(activityId, removeUserIds);
        }

        //更新冗余字段
        if (StringUtils.isNotBlank(activity.getTitle())) {
            ActivityRelation relation = new ActivityRelation();
            relation.setActivityId(activityId);
            relation.setTitle(activity.getTitle());
            activityRelationService.updateTitle(relation);
        }
    }

    @Override
    public void publish(Long activityId) {
        Activity activity = this.selectById(activityId);
        if (activity == null) {
            return;
        }
        activity.setPublishFlag(Boolean.TRUE);
        activity.setUpdateTime(DateTimeUtil.getUTCNowTime());
        activityDao.update(activity);

        push(activity);
    }

    @Override
    public Activity selectById(Long activityId){
        return activityDao.selectById(activityId);
    }

    @Override
    public List<Activity> selectByGreaterThanId(Long activityId){
        return activityDao.selectByGreaterThanId(activityId);
    }

    @Override
    public void insert(Activity activity){
        activity.setShowStatu(activity.getShowStatu() == null ? Boolean.TRUE : activity.getShowStatu());
        String nowTime = DateTimeUtil.getUTCNowTime();
        activity.setCreateTime(nowTime);
        activity.setUpdateTime(nowTime);
        activityDao.insert(activity);
    }


    @Override
    @Transactional
    public void removeByIds(List<Long> activityIds) {
        activityDao.removeByIds(activityIds);
    }

    @Override
    public List<ActivityUserVo> selectUserByActivityId(Map<String, Object> params) {
        return activityDao.selectUserByActivityId(params);
    }

    @Override
    public List<User> selectUserByActivityIdNoPage(Long activityId) {
        List<User> users = activityDao.selectUserByActivityIdNoPage(activityId);
        if (CollectionUtils.isEmpty(users)){
            return Lists.newArrayList();
        }
        List<User> result = Lists.newArrayList();
        for (User user : users) {
            if (Objects.nonNull(user)){
                user.setUserType(UserConstant.USER_TYPE_SAAS);
                result.add(user);
            }
        }
        return result;
    }

    @Override
    public Integer getUserCountByActivityId(Map<String, Object> params) {
        return activityDao.getUserCountByActivityId(params);
    }

    @Override
    public void push(Activity activity) {
        if (BooleanUtils.isTrue(activity.getPublishFlag())) {
            proclamatPushService.pushActivity2App(activity);
        }
    }
}