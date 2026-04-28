package com.swd.ljdw.device.elasticjob;

import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.device.service.OrderLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/12/29
 */
//@Slf4j
//@Component
//public class OrderLogMigrateJobHandler {
//    @Autowired
//    private OrderLogService orderLogService;
//
//    private static final long KEEP_DAY = 31L;
//
//    public void orderLogMigrate() {
//        LocalDateTime startTime = LocalDateTime.now(ZoneOffset.UTC).minusDays(KEEP_DAY);
//        LocalDateTime endTime;
//        while (true) {
//            endTime = orderLogService.getMinSendTimeByLimit(startTime, BatchLimitConstant.MAX_COUNT_1000);
//            if (Objects.isNull(endTime)) {
//                return;
//            }
//            try {
//                // 实际操作条数不一定等于BATCH_SIZE, 可能由于存在相同sendTime导致操作数量略多于BATCH_SIZE
//                orderLogService.orderLogMigrate(startTime, endTime);
//                log.debug("迁移指令记录成功, startTime={}, endTime={}", startTime, endTime);
//            } catch (Exception e) {
//                log.error("迁移指令记录失败, startTime={}, endTime={}", startTime, endTime, e);
//            }
//            startTime = endTime;
//        }
//    }
//}
