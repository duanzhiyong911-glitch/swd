package com.swd.ljdw.function.pack.elasticjob;

import cn.hutool.core.lang.Snowflake;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.constant.FunctionIdConstant;
import com.swd.ljdw.function.pack.entity.dto.mid.Device;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Position;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientExpirePosition;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import com.swd.ljdw.function.pack.service.*;
import com.swd.ljdw.function.pack.service.feign.ClientExpirePositionService;
import com.swd.ljdw.function.pack.service.feign.ClientUserRelateService;
import com.swd.ljdw.function.pack.service.feign.DeviceService;
import com.swd.ljdw.function.pack.util.RedisUtil;
import com.swd.ljdw.function.pack.util.RedissonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

//2025年2月6日15:25:23，C端定时任务，停掉
//@Component
//@Slf4j
//@CustomJob(cron = "0 0 1 * * ?",
//        jobStrategy = JobStrategy.SIMPLE)
//public class ExpiredPackageJob extends BaseSimpleJob {
//
//    @Autowired
//    ClientPackageService clientPackageService;
//    @Autowired
//    ClientPackageAgentConfigService clientPackageAgentConfigService;
//    @Autowired
//    private ClientExpirePositionService clientExpirePositionService;
//    @Autowired
//    private CarFunctionService carFunctionService;
//    @Autowired
//    private RedisService redisService;
//    @Autowired
//    private ClientUserRelateService clientUserRelateService;
//    @Autowired
//    private DeviceService deviceService;
//    @Autowired
//    private RedissonUtils redissonUtils;
//    @Autowired
//    private FunctionServerTimeService functionServerTimeService;
//
//    @Override
//    protected void doExecute(ShardingContext shardingContext) {
//        long start = System.currentTimeMillis();
//        packageStatusJob();
//        long end = System.currentTimeMillis();
//        log.info("套餐状态扫描！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
//    }
//
//    private void packageStatusJob() {
//        log.info("套餐状态扫描开始==================");
//        Date nowDate = DateTimeUtil.getUTCDate();
//        LambdaQueryWrapper<ClientPackage> wrapper = Wrappers.lambdaQuery(ClientPackage.class);
//        wrapper.select(ClientPackage::getPackId)
//                .lt(ClientPackage::getEndTime,nowDate)
//                .or()
//                .gt(ClientPackage::getStartTime,nowDate);
//        List<ClientPackage> list = clientPackageService.list(wrapper);
//        list.forEach(item->{
//            LambdaUpdateWrapper<ClientPackageAgentConfig> updateWrapper = Wrappers.lambdaUpdate(ClientPackageAgentConfig.class);
//            updateWrapper.eq(ClientPackageAgentConfig::getOnSale,1);
//            updateWrapper.eq(ClientPackageAgentConfig::getPackId,item.getPackId());
//
//            ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
//            clientPackageAgentConfig.setOnSale(0);
//            clientPackageAgentConfigService.update(clientPackageAgentConfig,updateWrapper);
//            log.info("修改失效套餐：{} 上架状态为下架", item.getPackId());
//        });
//        log.info("套餐状态扫描结束==================");
//    }
//
//    /**
//     * 好友关联服务过期记录好友的最新定位信息
//     * 1.当前登录用户与好友绑定关系（当前用户主动绑定）的位置信息
//     * 2.当前登录用户好友与当前登录用户绑定关系（好友是被绑定状态）的最后的位置信息
//     * todo 优化(这里后续用户量上来后将会产生大对象)
//     */
//    @Scheduled(cron ="${scheduled.friendConnectionPackageExpire}")
//    @Transactional(rollbackFor = Exception.class)
//    public void friendConnectionPackageExpire() {
//        log.info(">>>>>>>好友关联服务有效期检查定时任务<<<<<<<<<<<");
//        Boolean lock = redissonUtils.tryLockWithoutDog(RedisConstant.FRIEND_CONNECTION_PACKAGE_EXPIRE_LOCK, 120);
//        try {
////            Boolean lock = redisLockUtils.getLock();
//            if(Boolean.TRUE.equals(lock)){
//                long begin = System.currentTimeMillis();
//                //查询有效的关系
//                List<ClientUserRelate> deviceId = clientUserRelateService.getEffectiveRelate();
//                //设备id->用户id(key->value)
//                Map<Long, Long> deviceIdToUserId = deviceId.stream().collect(Collectors.toMap(ClientUserRelate::getDeviceId, ClientUserRelate::getUserId));
//                //在服务有效期内的设备
//                List<Long> effectiveDeviceList = functionServerTimeService.selectEffectiveDevice(deviceIdToUserId.keySet(), FunctionIdConstant.phone_service_relate, DateTimeUtil.getUTCNowTime());
//                //移除有效的设备id
//                for (Long aLong : effectiveDeviceList) {
//                    deviceIdToUserId.remove(aLong);
//                }
//                if (deviceIdToUserId.size() == 0) {
//                    log.info("无过期的好友关联服务");
//                    return;
//                }
//                //失效的用户
//                List<Long> lapseUserIdList = new ArrayList<>(deviceIdToUserId.values());
//                log.info("今日关联好友服务过期的用户：" + JSON.toJSONString(lapseUserIdList));
//                //查询需要修改状态的好友关系列表
//                List<ClientUserRelate> relateIds = clientUserRelateService.selectFriendRelate(lapseUserIdList);
//                Map<Long, Long> relateIdToDeviceId = relateIds.stream().collect(Collectors.toMap(ClientUserRelate::getId, ClientUserRelate::getDeviceId));
//                //将好友关系列表是否有效状态置为失效
//                List<Long> relateIdList = new ArrayList<>(relateIdToDeviceId.keySet());
//                int i = clientUserRelateService.updateEffectiveness(relateIdList, YesOrNoConstant.YES);
//                log.info("总关系条数：{}，置为失效成功条数：{}",relateIdToDeviceId.keySet().size(),i);
//                //记录最后的位置信息
//                List<Device> devices = deviceService.selectByDeviceIds(new ArrayList<>(relateIdToDeviceId.values()));
//                Map<Long, String> deviceToImei = devices.stream().collect(Collectors.toMap(Device::getId, Device::getImei));
//                relateIdToDeviceId.forEach((key, value) -> {
//                    String imei = deviceToImei.get(value);
//                    String terHashId = RedisUtil.getTerHashId(imei);
//                    String pos = redisService.get(terHashId, RedisConstant.REDIS_TER_LAST_POS);
//                    Position position = JSON.parseObject(pos, Position.class);
//                    if(Objects.nonNull(position)){
//                        ClientExpirePosition expirePosition = new ClientExpirePosition();
//                        expirePosition.setId(new Snowflake().nextId());
//                        expirePosition.setUserRelateId(key);
//                        expirePosition.setExpireLastLon(position.getLon());
//                        expirePosition.setExpireLastLat(position.getLat());
//                        expirePosition.setDeleted(0);
//                        expirePosition.setCreateTime(DateTimeUtil.getUTCNowTime());
//                        expirePosition.setUpdateTime(DateTimeUtil.getUTCNowTime());
//                        clientExpirePositionService.insert(expirePosition);
//                    }
//                });
//                long end = System.currentTimeMillis();
//                log.info(">>>>>>>好友关联服务有效期检查定时任务执行结束，耗时{}ms<<<<<<<<<<<", end - begin);
//            }
//        } catch (Exception e){
//            log.error("好友关联服务有效期检查定时任务执行异常：{}", e.getMessage());
//        }
//    }
//}
