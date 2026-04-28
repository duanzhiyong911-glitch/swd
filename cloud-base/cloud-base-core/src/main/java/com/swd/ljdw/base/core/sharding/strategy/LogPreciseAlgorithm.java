package com.swd.ljdw.base.core.sharding.strategy;

import com.google.common.collect.Range;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.standard.PreciseShardingValue;
import org.apache.shardingsphere.api.sharding.standard.RangeShardingAlgorithm;
import org.apache.shardingsphere.api.sharding.standard.RangeShardingValue;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * @author LSY
 * @since 2022/10/26
 */
@Component
public class LogPreciseAlgorithm implements PreciseShardingAlgorithm<String>, RangeShardingAlgorithm<String> {

    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    /** 最多只能查询前6个月 */
    private static final int LOGIC_DURATION = 6;

    @Override
    public String doSharding(Collection<String> collection, PreciseShardingValue<String> preciseShardingValue) {
        String logicTableName = preciseShardingValue.getLogicTableName();
        String date = preciseShardingValue.getValue();
        LocalDateTime localDateTime = LocalDateTime.parse(date, DATE_TIME_FORMATTER);
        String suffix = MONTH_FORMATTER.format(localDateTime);
        return logicTableName + suffix;
    }

    @Override
    public Collection<String> doSharding(Collection<String> collection, RangeShardingValue<String> rangeShardingValue) {
        String logicTableName = rangeShardingValue.getLogicTableName();
        Range<String> valueRange = rangeShardingValue.getValueRange();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lowerLocalDateTime = transLower(valueRange, now);
        LocalDateTime upperLocalDateTime = transUpper(valueRange, now);
        Set<String> dataNode = new HashSet<>(LOGIC_DURATION);
        // TODO 目前不按开闭区间处理，统一按闭区间处理，简化处理
        while (!lowerLocalDateTime.isAfter(upperLocalDateTime)) {
            dataNode.add(logicTableName + MONTH_FORMATTER.format(lowerLocalDateTime));
            lowerLocalDateTime = lowerLocalDateTime.plus(1, ChronoUnit.MONTHS);
        }
        // 由于退出循环时，lowerLocalDateTime和upperLocalDateTime可能是同一个月也可能不是，统一再添加一次，set不会重复添加
        dataNode.add(logicTableName + MONTH_FORMATTER.format(upperLocalDateTime));
        return dataNode;
    }

    private LocalDateTime transLower(Range<String> valueRange, LocalDateTime now) {
        LocalDateTime lowerLocalDateTime;
        LocalDateTime min = now.minus(LOGIC_DURATION, ChronoUnit.MONTHS);
        if (valueRange.hasLowerBound()) {
            lowerLocalDateTime = LocalDateTime.parse(valueRange.lowerEndpoint(), DATE_TIME_FORMATTER);
            if (lowerLocalDateTime.isBefore(min)) {
                lowerLocalDateTime = min;
            }
        } else {
            lowerLocalDateTime = min;
        }
        return lowerLocalDateTime;
    }

    private LocalDateTime transUpper(Range<String> valueRange, LocalDateTime now) {
        LocalDateTime upperLocalDateTime;
        if(valueRange.hasUpperBound()) {
            upperLocalDateTime = LocalDateTime.parse(valueRange.upperEndpoint(), DATE_TIME_FORMATTER);
            if (upperLocalDateTime.isAfter(now)) {
                upperLocalDateTime = now;
            }
        } else {
            upperLocalDateTime = now;
        }
        return upperLocalDateTime;
    }
}
