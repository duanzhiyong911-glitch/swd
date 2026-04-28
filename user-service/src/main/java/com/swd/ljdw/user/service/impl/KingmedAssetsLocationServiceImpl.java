package com.swd.ljdw.user.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.config.properties.BaiduApiProperties;
import com.swd.ljdw.user.entity.openapi.BaiduReverseGeocoding;
import com.swd.ljdw.user.entity.po.AssetsAllocation;
import com.swd.ljdw.user.entity.pojo.AssetsDailyRecord;
import com.swd.ljdw.user.entity.pojo.Position;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoVo;
import com.swd.ljdw.user.mapper.core.AssetsAllocationMapper;
import com.swd.ljdw.user.mapper.core.AssetsDailyRecordMapper;
import com.swd.ljdw.user.mapper.core.AssetsInfoMapper;
import com.swd.ljdw.user.service.KingmedAssetsLocationService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.JsonHttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author LSY
 * @since 2022/8/5
 */
@Slf4j
@Service
public class KingmedAssetsLocationServiceImpl implements KingmedAssetsLocationService {

    @Autowired
    private AssetsInfoMapper assetsInfoDao;
    @Autowired
    private AssetsDailyRecordMapper assetsDailyRecordDao;
    @Autowired
    private AssetsAllocationMapper assetsAllocationDao;
    @Autowired
    private RedisService redisService;

    private static final int TIME_ZONE_SECOND_UTC8 = 28800;
    private static final int ALLOCATED = 1;
    private static final int NOT_ALLOCATED = 2;
    private static final int BATCH_SIZE = 1000;
    private static final int BATCH_FULL_INDEX = BATCH_SIZE - 1;

    @Override
    public void insertDailyRecord(List<AssetsDailyRecord> recordList) {
        log.info("需要新增{}条资产每日记录", recordList.size());
        List<AssetsDailyRecord> insertList = new ArrayList<>(1000);
        String today = DateUtil.formatDate(new Date());

        int lastIndex = recordList.size() - 1;
        for (int index = 0; index < recordList.size(); index++) {
            AssetsDailyRecord assetsDailyRecord = recordList.get(index);
            assetsDailyRecord.setAllocated(NOT_ALLOCATED);
            assetsDailyRecord.setRecordDate(today);
            assetsDailyRecord.setCreateTime(today);
            assetsDailyRecord.setUpdateTime(today);
            insertList.add(assetsDailyRecord);
            // 满一批次或遍历完就批量插入
            if (index == BATCH_FULL_INDEX || index == lastIndex) {
                assetsDailyRecordDao.insertBatch(insertList);
                insertList.clear();
                log.info("第{}条(从第0条开始)资产每日记录新增完成", index);
            }
        }
    }

    @Override
    public void processLocation(Position position) {
        String pointDtUtc0 = position.getPointDt();
        String pointDtUtc8 = DateTimeUtil.convertUtc0ToLocalTime(pointDtUtc0, TIME_ZONE_SECOND_UTC8);
        String imei = position.getImei();

        String today = DateUtil.formatDate(new Date());

        // 时间是否当天，不是当天过滤
        if (!StrUtil.equals(today, pointDtUtc8.split(" ")[0])) {
            log.info("不处理非当天金域医疗资产定位", JSON.toJSONString(position));
            return;
        }

        // 查询当天记录，数据库记录时间大于当前记录时间时不处理
        AssetsDailyRecord record = assetsDailyRecordDao.getRecord(imei, today);
        boolean skipProcess = Optional.ofNullable(record)
                .map(AssetsDailyRecord::getUpdateTime)
                .filter(updateTime -> LocalDateTimeUtil.parse(updateTime, DatePattern.NORM_DATETIME_FORMATTER)
                        .isAfter(LocalDateTimeUtil.parse(pointDtUtc8, DatePattern.NORM_DATETIME_FORMATTER)))
                .isPresent();
        if (skipProcess) {
            log.info("不处理补传金域医疗资产定位", JSON.toJSONString(position));
            return;
        }

        // 调用接口获取省市区
        Map<String, String> param = new HashMap<>();
        param.put("ak", BaiduApiProperties.KEY);
        param.put("output", "json");
        param.put("coordtype", "wgs84ll");
        param.put("location", position.getLat() + "," + position.getLon());
        BaiduReverseGeocoding baiduReverseGeocoding = JsonHttpClientUtil.getJson(BaiduApiProperties.URL, param, BaiduReverseGeocoding.class);
        BaiduReverseGeocoding.ResultDTO.AddressComponentDTO addressComponentDTO = Optional.ofNullable(baiduReverseGeocoding)
                .map(BaiduReverseGeocoding::getResult)
                .map(BaiduReverseGeocoding.ResultDTO::getAddressComponent)
                .orElse(null);
        if (Objects.isNull(addressComponentDTO)) {
            log.warn("{}调用百度接口获取省市区失败", imei);
            return;
        }

        boolean inserted = true;
        if (Objects.isNull(record)) {
            inserted = false;
            record = new AssetsDailyRecord();
            record.setImei(position.getImei());
            record.setRecordDate(today);
            record.setCreateTime(pointDtUtc8);
        }
        record.setProvince(addressComponentDTO.getProvince());
        record.setCity(addressComponentDTO.getCity());
        record.setDistrict(addressComponentDTO.getDistrict());
        record.setUpdateTime(pointDtUtc8);

        if (Objects.isNull(record.getAllocated()) || record.getAllocated() != ALLOCATED) {
            AssetsDailyRecord yesterdayRecord = assetsDailyRecordDao.getRecord(imei, DateUtil.formatDate(DateUtil.offsetDay(new Date(), -1)));
            boolean allocated = Optional.ofNullable(yesterdayRecord)
                    .map(AssetsDailyRecord::getProvince)
                    .filter((province) -> !StrUtil.equals(province, addressComponentDTO.getProvince()))
                    .isPresent();
            record.setAllocated(allocated ? ALLOCATED : NOT_ALLOCATED);

            // 开始进行调拨记录生成相关逻辑
            processAllocation(position, pointDtUtc8, today, allocated ? yesterdayRecord.getProvince() : addressComponentDTO.getProvince(), allocated);
        }

        // 更新或插入
        if (inserted) {
            assetsDailyRecordDao.update(record);
        } else {
            // 按当前业务不会有并发，不存在前面查询没有记录，此处插入时有记录的情况
            // 一般情况不会走这个分支，定时任务每天会插入一条数据，除非是第一次上定位的资产才会走此分支
            assetsDailyRecordDao.insert(record);
        }
    }

    private void processAllocation(Position position, String pointDtUtc8, String today, String province, boolean allocated) {
        String imei = position.getImei();
        String kingmedSceneKey = RedisConstant.getKingmedSceneKey(imei);
        Map<String, String> kingmedSceneMap = redisService.multiGet(kingmedSceneKey, Arrays.asList(RedisConstant.SCENE_KINGMED_FROM_DATE, RedisConstant.SCENE_KINGMED_FROM_PROVINCE));
        boolean hasFromDateCache = Objects.nonNull(kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_DATE));
        if (allocated && !hasFromDateCache) {
            String startDate = DateUtil.formatDate(DateUtil.offsetDay(new Date(), -3));
            String endDate = DateUtil.formatDate(DateUtil.offsetDay(new Date(), -1));
            boolean inSameProvince = isInSameProvince(imei, startDate, endDate, 3);
            if (inSameProvince) {
                HashMap<String, String> fieldValueMap = new HashMap<>(2);
                fieldValueMap.put(RedisConstant.SCENE_KINGMED_FROM_DATE, today);
                fieldValueMap.put(RedisConstant.SCENE_KINGMED_FROM_PROVINCE, province);
                redisService.setAll(kingmedSceneKey, fieldValueMap);
                log.info("{}调出{}", imei, province);
            }
        } else if (!allocated && hasFromDateCache) {
            // 今天已确认没调拨且未更新数据库数据，只需校验前两天
            String startDate = DateUtil.formatDate(DateUtil.offsetDay(new Date(), -2));
            String endDate = DateUtil.formatDate(DateUtil.offsetDay(new Date(), -1));
            boolean inSameProvince = isInSameProvince(imei, startDate, endDate, 2);
            if (inSameProvince) {
                redisService.hdel(kingmedSceneKey, Arrays.asList(RedisConstant.SCENE_KINGMED_FROM_DATE, RedisConstant.SCENE_KINGMED_FROM_PROVINCE));

                if (StrUtil.equals(province, kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_PROVINCE))) {
                    log.warn("{}调出[{} ~ {}]调入[{} ~ {}]省份相同，不生成调拨记录，可能是漂移数据", imei,
                            kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_DATE), kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_PROVINCE),
                            today, province);
                    return;
                }

                AssetsInfoVo assetsInfo = assetsInfoDao.getAssetsInfo(imei);
                AssetsAllocation assetsAllocation = new AssetsAllocation();
                assetsAllocation.setImei(imei);
                assetsAllocation.setFromProvince(kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_PROVINCE));
                assetsAllocation.setFromDate(kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_DATE));
                assetsAllocation.setToProvince(province);
                assetsAllocation.setToDate(today);
                assetsAllocation.setAssetsType(assetsInfo.getAssetsType());
                assetsAllocation.setProprietary(assetsInfo.getProprietary());
                assetsAllocation.setDepartment(assetsInfo.getDepartment());
                assetsAllocation.setCreateTime(pointDtUtc8);
                assetsAllocation.setUpdateTime(pointDtUtc8);
                assetsAllocationDao.insert(assetsAllocation);
                log.info("{}从{}调拨到{}", imei, kingmedSceneMap.get(RedisConstant.SCENE_KINGMED_FROM_PROVINCE), province);
            }
        }
    }

    private boolean isInSameProvince(String imei, String startDate, String endDate, int count) {
        int notAllocatedCount = assetsDailyRecordDao.getNotAllocatedCount(imei, startDate, endDate);
        return notAllocatedCount == count;
    }

}
