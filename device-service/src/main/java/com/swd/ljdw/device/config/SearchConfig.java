package com.swd.ljdw.device.config;

import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author LSY
 * @since 2025/8/22
 */
@Data
@Component
@ConfigurationProperties(prefix = "search")
public class SearchConfig {
    private List<Long> notSupportFuzzySearchEntIdList = new ArrayList<>();

    public boolean isSupportFuzzySearch(TokenUser user) {
        return isSupportFuzzySearch(user.getEntId());
    }

    public boolean isSupportFuzzySearch(Long entId) {
        return !notSupportFuzzySearchEntIdList.contains(entId);
    }
}