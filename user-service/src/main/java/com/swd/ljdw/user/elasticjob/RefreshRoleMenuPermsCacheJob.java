package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.MenuBusinessEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.user.entity.po.UserRole;
import com.swd.ljdw.user.entity.vo.RoleVo;
import com.swd.ljdw.user.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

//2025年2月6日15:39:05，无用，停掉

/**
 * @author zcone
 */
//@Slf4j
//@Component
//@CustomJob(cron = "30 */5 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE
////        ,
////        shardingTotalCount = 10,
////        shardingItemParameters = "0=0,1=1,2=2,3=3,4=4,5=5,6=6,7=7,8=8,9=9"
//)
//public class RefreshRoleMenuPermsCacheJob extends BaseSimpleJob {
//
//    @Autowired
//    private UserService userService;
//    @Autowired
//    private UserRoleService userRoleService;
//    @Autowired
//    private MenuService menuService;
//    @Autowired
//    private RedisTemplate<String, String>  redisTemplate;
//    @Autowired
//    private EmployeeService employeeService;
//    @Autowired
//    private RoleService roleService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        String shardingParameter = shardingContext.getShardingParameter();
//        process(shardingParameter);
//        long end = System.currentTimeMillis();
//        log.info("刷新角色菜单权限缓存分片任务[userId以{}结尾]完成！耗时：{}毫秒", shardingParameter, (end-start));
//    }
//
//    public void process(String userIdEnd) {
////        List<Long> userIdList = userService.getByUserIdEnd(userIdEnd);
////        List<Long> userIdList = employeeService.listAllEmployeeId();
////        if (CollectionUtils.isEmpty(userIdList)) {
////            log.warn("不存在以{}结尾的用户, 此分片任务无需刷新角色菜单权限缓存", userIdEnd);
////            return;
////        }
////        for (List<Long> userIdSubList : ListUtil.partition(userIdList, BatchLimitConstant.MAX_COUNT_500)) {
//            refreshRoleMenuPermsCache();
////        }
//    }
//
//    private void refreshRoleMenuPermsCache() {
////        for (Long userId : userIdSubList) {
//        List<RoleVo> roleVos = roleService.listAllRole();
////        List<UserRole> userRoles = userRoleService.getByUserId(userId);
//        if (CollUtil.isEmpty(roleVos)) {
//            return;
//        }
//        for (RoleVo role : roleVos) {
//            Long roleId = role.getRoleId();
//            for (MenuBusinessEnum value : MenuBusinessEnum.values()) {
//                List<String> menuPermsList = menuService.getMenuPermsByRoleId(roleId, value.getMenuBusiness());
//                if (CollUtil.isNotEmpty(menuPermsList)) {
//                    updateCache(roleId, value.getMenuBusiness(), menuPermsList);
//                }
//            }
//        }
////        }
//    }
//
//    @SuppressWarnings("unchecked")
//    private void updateCache(Long roleId, Integer menuBusiness, List<String> menuPermsList) {
//        String roleMenuKey = RedisConstant.getRoleMenuKey(roleId, menuBusiness);
//
//        RedisSerializer keySerializer =  redisTemplate.getKeySerializer();
//        RedisSerializer valueSerializer = redisTemplate.getValueSerializer();
//        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
//            byte[] keyByteArr = keySerializer.serialize(roleMenuKey);
//            connection.del(keyByteArr);
//            for (String menuPerms : menuPermsList) {
//                if (StringUtils.isNotBlank(menuPerms)){
//                    connection.sAdd(keyByteArr, valueSerializer.serialize(menuPerms));
//                }
//            }
//            return null;
//        });
//    }
//
//}
