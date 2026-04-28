package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.Area;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 区域dao
 *
 * @author: saiuna
 * @Date: 2020/11/30  18:00
 */
@Mapper
public interface AreaMapper {

    void insert(Area record);

    List<Area> getByLevel(@Param("level") Integer level);

    Area getByCode(@Param("adcode") String adcode);

    List<Area> getByParentCode(@Param("parent") String parent);

    List<Area> getBaseByMap(Map<String, Object> map);

    List<Area> getAll();

    /**
     * 递归获取父级
     * @author: saiuna
     * @Date: 2020/12/7  17:53
     */
    List<Area> queryRecursiveByCode(@Param("adcode") String adcode);
}