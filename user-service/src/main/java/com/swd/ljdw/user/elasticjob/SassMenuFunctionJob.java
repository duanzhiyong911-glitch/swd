package com.swd.ljdw.user.elasticjob;

import com.alibaba.fastjson.JSON;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.user.entity.po.RoleMenu;
import com.swd.ljdw.user.entity.vo.MenuRedisCacheVo;
import com.swd.ljdw.user.entity.vo.MenuVo;
import com.swd.ljdw.user.service.impl.MenuServiceImpl;
import com.swd.ljdw.user.service.impl.RoleMenuServiceImpl;
import com.swd.ljdw.user.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//2025年2月6日15:42:18，无用，停掉

/**
 * @Description 菜单、功能、角色缓存
 * @Author liduchang
 */
//@Slf4j
//@Component
//@CustomJob(cron="0 0/5 * * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class SassMenuFunctionJob extends BaseSimpleJob {
//
//    @Autowired
//    private RedisUtils redisUtils;
//    @Autowired
//    private RoleMenuServiceImpl roleMenuService;
//    @Autowired
//    private MenuServiceImpl menuService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        setRoleMenuRedisCache();
//        setMenuAllRedisCache();
//        long end = System.currentTimeMillis();
//        log.info("SassMenuFunctionJob comsune：{}ms", end - start);
//    }
//
//    private void setRoleMenuRedisCache() {
//        List<RoleMenu> roleMenus = roleMenuService.listAllRoleMenu();
//        if (CollectionUtils.isEmpty(roleMenus)){
//            return;
//        }
//        Map<Long, List<RoleMenu>> roleMenuMap = roleMenus.stream().collect(Collectors.groupingBy(RoleMenu::getRoleId));
//        for (Long roleId : roleMenuMap.keySet()) {
//            String sassMenuRoleKey = RedisConstant.getSassMenuRoleKey(roleId);
//            List<Long> roleMenusList = roleMenuMap.get(roleId).stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
//            redisUtils.sSet(sassMenuRoleKey, roleMenusList.toArray(new Long[0]));
//        }
//    }
//
//    private void setMenuAllRedisCache() {
//        List<MenuVo> menuList = menuService.list();
//        if (CollectionUtils.isEmpty(menuList)){
//            return;
//        }
//        List<String> cacheVoStrList = menuList.stream().map(vo ->
//            JSON.toJSONString(new MenuRedisCacheVo(vo.getMenuId(),vo.getUrl(), vo.getType()))
//        ).collect(Collectors.toList());
//        String sassMenuAllKey = RedisConstant.getSassMenuAllKey();
//        redisUtils.del(sassMenuAllKey);
//        redisUtils.lSet(sassMenuAllKey, cacheVoStrList.toArray(new String[0]));
//    }
//
//
//
//
//
//
//
//}
