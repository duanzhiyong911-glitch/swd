package com.swd.ljdw.gateway.config;

import com.alibaba.fastjson.JSON;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;
import java.util.TreeMap;

/**
 * @author LSY
 * @since 2025/9/28
 */
@Data
public class AdvancedSlidingWindowRateLimitProperties {
    @NotNull
    private Boolean enabled;
    @NotEmpty
    private TreeMap<String, Long> observationPeriod;
    @NotEmpty
    private TreeMap<String, Long> banDuration;
    @NotNull
    @Min(value = 1000)
    private Long windowMs;
    @NotNull
    @Positive
    private Integer baseLimit;
    @NotNull
    @Positive
    private Integer maxBanLevel;
    @NotEmpty
    private List<String> protectedUrls;

    private volatile String observationPeriodJsonStr;
    private volatile String banDurationJsonStr;

    public String getObservationPeriodJsonStr() {
        if (StringUtils.isBlank(observationPeriodJsonStr)) {
            synchronized (this) {
                if (StringUtils.isBlank(observationPeriodJsonStr)) {
                    observationPeriodJsonStr = JSON.toJSONString(observationPeriod);
                }
            }
        }
        return observationPeriodJsonStr;
    }

    public String getBanDurationJsonStr() {
        if (StringUtils.isBlank(banDurationJsonStr)) {
            synchronized (this) {
                if (StringUtils.isBlank(banDurationJsonStr)) {
                    banDurationJsonStr = JSON.toJSONString(banDuration);
                }
            }
        }
        return banDurationJsonStr;
    }

    public Long getMaxObservationPeriod() {
        return observationPeriod.lastEntry().getValue();
    }
}
