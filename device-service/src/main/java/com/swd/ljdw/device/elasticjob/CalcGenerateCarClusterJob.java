package com.swd.ljdw.device.elasticjob;

import cn.hutool.core.text.CharSequenceUtil;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.mid.ObjectDto;
import com.swd.ljdw.device.entity.pojo.CarCluster;
import com.swd.ljdw.device.entity.pojo.LatLng;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import com.swd.ljdw.device.util.cluster.ClusterOverlay;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description 车辆点聚合
 * @Author ZCone
 * @Since 2023/8/7 20:26
 */
@Slf4j
@Component
@CustomJob(cron = "0 0 2 ? * SUN", jobStrategy = JobStrategy.SIMPLE)
//@CustomJob(cron = "0 0/5 * * * ?", jobStrategy = JobStrategy.SIMPLE)
public class CalcGenerateCarClusterJob extends BaseSimpleJob {

    @Autowired
    private RedisService redisService;
    @Autowired
    private UserService userService;
    @Autowired
    private LastPositionService lastPositionService;
    @Autowired
    private CarUtilService carUtilService;
    @Autowired
    private CarClusterService carClusterService;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        generateCarCluster();
        long end = System.currentTimeMillis();
        // TODO 优化，循环调用可以优化为批量查询  耗时：2015ms
        log.info("CalcGenerateCarClusterJob 车辆点聚合定时任务！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 点聚合
     */
    public void generateCarCluster() {
        String startTime = DateTimeUtil.getNowTime();
        redisService.add(RedisConstant.CALC_CAR_CLUSTER, "running," + startTime);
        List<ObjectDto> entList = userService.getAllObjectDto(ObjectTypeEnum.ORGANIZATION.getType());
        for (ObjectDto ent : entList) {
            List<LatLng> lasPosByUser = lastPositionService.getLasPosByUser(ent.getObjectId(), ObjectTypeEnum.ORGANIZATION.getType());
            handleCarCluster(lasPosByUser, ent.getObjectId(), ObjectTypeEnum.ORGANIZATION.getType());
        }
        redisService.add(RedisConstant.CALC_CAR_CLUSTER, CharSequenceUtil.format("success", entList.size(), startTime, DateTimeUtil.getNowTime()));

    }

    /**
     * 处理点聚合
     * @param latLngs
     */
    public void handleCarCluster(List<LatLng> latLngs, Long objectId, Integer objectType) {
        if (CollectionUtils.isEmpty(latLngs)) {
            return;
        }
        //哈希id
        List<String> hashIds = new ArrayList<>();
        for (LatLng carId : latLngs) {
            //查询所在网关队列名称
            String imei = carUtilService.getImeiByCarId(carId.getCarId());
            if (imei != null) {
                hashIds.add(RedisUtil.getTerHashId(imei));
            }
        }
        List<String> fieldList = new ArrayList<>();
        fieldList.add(RedisConstant.REDIS_TER_ONLINE);
        Map<String, Map<String, String>> result = new HashMap<>();
        int batchSize = 100;
        int totalSize = hashIds.size();
        int batch = (int) Math.ceil(totalSize * 1D / batchSize);
        for (int i = 0; i < batch; i++) {
            int startIndex = i * batchSize;
            int endIndex = (i + 1) * batchSize;
            if (endIndex > (totalSize - 1)) {
                endIndex = totalSize - 1;
            }
            result.putAll(redisService.getByHashIdsSlave(hashIds.subList(startIndex, endIndex + 1), fieldList));
        }
        for (LatLng latLng : latLngs) {
            latLng.setOnline(0);
            String imei = carUtilService.getImeiByCarId(latLng.getCarId());
            Map<String, String> dataMap = result.get(RedisUtil.getTerHashId(imei));
            if (dataMap == null) {
                log.warn("redis无车辆信息数据carId=" + latLng);
                continue;
            }
            String onlineString = dataMap.get(RedisConstant.REDIS_TER_ONLINE);
            if (StringUtil.isNotBlank(onlineString)) {
                latLng.setOnline(Integer.valueOf(onlineString));
            }
        }
        //---------
        List<CarCluster> carClusters = ClusterOverlay.getClusters(latLngs, objectId, objectType);
        carClusterService.coverCluster(objectId, objectType, carClusters);
    }

}
