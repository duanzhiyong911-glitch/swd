package com.swd.ljdw.user.elasticjob;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.user.entity.pojo.phone.ClientFriendsInvite;
import com.swd.ljdw.user.service.friend.ClientFriendsInviteService;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 好友邀请检测7天有效期
 * @author ZhangQin
 */
//@Slf4j
//@Component
//@CustomJob(cron = "0 0 0/1 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class FriendsInviteCheck extends BaseSimpleJob {
//
//    @Autowired
//    private ClientFriendsInviteService clientFriendsInviteService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        check();
//        long end = System.currentTimeMillis();
//        log.info("好友邀请有效期检测！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end - start);
//    }
//
//    private void check() {
//        log.info("好友邀请有效期检测开始==================");
//        Date nowDate = DateTimeUtil.getUTCDate();
//        QueryWrapper<ClientFriendsInvite> queryWrapper = new QueryWrapper<>();
//        // 只查询有效且未删除的邀请
//        queryWrapper.eq("effective", 0).eq("deleted", 0);
//        // 创建时间早于等于7天前的邀请
//        queryWrapper.le("createTime", DateUtil.offsetDay(nowDate, -7));
//        // 时间大于7天的有效数据
//        List<ClientFriendsInvite> list = clientFriendsInviteService.list(queryWrapper);
//        int count = list.size();
//        if (count == 0) {
//            log.info("当前无过期数据");
//        } else {
//            for (ClientFriendsInvite clientFriendsInvite : list) {
//                clientFriendsInvite.setEffective(1);
//                clientFriendsInviteService.updateById(clientFriendsInvite);
//            }
//            log.info(count + "条好友邀请超过7天过期，已设置失效");
//        }
//        log.info("好友邀请有效期检测结束==================");
//    }
//
//}
