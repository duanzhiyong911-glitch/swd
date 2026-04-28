package com.swd.ljdw.gateway.constant;

import cn.hutool.core.collection.CollUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author zcone
 */
@Data
@Component
@RefreshScope
public class RoleMenuUrlProperties {

//    @Value("#{${menu.url}}")
    private Map<String, String> roleMenuUrlMap;

    public String getRoleMenuPerms(String url) {
        Map<String, String> tempMap = getRoleMenuUrlMap();
        if (CollUtil.isEmpty(tempMap)) {
            return null;
        }
        return tempMap.get(url);
    }

}
