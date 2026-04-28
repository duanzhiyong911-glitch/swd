package com.swd.ljdw.user.schedule;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetail;
import com.swd.ljdw.user.service.IWithdrawalsDetailService;
import com.swd.ljdw.user.service.withdraw.YunZhangHuWithdrawalCorrectionImpl;
import com.swd.ljdw.user.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * 提现定时任务
 */
@Slf4j
@Component
public class WithdrawJob {

    @Autowired
    private IWithdrawalsDetailService withdrawalsDetailServiceImpl;
    @Autowired
    private YunZhangHuWithdrawalCorrectionImpl yunZhangHuWithdrawalCorrectionImpl;

    @Autowired
    private RedissonUtils redissonUtils;
    public static final String LOCK_PREFIX = "withdraw:JobTime:";

    @Scheduled(cron = "0 0 0 * * ?")
    public void withdrawalTask() {
        String lockName = LOCK_PREFIX + 0;
        Boolean lockFlag = redissonUtils.tryLockWithDog(lockName);
        try {
            if (lockFlag) {
                log.info("{},提现订单状态更新开始==================");
                List<WithdrawalsDetail> list = withdrawalsDetailServiceImpl.listWithdrawalsDetailByTimeRange(null, null, 0);
                list.forEach(withdrawalsDetail -> {
                    try {
                        log.info("更新订单状态，业务订单号{}", withdrawalsDetail.getBusTradeNo());
                        yunZhangHuWithdrawalCorrectionImpl.updateOrderInfo(withdrawalsDetail.getBusTradeNo());
                    } catch (Exception e) {
                        log.error("更新订单状态异常，业务订单号{}", withdrawalsDetail.getBusTradeNo());
                    }
                });
                log.info("{},提现订单状态更新结束==================");
            }
        } finally {
            if (lockFlag) {
                redissonUtils.unlock(lockName);
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void successfulWithdrawalTask() {
        String lockName = LOCK_PREFIX + 1;
        Boolean lockFlag = redissonUtils.tryLockWithDog(lockName);
        try {
            if (lockFlag) {
                String startTime = DateTimeUtil.getThirtyDaysAgo();
                String endTime = DateTimeUtil.getEndOfDay();
                log.info("{},提现订单状态更新开始==================", startTime);
                List<WithdrawalsDetail> list = withdrawalsDetailServiceImpl.listWithdrawalsDetailByTimeRange(startTime, endTime, 1);
                list.forEach(withdrawalsDetail -> {
                    try {
                        log.info("更新订单状态，业务订单号{}", withdrawalsDetail.getBusTradeNo());
                        yunZhangHuWithdrawalCorrectionImpl.updateOrderInfo(withdrawalsDetail.getBusTradeNo());
                    } catch (Exception e) {
                        log.error("更新订单状态异常，业务订单号{}", withdrawalsDetail.getBusTradeNo());
                    }
                });
                log.info("{},提现订单状态更新结束==================", endTime);
            }
        } finally {
            if (lockFlag) {
                redissonUtils.unlock(lockName);
            }
        }
    }
}
