package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.pojo.sync.SyncCarJoinMsg;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.ServiceTranfer;
import com.swd.ljdw.device.mapper.core.ServiceTranferDao;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import com.swd.ljdw.device.service.ServiceTranferService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.CarStatusUtil;
import com.swd.ljdw.device.util.RedisUtils;
import com.swd.ljdw.device.util.StringUtil;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.*;

@Slf4j
@Service("serviceTranferService")
public class ServiceTranferServiceImpl implements ServiceTranferService {

    @Autowired
    private ServiceTranferDao serviceTranferDao;
    @Autowired
    private CarService carService;
    @Autowired
    private SaasCarVersionService saasCarVersionService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public JsonResult<List<ServiceTranfer>> getList(CommonBaseReq req, TokenUser user){
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        if (RoleUtils.isAdmin(user.getRoleId())) {
            params.put("admin", Boolean.TRUE);
        } else if(req.getUserId() == null){
            return JsonResponseUtil.succ(Collections.emptyList(), 0, req.getPageIndex(), req.getPageSize());
        }
        if (StringUtil.isNotBlank(req.getCommonSearch())) {
            params.put("fullImei", "." + req.getCommonSearch() + ".");
        }
        Integer count = serviceTranferDao.getListCount(params);
        List<ServiceTranfer> serviceTranfers = new ArrayList<>();
        if (count > 0) {
            serviceTranfers = serviceTranferDao.getList(params);
        }
        return JsonResponseUtil.succ(serviceTranfers, count, req.getPageIndex(), req.getPageSize());
    }

    @Override
    public Integer getListCount(CommonBaseReq req){
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        return serviceTranferDao.getListCount(params);
    }

    @Override
    public ServiceTranfer selectById(Long transferId){
        return serviceTranferDao.selectById(transferId);
    }

    @Override
    public void insert(ServiceTranfer serviceTranfer){
         serviceTranferDao.insert(serviceTranfer);
    }

    @Override
    @GlobalTransactional
    public void tranfer(Long userId, String name, CarDto oldCarDto, CarDto newCarDto, String remark, boolean newImeiNotExit) {
        if (userId == null || oldCarDto == null || newCarDto == null) {
            return;
        }
        //是否存在
        String imei = queryIsExistByImei(oldCarDto.getImei(), newCarDto.getImei());
        if (imei != null) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        //记录日志
        ServiceTranfer serviceTranfer = new ServiceTranfer(userId, name, DateTimeUtil.getUTCNowTime(), remark);

        serviceTranfer.setSourceImei(oldCarDto.getImei());
        serviceTranfer.setSourceCustomExpireTime(oldCarDto.getCustomExpireTime());
        serviceTranfer.setSourceServiceTime(oldCarDto.getServiceTime());

        serviceTranfer.setTargetImei(newCarDto.getImei());
        serviceTranfer.setTargetCustomExpireTime(newCarDto.getCustomExpireTime());
        serviceTranfer.setTargetServiceTime(newCarDto.getServiceTime());

        serviceTranfer.setFullImei("."+ oldCarDto.getImei() + "."+ newCarDto.getImei() + ".");
        this.insert(serviceTranfer);

        try {
            CarDto updateOldCarDto = new CarDto();
            BeanUtils.copyProperties(oldCarDto, updateOldCarDto);
            updateOldCarDto.setServiceTime(newCarDto.getServiceTime());
            updateOldCarDto.setCustomExpireTime(newCarDto.getCustomExpireTime());
            carService.updateCustomeExpireTimeAndServiceTime(updateOldCarDto);

            CarDto updatNewCarDto = new CarDto();
            BeanUtils.copyProperties(newCarDto, updatNewCarDto);
            updatNewCarDto.setServiceTime(oldCarDto.getServiceTime());
            updatNewCarDto.setCustomExpireTime(oldCarDto.getCustomExpireTime());
            carService.updateCustomeExpireTimeAndServiceTime(updatNewCarDto);

            Long oldCarId = oldCarDto.getCarId();
            Long newCarId = newCarDto.getCarId();

            // 获取新旧设备版本id
            Long oldVersionId = oldCarDto.getVersionId();
            Long newVersionId = null;
            if (newImeiNotExit){

            } else {
                newVersionId = newCarDto.getVersionId();
            }

            List<Long> oldCarIds = Lists.newArrayList();
            oldCarIds.add(oldCarId);
            Map<Long, String> oldMap = Maps.newHashMap();
            oldMap.put(oldCarId, oldCarDto.getImei());

            List<Long> newCarIds = Lists.newArrayList();
            newCarIds.add(newCarId);
            Map<Long, String> newMap = Maps.newHashMap();
            newMap.put(newCarId, newCarDto.getImei());

            if (newImeiNotExit){
                // VersionConstant.VersionStatus.ENABLE
                // YesOrNoConstant.NO
                // 当新设备不存在于平台中， 旧设备版本不变；（因为新设备没有版本）；【空卡换终生】
                saasCarVersionService.updateOrSaveSaasCarVersion(oldCarIds, oldVersionId, YesOrNoConstant.NO, 1L, oldMap, VersionConstant.VersionStatus.EXPIRED, YesOrNoConstant.NO);
                saasCarVersionService.updateOrSaveSaasCarVersion(newCarIds, oldVersionId, YesOrNoConstant.YES, null, newMap, VersionConstant.VersionStatus.NO_ENABLE, YesOrNoConstant.NO);
//                carService.updateVersionId(newCarIds, oldVersionId);
            } else {
                // 当新设备存在于平台中  设备版本对调；【年卡换终生】
                String serviceTime = newCarDto.getServiceTime();
                long seconds = DateTimeUtil.diffSeconds(serviceTime, DateTimeUtil.getNowTime());
                seconds = seconds > 0? seconds:1;
                Integer oldDeleteStatus = YesOrNoConstant.NO;
                Integer oldStatus = StringUtils.isNotBlank(oldCarDto.getActiveTime())?VersionConstant.VersionStatus.ENABLE:VersionConstant.VersionStatus.NO_ENABLE;
                oldStatus = seconds > 0?oldStatus:VersionConstant.VersionStatus.EXPIRED;
                oldDeleteStatus = seconds > 0?oldDeleteStatus:YesOrNoConstant.YES;
                saasCarVersionService.updateOrSaveSaasCarVersion(oldCarIds, newVersionId, YesOrNoConstant.NO, seconds, oldMap, oldStatus, oldDeleteStatus);
                carService.updateVersionId(oldCarIds, newVersionId, VersionConstant.getPackVersion(newVersionId));

                Integer newStatus = StringUtils.isNotBlank(newCarDto.getActiveTime())?VersionConstant.VersionStatus.ENABLE:VersionConstant.VersionStatus.NO_ENABLE;
                saasCarVersionService.updateOrSaveSaasCarVersion(newCarIds, oldVersionId, YesOrNoConstant.YES, null, newMap, newStatus, YesOrNoConstant.NO);
                carService.updateVersionId(newCarIds, oldVersionId, VersionConstant.getPackVersion(oldVersionId));
            }
            saveCarJoin(oldCarDto, oldVersionId, newCarDto, newVersionId ,newImeiNotExit);
            carService.updateServiceStateBatch(oldCarIds);
        } catch (Exception e) {
            log.error("服务时间更新失败-----树组件回滚------", e);
            //回滚树组件
            CarStatusUtil.setServiceState(oldCarDto);
            carService.sendServiceStateToTree(oldCarDto);

            CarStatusUtil.setServiceState(newCarDto);
            carService.sendServiceStateToTree(newCarDto);
            //事务不起效，显示回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
    }

    private void saveCarJoin(CarDto oldCarDto,Long oldVersionId, CarDto newCarDto, Long newVersionId, boolean newImeiNotExit) {
        List<CarJoin> insertCarJoinArrayList = com.google.common.collect.Lists.newArrayList();
        List<CarJoin> updateCarJoinArrayList = com.google.common.collect.Lists.newArrayList();
        if (newImeiNotExit){
            CarJoin oldCarJoin = new CarJoin();
            oldCarJoin.setCarId(oldCarDto.getCarId());
            oldCarJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(newCarDto.getCustomExpireTime()));
            oldCarJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
            updateCarJoinArrayList.add(oldCarJoin);

            CarJoin newCarJoin = new CarJoin();
            BeanUtil.copyProperties(newCarDto, newCarJoin);
            newCarJoin.setVersionId(oldVersionId);
            newCarJoin.setMachineType(newCarDto.getMachineType());
            newCarJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(oldCarDto.getCustomExpireTime()));
            newCarJoin.setCreateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
            newCarJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
            insertCarJoinArrayList.add(newCarJoin);
        } else {
            CarJoin oldCarJoin = new CarJoin();
            oldCarJoin.setCarId(oldCarDto.getCarId());
            oldCarJoin.setVersionId(newVersionId);
            oldCarJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(newCarDto.getCustomExpireTime()));
            oldCarJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
            updateCarJoinArrayList.add(oldCarJoin);

            CarJoin newCarJoin = new CarJoin();
            newCarJoin.setCarId(newCarDto.getCarId());
            newCarJoin.setVersionId(oldVersionId);
            newCarJoin.setMachineType(newCarDto.getMachineType());
            newCarJoin.setCustomExpireTime(DateTimeUtil.string2LocalDateTime(oldCarDto.getCustomExpireTime()));
            newCarJoin.setUpdateTime(DateTimeUtil.string2LocalDateTime(DateTimeUtil.getNowTime()));
            updateCarJoinArrayList.add(newCarJoin);
        }
        mqProducer.sendSyncCarJoinMsg(new SyncCarJoinMsg(insertCarJoinArrayList, updateCarJoinArrayList, null));
    }

    @Override
    public Boolean isExistByImei(String imei) {
        ServiceTranfer sourceTranfer = serviceTranferDao.queryIsExistByFullImei("." + imei + ".");
        return sourceTranfer == null ? Boolean.FALSE : Boolean.TRUE;
    }

    /**
     * 是否存在转移记录
     * @return 返回存在记录的imei， 都不存在则为null
     */
    private String queryIsExistByImei(String sourceImei, String targetImei) {

        ServiceTranfer sourceTranfer = serviceTranferDao.queryIsExistByFullImei("." + sourceImei + ".");
        if (sourceTranfer != null) {
            return sourceImei;
        }
        ServiceTranfer targetTranfer = serviceTranferDao.queryIsExistByFullImei("." + targetImei + ".");
        if (targetTranfer != null) {
            return targetImei;
        }
        return null;
    }

}