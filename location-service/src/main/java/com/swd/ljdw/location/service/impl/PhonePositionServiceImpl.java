package com.swd.ljdw.location.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.swd.ljdw.commons.constant.PointTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.PhonePositionStatus;
import com.swd.ljdw.location.consumer.service.EhcacheService;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.service.PhonePositionService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.phone.PositionBehaviour;
import com.swd.ljdw.location.service.phone.PositionBehaviourFactory;
import com.swd.ljdw.location.util.DistanceUtils;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.sharding.utils.PosShardingUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author yanzu
 * @description 手机定位服务
 * @create 2023-06-19 14:17
 **/
@Slf4j
@Service
public class PhonePositionServiceImpl implements PhonePositionService {

    @Autowired
    private RedisService redisService;

    @Autowired
    private EhcacheService ehcacheService;


    @Override
    public void handlePosition(PhonePosition phonePosition) {
        String imei = phonePosition.getImei();
        if (StrUtil.isBlank(imei)) {
            log.error("imei为空，数据{}", phonePosition);
            return;
        }
        boolean hasLock = false;
        try {
            //同imei产生并发，数据加入缓存处理流程结束，不再占用该线程
            hasLock = ehcacheService.getLock(imei);
            if (!hasLock) {
                ehcacheService.addPhonePositionCache(imei, phonePosition);
                log.info("设备imei={},并发数据={}", imei, phonePosition);
                return;
            }
            positionHandleProcess(phonePosition);
            //无限循环处理缓存数据，缓存清空后break结束
            while (true) {
                List<PhonePosition> positions = ehcacheService.getAllPhonePositionCache(imei);
                if (null == positions || positions.size() == 0) {
                    break;
                }
                log.info("处理并发缓存数据，数据量={}", positions.size());
                for (PhonePosition pos : positions) {
                    positionHandleProcess(pos);
                }
            }
        }catch (Exception e){
            log.error("positionHandle异常={}", e);
        }finally {
            if (hasLock) {
                try {
                    //释放并发锁
                    // redisService.releaseLock(RedisConstant.REDIS_TER_LOCK+imei);
                    ehcacheService.releaseLock(imei);
                } catch (Exception e1) {
                    log.error("positionHandle释放锁异常={}", e1);
                }
            }
        }
    }

    private void positionHandleProcess(PhonePosition phonePosition) {
        String imei = phonePosition.getImei();
        Set<String> set = redisService.getAllByScores(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + imei);
        List<PhonePosition> validPoints = saveExpirePoint(set,phonePosition);
        //未定位数据
        Boolean flag = filterErrorPosition(phonePosition);
        if (flag){
            return;
        }
        if (CollUtil.isEmpty(validPoints)){
            initData(phonePosition);
            String ter = RedisConstant.getTerHashId(imei);
            //设置定位状态
            String status = redisService.get(ter, RedisConstant.REDIS_TER_RUN);
            phonePosition.setStatus(PhonePositionStatus.MOTIONLESS_TO_SPORTS);
            inputStatusChangeCache(phonePosition);
            log.info("设备{} 没有可用的判断数据，复用原先的状态{}。。。。。。。。。。。。。",phonePosition.getImei(),"0".equals(status)? "静止":"运动");
        }else {
            PositionBehaviour behaviour = PositionBehaviourFactory.getBehaviour(phonePosition, validPoints);
            behaviour.changeStatus(phonePosition, validPoints);
            updateLastPosition(phonePosition);
        }
    }

    private Boolean filterErrorPosition(PhonePosition position) {
        Double lat = position.getLat() == null ? 0D : position.getLat();
        Double lon = position.getLon() == null ? 0D : position.getLon();
        if (lat.compareTo(0D) == 0 || lon.compareTo(0D) == 0){
            //更新电量和步数
            String ter = RedisConstant.getTerHashId(position.getImei());
            String lastPos = redisService.get(ter, RedisConstant.REDIS_TER_LAST_POS);
            PhonePosition oldPosition = JSONUtil.toBean(lastPos, PhonePosition.class);
            oldPosition.setStepNumber(position.getStepNumber());
            oldPosition.setElectricQuantity(position.getElectricQuantity());
            PhonePosition newPosition = buildLastPosition(oldPosition);
            redisService.set(ter,RedisConstant.REDIS_TER_LAST_POS,JSONUtil.toJsonStr(newPosition));
            redisService.set(ter,RedisConstant.PHONE_POSITION_STEP_NUMBER,position.getStepNumber() == null? "0" : position.getStepNumber());
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private void updateLastPosition(PhonePosition phonePosition) {
        String ter = RedisConstant.getTerHashId(phonePosition.getImei());
        HashMap<String, String> map = new HashMap<>();
        long current = DateUtil.current();
        PhonePosition position = buildLastPosition(phonePosition);
        map.put(RedisConstant.REDIS_TER_LAST_POS,JSONUtil.toJsonStr(position));
        map.put(RedisConstant.REDIS_TER_LAST_PKGDT,String.valueOf(current));
        map.put(RedisConstant.PHONE_POSITION_STEP_NUMBER,phonePosition.getStepNumber() == null ? "0" : phonePosition.getStepNumber());
        map.put(RedisConstant.REDIS_TER_ONLINE,PhonePositionStatus.ONLINE);
        redisService.setAll(ter,map);
        long offlineTime = DateUtil.current() + 5 * 60 * 1000;
        //更新离线时间
        redisService.zadd(RedisConstant.PHONE_OFFLINE_ZSET,phonePosition.getImei(),offlineTime);
    }

    private PhonePosition buildLastPosition(PhonePosition phonePosition) {
        HashMap<String, String> hashMap = new HashMap<>();
        if (Objects.nonNull(phonePosition.getSignalStrength())){
            hashMap.put("signalStrength",String.valueOf(phonePosition.getSignalStrength()));
        }
        if (Objects.nonNull(phonePosition.getStepNumber())){
            hashMap.put("stepNumber",String.valueOf(phonePosition.getStepNumber()));
        }
        if (Objects.nonNull(phonePosition.getToken())){
            hashMap.put("token",String.valueOf(phonePosition.getToken()));
        }
        if (Objects.nonNull(phonePosition.getStatus())){
            hashMap.put("phoneStatus",String.valueOf(phonePosition.getStatus()));
        }
        if (Objects.nonNull(phonePosition.getElectricQuantity())){
            hashMap.put("power",String.valueOf(phonePosition.getElectricQuantity()));
        }
        String exData = StringUtil.exDataMap2String(hashMap);
        phonePosition.setExData(exData);
        return phonePosition;
    }

    @Override
    public List<Double> getDistanceList(PhonePosition phonePosition, List<PhonePosition> hisPosition){
        List<Double> distanceList = new ArrayList<>(hisPosition.size());
        for (PhonePosition position : hisPosition) {
            Double distance = DistanceUtils.calculateDistance(phonePosition, position);
            distanceList.add(distance);
        }
        return distanceList;
    }

    private List<PhonePosition> saveExpirePoint(Set<String> set, PhonePosition phonePosition) {
        String imei = phonePosition.getImei();
        List<PhonePosition> validPoint = new ArrayList<>();
        Iterator<String> iterator = set.iterator();
        while (iterator.hasNext()){
            String str = iterator.next();
            PhonePosition hisPosition = JSONUtil.toBean(str, PhonePosition.class);
            Long minute = calculateTimeSpan(hisPosition.getPointDt(), phonePosition.getPointDt());
            if (minute >= 5){
                //放到入库缓存
                String result = rectifyStatus(hisPosition);
                redisService.andToList(RedisConstant.PHONE_POSITION_SAVE_DATA , result);
                //移除状态变更缓存
                redisService.zrem(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + imei,str);
            }else {
                validPoint.add(hisPosition);
            }
        }
        return validPoint;
    }

    @Override
    public String rectifyStatus(PhonePosition hisPosition) {
        if (PhonePositionStatus.MOTIONLESS_TO_SPORTS.equals(hisPosition.getStatus())){
            hisPosition.setStatus(PhonePositionStatus.MOTIONLESS);
        }else if (PhonePositionStatus.SPORTS_TO_MOTIONLESS.equals(hisPosition.getStatus())){
            hisPosition.setStatus(PhonePositionStatus.SPORTS);
        }
        return JSONUtil.toJsonStr(hisPosition);
    }
    @Override
    public Long calculateTimeSpan(String pointDt, String pointDt1) {
        DateTime time1 = DateUtil.date(Long.parseLong(pointDt));
        DateTime time2 = DateUtil.date(Long.parseLong(pointDt1));
        return DateUtil.between(time1, time2, DateUnit.MINUTE,true);
    }

    private Boolean judgeErrorPoint(PhonePosition phonePosition) {
        if ((PointTypeConstant.POINT_TYPE_IOS.compareTo(phonePosition.getPointType()) == 0 && phonePosition.getSignalStrength().compareTo(60D) == 1)
        ||(PointTypeConstant.POINT_TYPE_ANDROID.compareTo(phonePosition.getPointType()) == 0 && phonePosition.getSignalStrength().compareTo(2D) == 1)){
            log.info("信号弱，判定为漂移点，定位信息为：{}",phonePosition);
            //放到入库缓存
            String positionStatus = redisService.get(RedisConstant.getTerHashId(phonePosition.getImei()), RedisConstant.REDIS_TER_RUN);
            phonePosition.setStatus(positionStatus);
            redisService.andToList(RedisConstant.PHONE_POSITION_SAVE_DATA , JSONUtil.toJsonStr(phonePosition));
            return true;
        }
        return false;
    }


    private Double calculateDistance(PhonePosition phonePosition, PhonePosition lastPosition) {
        return DistanceUtils.getDistance(phonePosition.getLon(), phonePosition.getLat(), lastPosition.getLon(), lastPosition.getLat());
    }

    private void initData(PhonePosition phonePosition) {
        String ter = RedisConstant.getTerHashId(phonePosition.getImei());
        String activeTime = redisService.getByField(ter, RedisConstant.REDIS_TER_ACTIVE_TIME);
        if (StrUtil.isNotEmpty(activeTime)){
            return;
        }
        HashMap<String, String> map = new HashMap<>();
        String now = DateUtil.now();
        String current = String.valueOf(DateUtil.current());
        map.put(RedisConstant.REDIS_TER_ACTIVE_TIME,now);
        map.put(RedisConstant.REDIS_TER_RUN, PhonePositionStatus.MOTIONLESS);
        map.put(RedisConstant.REDIS_TER_ONLINE,PhonePositionStatus.ONLINE);
        map.put(RedisConstant.REDIS_TER_LAST_POS,JSONUtil.toJsonStr(phonePosition));
        map.put(RedisConstant.REDIS_TER_LAST_PKGDT,current);
        map.put(RedisConstant.REDIS_TER_STOP,current);
        map.put(RedisConstant.PHONE_POSITION_STEP_NUMBER,phonePosition.getStepNumber() == null ? "0" : phonePosition.getStepNumber());
        redisService.setAll(ter,map);
    }

    @Override
    public void inputStatusChangeCache(PhonePosition phonePosition) {
        String pointDt = phonePosition.getPointDt();
        String json = JSONUtil.toJsonStr(phonePosition);
        redisService.zadd(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + phonePosition.getImei(),
                json,Long.parseLong(pointDt));
    }

    @Override
    public void batchInputStatusChangeCache(List<PhonePosition> list, String status) {
        Set<ZSetOperations.TypedTuple<String>> tuples = new HashSet<>();
        for (PhonePosition position : list) {
            position.setStatus(status);
            String pointDt = position.getPointDt();
            Double timestamp = Double.parseDouble(pointDt);
            String json = JSONUtil.toJsonStr(position);
            ZSetOperations.TypedTuple<String> typedTuple = new DefaultTypedTuple<>(json,timestamp);
            tuples.add(typedTuple);
        }
        redisService.zAddAll(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + list.get(0).getImei(),tuples);
    }

    @Override
    public void batchRemoveStatusChangeCache(List<PhonePosition> list) {
        String[] array = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            String s = JSONUtil.toJsonStr(list.get(i));
            array[i] = s;
        }
        redisService.zremArray(RedisConstant.PHONE_POSITION_STATUS_CHANGE_ZSET + list.get(0).getImei(),array);
    }

    public static void main(String[] args) {
        // develop 测试，internal 国内 ，abroad 国外，
        String env ="develop";
        String realTableAndDbByImei = PosShardingUtil.getRealTableAndDbByImei("868773051586819",env);
        System.out.println(realTableAndDbByImei);
        String utcNowTime = DateTimeUtil.getUTCNowTime(1688458447999L);
        System.out.println(utcNowTime);
        System.out.println(30/2.5);
    }


}
