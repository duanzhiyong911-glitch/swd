package com.swd.ljdw.api.helper;

import com.alibaba.fastjson.JSON;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.api.feign.alarm.RemoteUserPushInfoService;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.service.FkInfoSource;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * app推送、邮件推送helper
 *
 * @author lrk
 * @date 2025/10/17
 */
@Slf4j
@Service
public class MsgPushHelper {

    /**
     * 缓存用到的翻译
     */
    private Cache<String, String> transCache;

    @Autowired
    private RemoteLanguageTransService remoteLanguageTransService;
    @Autowired
    private RemoteUserPushInfoService remoteUserPushInfoService;
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    @Autowired
    private RemoteAppPushService remoteAppPushService;

    @PostConstruct
    public void init() {
        transCache = CacheBuilder.newBuilder()
                .maximumSize(1000)
                .build();
    }

    /**
     * 推送app
     */
    public void sendApp(AppPushMsgDto appPushMsgDto) {
        try {
            rocketMQTemplate.syncSend(RocketMQConstant.TOPIC_APP_PUSH_MSG, JSON.toJSONString(appPushMsgDto));
        } catch (Exception e) {
            log.error("MsgPushHelper send rocketmq msg error, caused by", e);
        }
    }

    /**
     * 推送app站内消息
     */
    public void sendAppIfSiteMsgPushOpen(RemoteUserPushInfoVo userPushInfoVo, Supplier<AppPushMsgDto> supplier) {
        if (!isOpen(userPushInfoVo.getSiteMsgPushFlag())) {
            return;
        }
        AppPushMsgDto appPushMsgDto = supplier.get();
        if (Objects.isNull(appPushMsgDto)) {
            return;
        }
        try {
            rocketMQTemplate.syncSend(RocketMQConstant.TOPIC_APP_PUSH_MSG, JSON.toJSONString(appPushMsgDto));
        } catch (Exception e) {
            log.error("MsgPushHelper send rocketmq msg error, caused by", e);
        }
    }

    public String getTrans(String lang, Integer code) {
        String trans = transCache.getIfPresent(joinLangAndCode(lang, code));
        if (StringUtils.isBlank(trans)) {
            refreshTransMap(lang, Lists.newArrayList(code));
        }
        return transCache.getIfPresent(joinLangAndCode(lang, code));
    }

    public Map<Integer, String> getTransMap(String lang, List<Integer> codes) {
        Map<Integer, String> transMap = codes.stream()
                .collect(Collectors.toMap(Function.identity(),
                        v -> Optional.ofNullable(transCache.getIfPresent(joinLangAndCode(lang, v))).orElse(StringUtils.EMPTY)));
        if (Objects.equals(codes.size(), transMap.values().stream().filter(StringUtils::isNoneBlank).count())) {
            return transMap;
        }
        refreshTransMap(lang, codes);
        return codes.stream()
                .collect(Collectors.toMap(Function.identity(),
                        v -> Optional.ofNullable(transCache.getIfPresent(joinLangAndCode(lang, v))).orElse(StringUtils.EMPTY)));
    }

    /**
     * 批量获取AppPush
     */
    public Map<String, List<AppPush>> getKey2AppPush(List<? extends FkInfoSource> sources) {
        List<RemoteFkIdResDto> fkIdResDtos = sources.stream()
                .map(v -> new RemoteFkIdResDto(v.getFkIdType(), v.getFkId()))
                .collect(Collectors.toList());
        List<AppPush> appPushList = remoteAppPushService.getByFkIdDtos(fkIdResDtos).getData();
        if (CollectionUtils.isEmpty(appPushList)) {
            return Collections.emptyMap();
        }
        return appPushList.stream()
                .collect(Collectors.groupingBy(v -> UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType())));
    }

    /**
     * 批量获取UserPushInfo
     */
    public Map<String, RemoteUserPushInfoVo> getKey2PushInfo(List<? extends FkInfoSource> sources) {
        List<GetByPushTypeDto> pushTypeDtos = sources.stream()
                .map(v -> {
                    GetByPushTypeDto pushTypeDto = new GetByPushTypeDto();
                    pushTypeDto.setFkId(v.getFkId());
                    pushTypeDto.setFkIdType(v.getFkIdType());
                    return pushTypeDto;
                })
                .collect(Collectors.toList());

        List<RemoteUserPushInfoVo> userPushInfoVos = remoteUserPushInfoService.getPushInfos(pushTypeDtos).getData();
        return userPushInfoVos.stream()
                .collect(Collectors.toMap(v ->
                                UserPushInfoUtils.joinFkIdAndFkIdType(v.getFkId(), v.getFkIdType()),
                        Function.identity(),
                        (a, b) -> a)
                );
    }

    private void refreshTransMap(String lang, List<Integer> codes) {
        List<LanguageTransVo> languageTransVos = remoteLanguageTransService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder()
                        .lang(lang)
                        .codes(codes)
                        .build())
                .getData();
        if (CollectionUtils.isNotEmpty(languageTransVos)) {
            languageTransVos.forEach(v -> {
                transCache.put(joinLangAndCode(lang, v.getCode()), v.getTrans());
            });
        }
    }

    private String joinLangAndCode(String lang, Integer code) {
        return lang + "_" + code;
    }

    private boolean isOpen(Integer flag) {
        return Objects.equals(1, flag);
    }

}
