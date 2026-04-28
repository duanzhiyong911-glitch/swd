package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.config.TrackShareConfig;
import com.swd.ljdw.user.entity.vo.CustomAppInfoVO;
import com.swd.ljdw.user.service.CustomAppService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @author xJh
 * @date 2025/10/16
 **/
@Service
@Slf4j
public class DomainResolverService {

    @Autowired
    private TrackShareConfig trackShareConfig;

    @Autowired
    private CustomAppService customAppService;

    /**
     * 解析轨迹页面域名
     */
    public String resolveTrackDomain(Long entId, String appId) {
        return resolveDomain(entId, appId, trackShareConfig.getAppIdDomainMap(), trackShareConfig.getDomainName(), "实时位置分享")
                + trackShareConfig.getTrackSuffix();
    }

    /**
     * 解析轨迹分享域名
     */
    public String resolveTrackShareDomain(Long entId, String appId) {
        return resolveDomain(entId, appId, trackShareConfig.getAppIdDomainMap(), trackShareConfig.getDomainName(), "轨迹分享")
                + trackShareConfig.getTrackShareSuffix();
    }

    /**
     *
     *
     * @param entId 企业ID
     * @param appId 请求参数
     * @param domainMap 域名映射配置
     * @param defaultDomain 默认域名
     * @param domainType 分享类型描述
     * @return 解析后的域名
     */
    private String resolveDomain(Long entId, String appId, Map<String, String> domainMap, String defaultDomain, String domainType) {
        if (StringUtils.isBlank(appId)) {
            log.warn("{}请求中未提供App ID", domainType);
            return defaultDomain;
        }
        String mappedDomain = domainMap.getOrDefault(appId, defaultDomain);
        if (trackShareConfig.getCustomAppDefault().contains(appId)) {
            CustomAppInfoVO appInfo = customAppService.getAppInfo(entId);

            if (Objects.nonNull(appInfo)) {
                mappedDomain = "https://" + appInfo.getCustomApp().getDomainName();
            }
        }
        return mappedDomain;
    }


}
