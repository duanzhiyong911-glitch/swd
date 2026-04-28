package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.EnterpriseEnum;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.sync.enterprise.mapper.EnterpriseJoinMapper;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.entity.pojo.SaleArchiveVo;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.SaleArchiveDao;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.SaleArchiveService;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collector;
import java.util.stream.Collectors;


/**
 *
 *
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Slf4j
@Service("saleArchiveService")
public class SaleArchiveServiceImpl implements SaleArchiveService {

    @Autowired
    private SaleArchiveDao saleArchiveDao;
    @Autowired
    private EnterpriseJoinMapper enterpriseJoinMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private ThreadPoolTaskExecutor rankAsyncExecutor;
    @Autowired
    @Qualifier("customerStatisticsThreadPool")
    private ThreadPoolTaskExecutor customerStatisticsThreadPool;
    @Autowired
    private RedisService redisService;

    @Override
    public List<SaleArchive> getRank(Integer rank, String startTime, String endTime) {
        Map<String, Object> map = new HashMap<>();
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        map.put("rank", rank);
        return saleArchiveDao.getRank(map);
    }

    @Override
    public List<SaleArchiveVo> getRankByUserIds(List<Long> entIdList, String startTime, String endTime, Integer rank) throws ExecutionException, InterruptedException {
        List<CompletableFuture<SaleArchiveVo>> futureList = new ArrayList<>();
        for (Long entId : entIdList) {
            CompletableFuture<SaleArchiveVo> completableFuture = CompletableFuture.supplyAsync(() -> {
                //统计下级组织的包含其全部下级的设备
                Integer underCount = saleArchiveDao.getGroupByEntListAndTime(entId, startTime, endTime);
                SaleArchiveVo saleArchive = new SaleArchiveVo();
                saleArchive.setObjectId(entId);
                saleArchive.setUnderCount(Objects.isNull(underCount) ? 0 : underCount);
                return saleArchive;
            }, rankAsyncExecutor);
            futureList.add(completableFuture);
        }
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

        List<SaleArchiveVo> saleArchives = new ArrayList<>();
        for (CompletableFuture<SaleArchiveVo> future : futureList) {
            SaleArchiveVo saleArchive = future.get();
            if (Objects.nonNull(saleArchive)) {
                saleArchives.add(saleArchive);
            }
        }
        // 避免空id搜索报错
        if (CollectionUtils.isEmpty(saleArchives)) {
            return saleArchives;
        }
        saleArchives.sort(Comparator.comparingInt(SaleArchiveVo::getUnderCount).reversed());
        saleArchives = saleArchives.subList(0, rank > saleArchives.size() ? saleArchives.size() : rank);
        Set<Long> entIdSet = saleArchives.stream()
                .map(SaleArchiveVo::getObjectId)
                .collect(Collectors.toSet());
        Map<Long, String> entNameMap = userService.getEntNameMap(entIdSet);
        saleArchives.forEach(saleArchive -> {
            Long objectId = saleArchive.getObjectId();
            String name = entNameMap.get(objectId);
            if (StringUtils.isNotBlank(name)) {
                saleArchive.setName(name);
            }
        });
        return saleArchives;
    }

//    @Override
    public List<SaleArchive> getOverViewByMoth(String startTme, String endTime, Boolean includeSubFlag,String parentLink,Long entId) {
        return saleArchiveDao.getOverViewByMoth(startTme, endTime, includeSubFlag?1:0, parentLink, entId);
    }

    @Override
    public List<SaleArchive> showCustomerStatisticsView(CommonBaseReq req) {
        TokenUser user = UserContextHolder.getCurrentUser().get();
        if (Objects.isNull(req.getUserId()) || Objects.isNull(req.getUserType())){
            req.setUserId(user.getUserId());
            req.setUserType(user.getUserType());
        }
        if (StringUtil.isBlank(req.getStartTime()) || StringUtil.isBlank(req.getEndTime())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        req.setUserId(user.getUserId());
        //UTC0时间转换为客户本地时间
        req.setStartTime(DateTimeUtil.converUtC0ToLoaclTime(req.getStartTime(),user.getTimeZone()));
        req.setEndTime(DateTimeUtil.converUtC0ToLoaclTime(req.getEndTime(),user.getTimeZone()));
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        Long entId = user.getEntId();
        String redisKey = RedisConstant.getHomePageCustomerStatic(entId, req.getStartTime());
        String cache = redisService.get(redisKey);
        if (org.apache.commons.lang3.StringUtils.isNotBlank(cache)) {
            return JSON.parseArray(cache, SaleArchive.class);
        }
        EnterpriseDto enterpriseDto = enterpriseService.getBaseEntById(entId);
        List<Long> entIds = enterpriseJoinMapper.queryChildren(enterpriseDto.getParentLink());
        List<CompletableFuture<List<SaleArchive>>> futures = new ArrayList<>();
        Map map = JSONObject.parseObject(JSON.toJSONString(req), HashMap.class);
        map.put("objectType", objectDto.getObjectType());
        for (List<Long> chunk : Lists.partition(entIds, 500)) {
            CompletableFuture<List<SaleArchive>> completableFuture = CompletableFuture.supplyAsync(() -> {
                map.put("objectIdList", chunk);
                return saleArchiveDao.showCustomerStatisticsView(map);
            }, customerStatisticsThreadPool);
            futures.add(completableFuture);
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        List<SaleArchive> saleArchives = futures.stream()
                .flatMap(future -> {
                    try {
                        return future.get().stream();
                    } catch (Exception e) {
                        log.error("多线程查询客户统计出错，caused by", e);
                        throw new RuntimeException(e);
                    }
                })
                .collect(Collectors.toList());

        /**前端要求，没有数据的月份，要返回月份日期，并且返回0*/
        Map<String,SaleArchive> monthData = new HashMap<>();
        List<String> monthList = DateTimeUtil.getMonthBetween(req.getStartTime(), req.getEndTime());
        if (CollectionUtils.isNotEmpty(saleArchives)) {
            for (SaleArchive saleArchive : saleArchives) {
                String createMonth = saleArchive.getCreateTime().substring(0, 7);
                if (monthData.containsKey(createMonth)){
                    SaleArchive temp = monthData.get(createMonth);
                    temp.setUserCount(temp.getUserCount() + saleArchive.getUserCount());
                    temp.setLivelyUserCount(temp.getLivelyUserCount() + saleArchive.getLivelyUserCount());
                    monthData.put(createMonth, temp);
                } else {
                    monthData.put(createMonth, saleArchive);
                }
            }
        }
        saleArchives = new ArrayList<>(monthData.values());
        for (String months : monthList) {
            if (!monthData.containsKey(months)) {
                SaleArchive saleArchive = new SaleArchive();
                saleArchive.setCreateTime(months);
                saleArchive.setUserCount(0);
                saleArchive.setLivelyUserCount(0);
                saleArchives.add(saleArchive);
            }
        }
        saleArchives.sort(Comparator.comparing(SaleArchive::getCreateTime));
        redisService.add(redisKey, JSON.toJSONString(saleArchives), 60 * 60 * 24);
        return saleArchives;
    }


    @Override
    public void deleteByTime(String beforeDate) {
        saleArchiveDao.deleteByTime(beforeDate);
        String nowTime = DateTimeUtil.getNowTime();
        Date endTimeDate = DateTimeUtil.getBeginOfMonth(nowTime);
        String endTime = DateTimeUtil.formatDate2String(endTimeDate, DateTimeUtil.YMD_FORMAT);
        Date startTimeDate = DateTimeUtil.getBeginOfMonth(beforeDate);
        String startTime = DateTimeUtil.formatDate2String(startTimeDate, DateTimeUtil.YMD_FORMAT);
        saleArchiveDao.deleteNotLatestByTime(startTime, endTime);
    }



    @Override
    public void insertBatch(List<SaleArchive> saleArchives) {
        if (saleArchives == null || saleArchives.size() == 0) {
            return;
        }
        saleArchiveDao.insertBatch(saleArchives);
    }

    @Override
    public List<SaleArchive> list(String startTime, String endTime, Boolean includeSubFlag){
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        String parentLink = null;
        String key = String.format(RedisConstant.HOME_PAGE_DEVICE_STATIC, tokenUser.getEntId(), includeSubFlag ? 1 : 0);
        String value = redisService.get(key);
        if (StringUtils.isNoneBlank(value)){
            return JSON.parseArray(value, SaleArchive.class);
        }
        if (includeSubFlag){
            EnterpriseDto baseEntById = enterpriseService.getBaseEntById(tokenUser.getEntId());
            parentLink = baseEntById.getParentLink();
        }
        List<SaleArchive> allSaleArchives = this.getOverViewByMoth(startTime, endTime, includeSubFlag, parentLink, tokenUser.getEntId());

        if (CollectionUtils.isEmpty(allSaleArchives)){
            return Collections.emptyList();
        }

        //完成createTime分组与聚合
        Map<String, SaleArchive> saleArchiveMap = allSaleArchives
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(archive -> archive.getCreateTime().substring(0, 7),
                        Collector.of(SaleArchive::new, (result, archive) -> {
                    result.setCreateTime(archive.getCreateTime().substring(0, 7));
                    sumItem(result, archive);
                }, (result, result2) -> {
                    sumItem(result, result2);
                    return result;
                })));

        /**前端要求，没有数据的月份，要返回月份日期，并且返回0*/
        List<String> monthList = DateTimeUtil.getMonthBetween(startTime, endTime);
        monthList.forEach(month -> saleArchiveMap.computeIfAbsent(month, m -> {
            SaleArchive archive = new SaleArchive();
            archive.setCreateTime(m);
            archive.setUnderCount(0);
            archive.setUnderStateCount(0);
            archive.setUnderExpiringCount(0);
            archive.setImportCount(0);
            archive.setActiveCount(0);
            archive.setRenewCount(0);
            return archive;
        }));

        List<SaleArchive> saleArchives = monthList.stream().map(saleArchiveMap::get)
		        .sorted(Comparator.comparing(SaleArchive::getCreateTime))
		        .collect(Collectors.toList());
	    redisService.setNx(key, JSON.toJSONString(saleArchives), RedisConstant.REDIS_EXPIRE_1_HOURS, TimeUnit.SECONDS);
        return saleArchives;
    }

    private static void sumItem (SaleArchive result, SaleArchive archive) {

        result.setUnderCount(getValue(result.getUnderCount()) + getValue(archive.getUnderCount()));
        result.setUnderStateCount(getValue(result.getUnderStateCount()) + getValue(archive.getUnderStateCount()));
        result.setUnderExpiringCount(getValue(result.getUnderExpiringCount()) + getValue(archive.getUnderExpiringCount()));
        result.setImportCount(getValue(result.getImportCount()) + getValue(archive.getImportCount()));
        result.setActiveCount(getValue(result.getActiveCount()) + getValue(archive.getActiveCount()));
        result.setRenewCount(getValue(result.getRenewCount()) + getValue(archive.getRenewCount()));
    }

    private static Integer getValue(Integer value) {
        return value == null ? 0 : value;
    }

    public List<Long> getEntIdChild(Long entId){
        return enterpriseService.queryChildrenByEntId(entId, true)
                .stream()
                .map(EnterpriseDto::getEntId)
                .collect(Collectors.toList());
    }

}