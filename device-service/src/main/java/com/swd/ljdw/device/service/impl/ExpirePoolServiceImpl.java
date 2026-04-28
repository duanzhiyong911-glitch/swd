package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarBaseResDto;
import com.swd.ljdw.device.entity.po.ExpirePool;
import com.swd.ljdw.device.entity.pojo.vo.MachineDataViewVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.ExpirePoolDao;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ExpirePoolService;
import com.swd.ljdw.device.service.SaleArchiveService;
import com.swd.ljdw.device.util.ListUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service("expirePoolService")
public class ExpirePoolServiceImpl implements ExpirePoolService {

    @Autowired
    private ExpirePoolDao expirePoolDao;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarService carService;
    @Autowired
    private SaleArchiveService saleArchiveService;

    @Override
    public List<ExpirePool> getList(CommonBaseReq req){
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        return expirePoolDao.getList(params);
    }

    @Override
    public Integer getListCount(CommonBaseReq req){
        Map<String, Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        return expirePoolDao.getListCount(params);
    }

    @Override
    public ExpirePool selectById(Long carId){
        return expirePoolDao.selectById(carId);
    }

    @Override
    public Integer getExpireCarsCount(Long userId) {
        return expirePoolDao.getExpireCarsCount(userId);
    }

    @Override
    public List<CarBaseResDto> selectExpireCars(CommonBaseReq req) {
        Map<String, Object> params = JSON.parseObject(JSON.toJSONString(req), HashMap.class);
        return expirePoolDao.selectExpireCars(params);
    }

    @Override
    public void deleteById(Long carId) {
        expirePoolDao.deleteById(carId);
    }

    @Override
    public void removeByIds(List<Long> carIds) {
        expirePoolDao.removeByIds(carIds);
    }

    @Override
    public MachineDataViewVo machineDataView(TokenUser tokenUser, Long entId, Integer expiredType) {
        return carService.getMachineDataViewVo(tokenUser, entId, expiredType);
    }

    @Override
    public void insertBatch(List<ExpirePool> expirePools){
        if (CollectionUtils.isEmpty(expirePools)) {
            return;
        }
        expirePoolDao.insertBatch(expirePools);
    }

    @Override
    public void addOrUpdateBatch(List<ExpirePool> expirePools) {
        if (CollectionUtils.isEmpty(expirePools)) {
            return;
        }
        List<List<ExpirePool>> lists = ListUtils.subList(expirePools, BatchLimitConstant.MAX_COUNT_500);
        for (List<ExpirePool> sub : lists) {
            //is exists
            List<Long> carIds = new ArrayList<>();
            sub.forEach(expirePool -> carIds.add(expirePool.getCarId()));

            List<ExpirePool> poolsDb = this.selectByIds(carIds);
            if (CollectionUtils.isEmpty(poolsDb)) {
                expirePoolDao.insertBatch(sub);
                continue;
            }

            if (poolsDb.size() == sub.size()) {
                sub.forEach(expirePoolDao::update);
                continue;
            }

            Set<Long> carIdSet = new HashSet<>((int)(0.75/poolsDb.size()) + 1);
            poolsDb.forEach(expirePool -> carIdSet.add(expirePool.getCarId()));

            List<ExpirePool> updatePool = new ArrayList<>();
            List<ExpirePool> notexistsPoll = new ArrayList<>();
            for (ExpirePool pool : sub) {
                if (carIdSet.contains(pool.getCarId())) {
                    updatePool.add(pool);
                } else {
                    notexistsPoll.add(pool);
                }
            }
            this.insertBatch(notexistsPoll);
            expirePoolDao.updateBatch(updatePool);
        }
    }

    @Override
    public List<ExpirePool> selectByIds(List<Long> carIds) {
        if (CollectionUtils.isEmpty(carIds)) {
            return Collections.emptyList();
        }
        return expirePoolDao.selectByIds(carIds);
    }

    @Override
    public void delByImeiList(List<String> imeiList) {
        expirePoolDao.delByImeiList(imeiList);
    }

    @Override
    public void delByImeiStr(String imeiStr) {
        expirePoolDao.delByImeiStr(imeiStr);
    }

    @Override
    public Boolean existsInCarExpireDays(Long entId, String parentLink, String updateTime, Set<Integer> carExpireDays) {
        return expirePoolDao.existsInCarExpireDays(entId, parentLink, updateTime, carExpireDays);
    }

    @Override
    public List<ExpirePool> pageListByEntAndUpdateTime(Long entId, String parentLink, String updateTime, int pageIndex, int pageSize, Set<Integer> carExpireDays) {
        return expirePoolDao.pageListByEntAndUpdateTime(entId, parentLink, updateTime, (pageIndex - 1) * pageSize, pageSize, carExpireDays);
    }

    @Override
    public void addOrUpdateBatchNew(List<ExpirePool> expirePools) {
        expirePoolDao.addOrUpdateBatch(expirePools);
    }
}