package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.general.RemoteLoginLogService;
import com.swd.ljdw.api.pojo.function.pack.RemoteRenewalCountForSaleArchive;
import com.swd.ljdw.api.pojo.general.RemoteLoginLogDto;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.sync.enterprise.mapper.EnterpriseJoinMapper;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.FunctionPackageService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaleArchiveService;
import com.swd.ljdw.device.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author Jaffer
 */
@Component
public class CarArchiveJobHandler {
    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private SaleArchiveService saleArchiveService;
    @Autowired
    private CarService carService;
    @Autowired
    private FunctionPackageService functionPackageService;
    @Autowired
    private RemoteLoginLogService remoteLoginLogService;
    @Autowired
    private EnterpriseJoinMapper enterpriseJoinMapper;

    /**
     * 设备日销售统计-归档任务
     */
    public void calcSaleArchiveByDay() {
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CALC_SALE_STATE, "running," + startTime);
        Date utcDate = DateTimeUtil.getUTCDate();
        Date futureDate = Date.from(utcDate.toInstant().plus(30, ChronoUnit.DAYS));
        DateTime beginOfMonth = DateUtil.beginOfMonth(utcDate);
        DateTime endOfDay = DateUtil.endOfDay(utcDate);
        List<SaleArchive> saleArchives = getSaleArchives(utcDate, futureDate, beginOfMonth, endOfDay);
        //持久化
        if (CollectionUtils.isNotEmpty(saleArchives)) {
            int insertLength = saleArchives.size();
            int i = 0;
            while (insertLength > BatchLimitConstant.MAX_COUNT_200) {
                saleArchiveService.insertBatch(saleArchives.subList(i, i + BatchLimitConstant.MAX_COUNT_200));
                i = i + BatchLimitConstant.MAX_COUNT_200;
                insertLength = insertLength - BatchLimitConstant.MAX_COUNT_200;
            }
            if (insertLength > 0) {
                saleArchiveService.insertBatch(saleArchives.subList(i, i + insertLength));
            }
        }
        redisService.add(RedisConstant.CALC_SALE_STATE, StringUtil.format("success", saleArchives.size(), startTime, DateTimeUtil.getNowTime()));
    }

    private List<SaleArchive> getSaleArchives(Date utcDate, Date futureDate, DateTime beginOfMonth, DateTime endOfDay) {
        List<SaleArchive> deviceSaleArchiveList = carService.getDeviceSaleArchiveList(DateUtil.formatDateTime(utcDate), DateUtil.formatDateTime(futureDate),
                DateUtil.formatDateTime(beginOfMonth), DateUtil.formatDateTime(endOfDay));
        Map<Long, SaleArchive> deviceSaleArchiveMap = deviceSaleArchiveList.stream()
                .collect(Collectors.toMap(SaleArchive::getObjectId, Function.identity()));

        List<RemoteUserCountForSaleArchive> remoteUserCountForSaleArchiveList = userService.getUserCountList();
        Map<Long, Integer> userCountMap = remoteUserCountForSaleArchiveList.stream()
                .collect(Collectors.toMap(RemoteUserCountForSaleArchive::getObjectId, RemoteUserCountForSaleArchive::getUserCount));

        List<RemoteRenewalCountForSaleArchive> remoteRenewalCountForSaleArchiveList = functionPackageService.getRenewalSaleArchiveList(DateUtil.formatDateTime(beginOfMonth), DateUtil.formatDateTime(endOfDay));
        Map<Long, Integer> renewalCountMap = remoteRenewalCountForSaleArchiveList.stream()
                .collect(Collectors.toMap(RemoteRenewalCountForSaleArchive::getObjectId, RemoteRenewalCountForSaleArchive::getRenewCount));

        // 获取企业对应的包含下级的活跃用户数
        Map<Long, Integer> livelyUserCount = getLivelyUserCount();

        String createTime = DateTimeUtil.getUTCNowTime(DateTimeUtil.YMD_FORMAT);
        deviceSaleArchiveMap.forEach((objectId, saleArchive) -> {
            Integer userCount = userCountMap.remove(objectId);
            saleArchive.setUserCount(Objects.isNull(userCount) ? 0 : userCount);
            Integer renewalCount = renewalCountMap.remove(objectId);
            saleArchive.setRenewCount(Objects.isNull(renewalCount) ? 0 : renewalCount);
            saleArchive.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
            saleArchive.setLivelyUserCount(livelyUserCount.getOrDefault(objectId, 0));
            saleArchive.setCreateTime(createTime);
        });

        userCountMap.forEach((objectId, userCount) -> {
            SaleArchive saleArchive = new SaleArchive();
            saleArchive.setObjectId(objectId);
            saleArchive.setUnderCount(0);
            saleArchive.setCreateTime(createTime);
            saleArchive.setUnderStateCount(0);
            saleArchive.setUnderExpiringCount(0);
            saleArchive.setUserCount(userCount);
            saleArchive.setLivelyUserCount(livelyUserCount.getOrDefault(objectId, 0));
            saleArchive.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
            saleArchive.setImportCount(0);
            saleArchive.setActiveCount(0);
            Integer renewalCount = renewalCountMap.remove(objectId);
            saleArchive.setRenewCount(Objects.isNull(renewalCount) ? 0 : renewalCount);
            deviceSaleArchiveMap.put(objectId, saleArchive);
        });

        renewalCountMap.forEach((objectId, renewalCount) -> {
            SaleArchive saleArchive = new SaleArchive();
            saleArchive.setObjectId(objectId);
            saleArchive.setUnderCount(0);
            saleArchive.setCreateTime(createTime);
            saleArchive.setUnderStateCount(0);
            saleArchive.setUnderExpiringCount(0);
            saleArchive.setUserCount(0);
            saleArchive.setLivelyUserCount(livelyUserCount.getOrDefault(objectId, 0));
            saleArchive.setObjectType(ObjectTypeEnum.ORGANIZATION.getType());
            saleArchive.setImportCount(0);
            saleArchive.setActiveCount(0);
            saleArchive.setRenewCount(renewalCount);
            deviceSaleArchiveMap.put(objectId, saleArchive);
        });

        return new ArrayList<>(deviceSaleArchiveMap.values());
    }

    private Map<Long, Integer> getLivelyUserCount() {
        JsonResult<List<RemoteLoginLogDto>> loginLogJsonResult = remoteLoginLogService.queryByLoginTime(DateTimeUtil.initDateByMonth());
        if (CollectionUtils.isEmpty(loginLogJsonResult.getData())) {
            return Collections.emptyMap();
        }
        // 记录entId出现的次数，即用户个数
        Map<Long, Long> entId2Count = loginLogJsonResult.getData().stream()
                .collect(Collectors.groupingBy(RemoteLoginLogDto::getEntId, Collectors.counting()));
        List<Long> entIds = loginLogJsonResult.getData().stream().map(RemoteLoginLogDto::getEntId).distinct().collect(Collectors.toList());
        // 查出对应的所有企业
        List<EnterpriseJoin> enterpriseJoins = Lists.partition(entIds, 1000).stream()
                .flatMap(chunk -> enterpriseJoinMapper.queryByEntIds(chunk).stream())
                .collect(Collectors.toList());
        // 计算有登录日志的企业包含下级的活跃用户次数
        Map<Long, Integer> entId2LivelyUserCount = new HashMap<>();
        for (EnterpriseJoin current : enterpriseJoins) {
            int sum = enterpriseJoins.stream()
                    .mapToInt(item -> {
                        if (!item.getParentLink().startsWith(current.getParentLink())) {
                            return 0;
                        }
                        return Math.toIntExact(entId2Count.get(item.getEntId()));
                    }).sum();
            entId2LivelyUserCount.put(current.getEntId(), sum);
        }
        return entId2LivelyUserCount;
    }
}
