package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.po.Area;

import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/15
 */
public interface AreaService {


    /**
     * 添加
     * @author: saiuna
     * @Date: 2020/11/30  18:05
     */
    void insert(Area area);

    /**
     * 根据级别获取区域
     * @author: saiuna
     * @Date: 2020/11/30  18:06
     */
    List<Area> getByLevel(Integer level);

    /**
     * 根据code获取区域信息
     * @author: saiuna
     * @Date: 2020/11/30  18:08
     */
    Area getByCode(String adcode);


    /**
     * 根据父级code 获取区域
     * @author: saiuna
     * @Date: 2020/12/1  11:52
     */
    List<Area> getByParentCode(String parent);

    /**
     * 多条件查询基础数据
     * @author: saiuna
     * @Date: 2020/12/1  14:01
     */
    List<Area> getBaseByMap(Map<String, Object> map);

    /**
     * 获取树形区域
     * @author: saiuna
     * @Date: 2020/12/1  14:29
     */
    @Deprecated
    List<Area> getTree(Map<String, Object> map);

    /**
     * 获取高德围栏并生成文件
     * @author: saiuna
     * @Date: 2020/12/1  17:09
     */
    void getGaoDeAreaFence();

    /**
     * 递归获取父级区域
     * @author: saiuna
     * @Date: 2020/12/8  9:24
     */
    List<Area> queryRecursiveByCode(String adcode);
}
