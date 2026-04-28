package com.swd.ljdw.function.pack.schedule;

import com.google.common.collect.Maps;
import com.swd.ljdw.function.pack.entity.pojo.function.Function;
import com.swd.ljdw.function.pack.service.FunctionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 功能包缓存
 * @author liduchang
 * @since 2023/8/29
 */
@Slf4j
@Component
public class FunctionCacheJob {

    private static Map<Long, Function> functionCache = Maps.newHashMap();

    @Autowired
    private FunctionService functionService;

    @PostConstruct
    public void initFunctionCache(){
        setFunctionCache();
    }

    @Scheduled(cron = "0/10 * * * * ?")
    public void execute() {
        setFunctionCache();
    }

    private void setFunctionCache(){
        long start = System.currentTimeMillis();
        List<Function> all = functionService.list();
        if (CollectionUtils.isEmpty(all)){
            functionCache = Maps.newHashMap();
            return;
        }
        functionCache = all.stream().collect(Collectors.toMap(Function::getFuncId, java.util.function.Function.identity()));
        long end = System.currentTimeMillis();
        log.info("FunctionCacheJob size:{}, 耗时：{}ms",functionCache.size(), end-start);
    }


    public static Function getFunctionByFuncId(Long funcId){
        return functionCache.get(funcId);
    }

    public static List<Function> getFunctionByFuncIds(List<Long> funcIds){
        if (CollectionUtils.isEmpty(funcIds)){
            return Collections.EMPTY_LIST;
        }
        return functionCache.values()
                .stream()
                .filter(item->funcIds.contains(item.getFuncId()))
                .collect(Collectors.toList());
    }

    public static List<Function> getFunctionByBuzType(Integer type){
        if (Objects.isNull(type)){
            return Collections.EMPTY_LIST;
        }
        return functionCache.values()
                .stream()
                .filter(item->type.equals(item.getBuzType()))
                .collect(Collectors.toList());
    }

}
