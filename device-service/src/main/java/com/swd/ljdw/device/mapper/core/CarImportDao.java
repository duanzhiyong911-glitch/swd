package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.po.CarImport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 车辆导入详情批次
 * 
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Mapper
public interface CarImportDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    List<CarImport> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(CarImport carImport);

    CarImport selectById(@Param("importId") Long importId);

    void insert(CarImport carImport);

    void removeByIds(@Param("array") List<Long> importIds);

    CarImport get(Long importId);

    IPage<CarImport> getPage(@Param("page") Page<CarImport> page, @Param("operateEntId") Long operateEntId, @Param("targetEntId") Long targetEntId,
                             @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("subFlag") Integer subFlag, @Param("packVersion") Integer packVersion);

    Long getImportCount(@Param("operateEntId") Long operateEntId, @Param("targetEntId") Long targetEntId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("subFlag") Integer subFlag);
}
