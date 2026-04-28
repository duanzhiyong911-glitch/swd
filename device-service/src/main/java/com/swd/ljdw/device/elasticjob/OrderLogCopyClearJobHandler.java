package com.swd.ljdw.device.elasticjob;

import com.swd.ljdw.device.service.OrderLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/12/29
 */
@Component
public class OrderLogCopyClearJobHandler {
    @Autowired
    private OrderLogService orderLogService;

    private static final long KEEP_DAY = 93L;

    private static final Integer BATCH_SIZE = 1000;

    public Integer clear() {
        LocalDateTime startTime = LocalDateTime.now(ZoneOffset.UTC).minusDays(KEEP_DAY);
        Integer total = 0;
        Integer affected;
        do {
            affected = orderLogService.clearCopy(startTime, BATCH_SIZE);
            total += affected;
        } while (Objects.equals(affected, BATCH_SIZE));
        return total;
    }
}
