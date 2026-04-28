package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.pojo.CarCluster;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.CarClusterDao;
import com.swd.ljdw.device.service.CarClusterService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.util.ListUtils;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service("carClusterService")
public class CarClusterServiceImpl implements CarClusterService {

    @Autowired
    private CarClusterDao carClusterDao;
    @Autowired
    private UserService userService;
    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    public Integer getCountByUser(Long userId, Boolean subFlag) {
        Map<String, Object> map = new HashMap<>();
        map.put("userId", userId);
        map.put("subFlag", subFlag);
        return carClusterDao.getCountByUser(map);
    }

    @Override
    public void insert(CarCluster carCluster){
         carClusterDao.insert(carCluster);
    }

    @Override
    public void insertBatch(List<CarCluster> carClusters){
        if (CollectionUtils.isEmpty(carClusters)) {
            return;
        }
        carClusterDao.insertBatch(carClusters);
    }

    @Override
    public void deleteByUser(Long objectId, Integer objectType) {
        carClusterDao.deleteByUser(objectId, objectType);
    }

    @Override
    @GlobalTransactional
    public void coverCluster(Long objectId, Integer objectType, List<CarCluster> carClusters) {
        if (CollectionUtils.isEmpty(carClusters)) {
            return;
        }
        this.deleteByUser(objectId, objectType);
        List<List<CarCluster>> subList = ListUtils.subList(carClusters, 200);
        for (List<CarCluster> clusters : subList) {
            this.insertBatch(clusters);
        }
    }

    @Override
    public List<CarCluster> getByUser(TokenUser tokenUser, Integer objectType, Boolean subFlag){
        EnterpriseDto enterprise = enterpriseService.getBaseEntById(tokenUser.getEntId());
        Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
        String  parentLink = enterprise.getParentLink();
        return carClusterDao.getByUser(Objects.nonNull(subFlag) && subFlag?1:0, objectType, tokenUser.getEntId(), parentLink);
    }


}