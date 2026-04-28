package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.OverviewReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireOverViewResDto;
import com.swd.ljdw.device.entity.dto.res.OverviewResDto;
import com.swd.ljdw.device.entity.po.Expire;
import com.swd.ljdw.device.mapper.core.ExpireDao;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ExpireService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service("expireService")
public class ExpireServiceImpl implements ExpireService {

    @Autowired
    private ExpireDao expireDao;
    @Autowired
    private CarService carService;
    @Autowired
    private ThreadPoolTaskExecutor monitorThreadPool;
    @Autowired
    private AuthService authService;

    @Override
    public Expire getById(Long expireId) {
        return expireDao.getById(expireId);
    }

    @Override
    public void updateById(Expire expire) {
        String now = LocalDateTime.now(ZoneOffset.UTC).format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        expire.setUpdateTime(now);
        expireDao.updateById(expire);
    }

    @Override
    public void save(Expire expire) {
        String now = LocalDateTime.now(ZoneOffset.UTC).format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        expire.setCreateTime(now);
        expire.setUpdateTime(now);
        expireDao.insert(expire);
    }

    @Override
    public void deleteById(Long expireId) {
        expireDao.deleteById(expireId);
    }

    /**
     * 获取用户的设别到期统计信息
     * @author: saiuna
     * @Date: 2020/11/13  13:40
     */
    @Override
    public Expire getByUser(UserDto user) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("userId", user.getUserId());
        map.put("userType", user.getUserType());
        return expireDao.getByUser(map);
    }

    /**
     * 获取用户到期统计概览
     * @author: saiuna
     * @Date: 2020/11/18  14:27
     */
    @Override
    public ExpireOverViewResDto getExpireOverView(TokenUser user) {
        if (Objects.isNull(user) || Objects.isNull(user.getUserId())) {
            return null;
        }
        ExpireOverViewResDto expireOverViewResDto = new ExpireOverViewResDto();
        Integer expireCount = 0;
        Integer expiringCount = 0;

        if (Objects.equals(UserConstant.USER_TYPE_CAR, user.getUserType())) {
            //单车用户就一台设备
            Long carId = user.getUserId();
            CarDto car = carService.getByCarId(carId);
            if (car != null) {
                long diffDay = DateTimeUtil.diffDaysByMinDay(car.getServiceTime());
                //diffDay += CarConstant.EXPIRE_FREE_SEVEN_DAY;
                //即将过期
                if (diffDay >= 0 && diffDay <= CarConstant.SOON_EXPIRING_DAY) {
                    expiringCount = 1;
                } else if (diffDay < 0) {
                    expireCount = 1;
                } else {
                    expireOverViewResDto.setRead(0);
                }
                expireOverViewResDto.setCreateTime(DateTimeUtil.getNowTime());
            }
        } else {
            Expire expire = this.getByTokenUser(user);
            if (expire != null) {
                expireOverViewResDto.setRead(expire.getRead());
                expireOverViewResDto.setTime(expire.getUpdateTime());
                expiringCount = expire.getExpiringCount();
                expireCount = expire.getExpiredCount();
            }
        }

        expireOverViewResDto.setExpireCount(expireCount);
        expireOverViewResDto.setExpiringCount(expiringCount);
        return expireOverViewResDto;
    }

    /**
     * 获取或新建一个统计数据
     * @author: saiuna
     * @Date: 2020/11/13  20:14
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public Expire getOrInit(Long entId) {
        Expire expire = get(entId, FkIdType.ENT);
        if (expire == null) {
            expire = new Expire();
            expire.setFkId(entId);
            expire.setFkIdType(FkIdType.ENT);
            expire.setCreateTime(DateTimeUtil.getNowTime());
            expire.setUpdateTime(DateTimeUtil.getNowTime());
            //0 未读
            expire.setRead(0);
            expire.setExpiredCount(0);
            expire.setExpiringCount(0);
            expire.setRecentDay(0);
            expire.setRecentCarId(0L);
            this.save(expire);
        }
        return expire;
    }

    private Expire get(Long fkId, Integer fkIdType) {
        return expireDao.getByFkId(fkId, fkIdType);
    }

    @Override
    public Expire getByTokenUser(TokenUser user) {
        return expireDao.getByFkId(user.getUserId(), FkIdType.fromUserType(user.getUserType()));
    }

    @Override
    public OverviewResDto overview(TokenUser tokenUser, OverviewReqDto params) {
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return overviewForSaas(tokenUser, params);
            case UserConstant.USER_TYPE_CAR:
                return overviewForCar(tokenUser, params);
            case UserConstant.USER_TYPE_CLIENT:
                return overviewForClient(tokenUser, params);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private OverviewResDto overviewForClient(TokenUser tokenUser, OverviewReqDto params) {
        List<CarBaseResDto> list;
        int expiredCount = carService.getExpireCarCountForClient(tokenUser, true);
        int expiringCount = carService.getExpireCarCountForClient(tokenUser, false);
        if ((expiredCount + expiringCount) == 0) {
            list = Collections.emptyList();
        } else {
            list = carService.getExpireCarListForClient(params, tokenUser);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date nowTime = new Date();
            for (CarBaseResDto baseVo : list) {
                long diff = DateTimeUtil.diffDaysByMinDay(sdf, nowTime, baseVo.getServiceTime());
                baseVo.setExpireDay(diff);
            }
        }
        Expire expire = new Expire();
        expire.setExpiredCount(expiredCount);
        expire.setExpiringCount(expiringCount);
        return new OverviewResDto(expiredCount + expiringCount, list, expire);
    }

    private OverviewResDto overviewForSaas(TokenUser tokenUser, OverviewReqDto params) {
        Boolean subFlag = params.getSubFlag();
        Long entId = params.getTargetEntId();
        Integer expiredType = params.getExpiredType();
        String startTime = params.getStartTime();
        String endTime = params.getEndTime();

        authService.checkEntAuth(tokenUser, entId);

        CompletableFuture<Integer> expiredCountFuture = CompletableFuture.supplyAsync(
                () -> carService.getEnterpriseSpecificExpiredCountWithTime(entId, subFlag, expiredType, startTime, endTime), monitorThreadPool);

        CompletableFuture<Integer> expiringCountFuture = CompletableFuture.supplyAsync(
                () -> carService.getEnterpriseSpecificExpiringCountWithTime(entId, subFlag, expiredType, startTime, endTime), monitorThreadPool);

        CompletableFuture<IPage<CarBaseResDto>> carListFuture = CompletableFuture.supplyAsync(
                () -> carService.getExpireCarListForSaas(Page.of(params.getPageIndex(), params.getPageSize()), params), monitorThreadPool);

        // 等待三个步骤都完成后获取结果
        CompletableFuture<Void> allSteps = CompletableFuture.allOf(expiredCountFuture, expiringCountFuture, carListFuture);
        int expiredCount = 0;
        int expiringCount = 0;
        int total = 0;
        List<CarBaseResDto> list = Collections.emptyList();
        try {
            // 等待所有步骤完成
            allSteps.get();

            // 获取每个步骤的结果
            expiredCount = expiredCountFuture.get();
            expiringCount = expiringCountFuture.get();
            IPage<CarBaseResDto> page = carListFuture.get();
            list = page.getRecords();
            total = Math.toIntExact(page.getTotal());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date nowTime = DateTimeUtil.getUTCNowTimeDate();
            for (CarBaseResDto baseVo : list) {
                long diff = DateTimeUtil.diffDaysByMinDay(sdf, nowTime, baseVo.getCustomExpireTime(), baseVo.getServiceTime());
                baseVo.setExpireDay(diff);
            }
        } catch (Exception e) {
            log.error("overviewForSaas err, params:{}", JSON.toJSONString(params), e);
        }
        Expire expire = new Expire();
        expire.setExpiredCount(expiredCount);
        expire.setExpiringCount(expiringCount);
        return new OverviewResDto(total, list, expire);
    }

    private OverviewResDto overviewForCar(TokenUser tokenUser, OverviewReqDto params) {
        List<CarBaseResDto> list = Collections.emptyList();
        int expiredCount = 0;
        int expiringCount = 0;
        CarDto carDto = carService.getByCarId(tokenUser.getUserId());
        if (carDto != null && Objects.nonNull(carDto.getActiveTime())) {
            long diffDay = DateTimeUtil.diffDaysByMinDay(carDto.getCustomExpireTimeDay());
            //即将过期
            if (diffDay >= 0 && diffDay <= CarConstant.SOON_EXPIRING_DAY) {
                expiringCount = 1;
            } else if (diffDay < 0) {
                expiredCount = 1;
            }

            carDto = filterCarByOverviewReqDto(carDto, params);
            if (Objects.nonNull(carDto)) {
                CarBaseResDto vo = new CarBaseResDto();
                BeanUtils.copyProperties(carDto, vo);
                list = Collections.singletonList(vo);
            }
        }
        Expire expire = new Expire();
        expire.setExpiredCount(expiredCount);
        expire.setExpiringCount(expiringCount);
        return new OverviewResDto(list.size(), list, expire);
    }

    private CarDto filterCarByOverviewReqDto(CarDto carDto, OverviewReqDto params) {
        Integer expiredType = params.getExpiredType();
        switch (expiredType) {
            case 1:
                break;
            case 2: // 用户到期
                if (Objects.equals(carDto.getCustomExpireTimeDay(), carDto.getServiceTimeOrigin())) {
                    carDto = null;
                }
                break;
            case 3: // 平台到期
                if (!Objects.equals(carDto.getCustomExpireTimeDay(), carDto.getServiceTimeOrigin())) {
                    carDto = null;
                }
                break;
            default:
                break;
        }
        if (Objects.isNull(carDto)) {
            return null;
        }
        LocalDateTime customExpireTime = LocalDateTime.parse(carDto.getCustomExpireTimeDay(), DateTimeUtil.GENERAL_FORMATTER);
        String startTime = params.getStartTime();
        if (StringUtils.isNotBlank(startTime)) {
            LocalDateTime startTimeLocalDateTime = LocalDateTime.parse(startTime, DateTimeUtil.GENERAL_FORMATTER);
            carDto = startTimeLocalDateTime.isBefore(customExpireTime) ? carDto  : null;
        }
        LocalDateTime endTimeLocalDateTime = LocalDateTime.parse(params.getEndTime(), DateTimeUtil.GENERAL_FORMATTER);
        carDto = customExpireTime.isAfter(endTimeLocalDateTime) ? null : carDto;
        return carDto;
    }

}