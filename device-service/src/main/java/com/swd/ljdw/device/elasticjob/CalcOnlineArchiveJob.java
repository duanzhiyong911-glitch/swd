package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.po.OnlineArchive;
import com.swd.ljdw.device.entity.po.OnlineArchiveNoSub;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 每天的下午四点十分执行
 * @Description 设备日在线统计-归档任务
 * @Author ZCone
 * @Since 2023/8/7 19:55
 */
@Slf4j
@Component
@CustomJob(cron = "0 10 16 * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class CalcOnlineArchiveJob extends BaseSimpleJob {

    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private OnlineArchiveService onlineArchiveService;
//    @Autowired
//    private SaleArchiveService saleArchiveService;
    @Autowired
    private CarService carService;
    @Autowired
    private LastPositionService lastPositionService;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        calcOnlineArchiveByDay();
        long end = System.currentTimeMillis();
        log.info("设备日在线统计-归档任务！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 设备日在线统计-归档任务
     * */
    private void calcOnlineArchiveByDay() {
        String startTime = DateTimeUtil.getNowTime();
        // 先删除一年半以前的数据
        monitorThreadPool.execute(this::deleteOneYearAgoData);
        redisService.add(RedisConstant.CALC_ONLINE_STATE, "running," + startTime);
        List<Long> entIdList = userService.getAllObjectId(ObjectTypeEnum.ORGANIZATION.getType());
        Map<Long /**组织ID**/, Integer /**在线个数，包含下级**/> entIdCountSubMap = entIdList.stream().collect(Collectors.toMap(entId -> entId, value -> 0, (oldVal, newVal) -> newVal));
        Map<Long /**组织ID**/, Integer /**在线个数，不包含下级**/> entIdCountMap = entIdList.stream().collect(Collectors.toMap(entId -> entId, value -> 0, (oldVal, newVal) -> newVal));
        // 获取所有在线的Imei
        List<String> onlinePage = lastPositionService.getOnlinePage();
        if (CollUtil.isEmpty(onlinePage)) {
            return;
        }
        log.info("tLastPos设备在线数：" + onlinePage.size());
        // 内存统计次数
        calcOnlineCount(entIdCountSubMap, onlinePage, entIdCountMap);
        // 统计次数入库
        handleOnlineArchiveSub(entIdCountSubMap);
        handleOnlineArchive(entIdCountMap);
        redisService.add(RedisConstant.CALC_ONLINE_STATE, CharSequenceUtil.format("success", startTime, DateTimeUtil.getNowTime()));
    }

    /**
     * 异步先删除一年半以前的数据
     */
    private void deleteOneYearAgoData() {
        Date date = DateTimeUtil.addMonth(new Date(), -12);
        String entTime = DateTimeUtil.formatDate2String(date, DateTimeUtil.YMD_FORMAT);
        onlineArchiveService.deleteByTime(entTime);
        onlineArchiveService.deleteByTimeNoSub(entTime);
    }

    private void calcOnlineCount(Map<Long /**组织ID**/, Integer /**在线个数**/> entIdCountSubMap, List<String> onlineImeiList, Map<Long /**组织ID**/, Integer /**在线个数**/> entIdCountMap) {
        List<List<String>> imeiLists = ListUtil.partition(onlineImeiList, BatchLimitConstant.MAX_COUNT_500);
        for (List<String> imeiList : imeiLists) {
            List<CarDto> carDtoList = carService.getByImeiListActive(imeiList);
            if (CollUtil.isEmpty(carDtoList)) {
                continue;
            }
            for (CarDto carDto : carDtoList) {
                // 统计组织在线数（不包含下级）
                entIdCountMap.put(carDto.getEntId(), entIdCountMap.getOrDefault(carDto.getEntId(), 0) + 1);
                EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(carDto.getEntId());
                String parentLink = enterpriseDto.getParentLink();
                if (StringUtils.isBlank(parentLink)) {
                    continue;
                }
                String[] split = parentLink.split("\\.");
                List<Long> parentIds = Arrays.stream(split).filter(StringUtils::isNotBlank).map(Long::valueOf).collect(Collectors.toList());
                // 统计组织在线数（包含下级）
                for (Long parentId : parentIds) {
                    entIdCountSubMap.put(parentId, entIdCountSubMap.getOrDefault(parentId, 0) + 1);
                }
            }

        }
    }

    private void handleOnlineArchiveSub(Map<Long, Integer> entIdCountMap) {
        String createTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.YMD_FORMAT);
        List<OnlineArchive> onlineArchives = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : entIdCountMap.entrySet()) {
            OnlineArchive onlineArchive = new OnlineArchive(null, entry.getKey(), entry.getValue(), createTime, ObjectTypeEnum.ORGANIZATION.getType());
            // 在线数量为0的不入库
            if (Objects.isNull(onlineArchive.getOnlineCount())||onlineArchive.getOnlineCount() <= 0){
                continue;
            }
            onlineArchives.add(onlineArchive);
        }
        List<List<OnlineArchive>> lists = ListUtil.partition(onlineArchives, BatchLimitConstant.MAX_COUNT_1000);
        for (List<OnlineArchive> sub : lists) {
            onlineArchiveService.insertBatch(sub);
        }
    }

    private void handleOnlineArchive(Map<Long, Integer> entIdCountMap) {
        String createTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.YMD_FORMAT);
        List<OnlineArchiveNoSub> onlineArchives = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : entIdCountMap.entrySet()) {
            OnlineArchiveNoSub onlineArchive = new OnlineArchiveNoSub(null, entry.getKey(), entry.getValue(), createTime, ObjectTypeEnum.ORGANIZATION.getType());
            // 在线数量为0的不入库
            if (Objects.isNull(onlineArchive.getOnlineCount())||onlineArchive.getOnlineCount() <= 0){
                continue;
            }
            onlineArchives.add(onlineArchive);
        }
        List<List<OnlineArchiveNoSub>> lists = ListUtil.partition(onlineArchives, BatchLimitConstant.MAX_COUNT_1000);
        for (List<OnlineArchiveNoSub> sub : lists) {
            onlineArchiveService.insertBatchNoSub(sub);
        }
    }

}
