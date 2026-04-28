package com.swd.ljdw.device.schedule;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.mapper.core.MachineTypeDao;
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
 *
 * @author liduchang
 * @since 2023/8/29
 */
@Slf4j
@Component
public class MachineTypeCacheJob {

    private static Map<Integer, MachineType> machineTypeCache = Maps.newConcurrentMap();

    @Autowired
    private MachineTypeDao machineTypeDao;

    @PostConstruct
    public void initMachineTypeCache(){
        setMachineTypeCache();
    }

    @Scheduled(cron = "0 0/10 * * * ?")
    public void execute() {
        setMachineTypeCache();
    }

    private void setMachineTypeCache(){
        long start = System.currentTimeMillis();
        List<MachineType> all = machineTypeDao.getAll();
        if (CollectionUtils.isEmpty(all)){
            machineTypeCache = Maps.newHashMap();
            return;
        }
        machineTypeCache = all.stream().collect(Collectors.toMap(MachineType::getMachineTypeId, Function.identity()));
        long end = System.currentTimeMillis();
        log.info("LanguageTransCacheJob！size:{}, 耗时：{}ms",machineTypeCache.size(), end-start);
    }


    public static MachineType getMachineTypeCacheById(Integer id){
        return machineTypeCache.get(id);
    }

    public static void addMachineTypeCache(Integer id, MachineType machineType){
        machineTypeCache.put(id, machineType);
    }

    public static List<MachineType> getAll(){
        return machineTypeCache
                .values()
                .stream()
                .collect(Collectors.toList());
    }

    public static List<MachineType> getMachineTypeCacheByIds(List<Integer> ids){
        if (CollectionUtils.isEmpty(ids)){
            return Collections.EMPTY_LIST;
        }
        List<MachineType> reult =Lists.newArrayList();
        for (Integer id : ids) {
            if (machineTypeCache.containsKey(id)){
                reult.add(machineTypeCache.get(id));
            }
        }
        return reult;
    }

}
