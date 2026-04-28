package com.swd.ljdw.general.mapper.core;


import com.swd.ljdw.general.entity.api.hagao.HaGaoCarArea;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaDto;

/**
 * @Description 设备清洁面积dao
 * @Author ZCone
 * @Since 2022/5/20 19:49
 */
public interface CarAreaMapper {

    /**
     * 根据imei查询
     * @param imei imei
     * @return HaGaoCarArea
     */
    HaGaoCarArea getByImei(String imei);

    /**
     * 更新
     * @param dto 入参
     */
    void update(HaGaoCarAreaDto dto);

    /**
     * 新增
     * @param dto 入参
     */
    void add(HaGaoCarAreaDto dto);
}
