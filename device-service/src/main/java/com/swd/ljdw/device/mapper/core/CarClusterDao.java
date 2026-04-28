package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.pojo.CarCluster;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 点聚合
 * @author admin
 */
@Mapper
public interface CarClusterDao {

    Integer getCountByUser(Map<String, Object> params);

    /**
     * 单条插入（暂无方法调用，都是用批量insertBatch插入）
     * @param carCluster
     */
    void insert(CarCluster carCluster);

    /**
     * 批量插入
     * @param carClusters 点聚合列表
     */
    void insertBatch(@Param("carClusters") List<CarCluster> carClusters);

    /**
     * 删除
     * @param objectId 对象id
     * @param objectType 对象类型
     */
    void deleteByUser(@Param("objectId") Long objectId,@Param("objectType") Integer objectType);

    /**
     * 获取点聚合数据
     *
     * @param objectIdList 对象id列表
     * @param objectType   对象类型
     * @return List<CarCluster>
     */
    List<CarCluster> getByUser(@Param("subFlag") Integer subFlag,@Param("objectType") Integer objectType, @Param("entId") Long entId,@Param("parentLink") String parentLink);
}
