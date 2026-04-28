package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.pojo.CarCluster;

import java.util.List;

/**
 * 点聚合
 */
public interface CarClusterService {

    Integer getCountByUser(Long userId, Boolean subFlag);

    void insert(CarCluster carCluster);

    void insertBatch(List<CarCluster> carClusters);


    /**
     * 删除
     * @param objectId 对象id
     * @param objectType 对象类型
     */
    void deleteByUser(Long objectId, Integer objectType);

    /**
     * 覆盖聚合点
     * @param objectId 对象id
     * @param objectType 对象类型
     * @param carClusters 点聚合列表
     */
    void coverCluster(Long objectId, Integer objectType, List<CarCluster> carClusters);

    /**
     * 获取点聚合数据
     *
     * @param objectIdList 对象id列表
     * @param objectType   对象类型
     * @return List<CarCluster>
     */
    List<CarCluster> getByUser(TokenUser tokenUser, Integer objectType, Boolean subFlag);

}

