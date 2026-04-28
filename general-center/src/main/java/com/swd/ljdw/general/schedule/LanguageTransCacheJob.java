package com.swd.ljdw.general.schedule;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import com.swd.ljdw.general.service.LanguageTransService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 语言缓存
 * @author liduchang
 * @since 2023/8/29
 */
@Slf4j
@Component
// 这个分布式定时任务可能不一定所有分片分发给所有服务节点，可能分发给同一个服务节点，所以如果每个服务节点都要执行，可能要使用@Schedule定时任务
public class LanguageTransCacheJob {

    /**
     * 读写缓存，ConcurrentMap实现读写安全性
     */
    private static Map<Integer, LanguageTrans> languageTransCache = Maps.newConcurrentMap();

    @Autowired
    private LanguageTransService languageTransService;

    @PostConstruct
    public void initLanguageTransCache(){
        setLanguageTransCache();
    }

    @Scheduled(cron = "0 0/10 * * * ?")
    public void execute() {
        setLanguageTransCache();
    }

    private void setLanguageTransCache(){
        long start = System.currentTimeMillis();
        List<LanguageTrans> all = languageTransService.getAll();
        if (CollectionUtils.isEmpty(all)){
            languageTransCache = Maps.newHashMap();
            return;
        }
        languageTransCache = all.stream().collect(Collectors.toMap(LanguageTrans::getCode, Function.identity()));
        long end = System.currentTimeMillis();
        log.info("LanguageTransCacheJob！size:{}, 耗时：{}ms",languageTransCache.size(), end-start);
    }


    public static LanguageTrans getLanguageTransByCode(Integer code){
        return languageTransCache.get(code);
    }

    public static LanguageTrans addLanguageTransCache(Integer code, LanguageTrans languageTran){
        return languageTransCache.put(code, languageTran);
    }

    public static List<LanguageTrans> getLanguageTransByCodes(List<Integer> codes){

        if (CollectionUtils.isEmpty(codes)){
            return Collections.EMPTY_LIST;
        }
        List<LanguageTrans> reult =Lists.newArrayList();
        for (Integer code : codes) {
            if (languageTransCache.containsKey(code)){
                reult.add(languageTransCache.get(code));
            }
        }
        return reult;
    }

}
