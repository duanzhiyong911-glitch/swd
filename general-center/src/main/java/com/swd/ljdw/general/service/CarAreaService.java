package com.swd.ljdw.general.service;


import com.swd.ljdw.general.entity.api.hagao.HaGaoCarArea;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaDto;
import com.swd.ljdw.general.entity.api.hagao.HaGaoCarAreaVo;

/**
 * @Description 设备清洁面积service
 * @Author ZCone
 * @Since 2022/5/20 20:10
 */
public interface CarAreaService {

    /**
     * 根据imei查询
     * @param imei imei
     * @return HaGaoCarArea
     */
    HaGaoCarArea getByImei(String imei);

    /**
     * 添加或更新
     * @param dto 入参
     */
    void addOrUpdate(HaGaoCarAreaDto dto);

    /**
     * 获取设备清洁面积
     * @param dto rucan
     * @return list
     */
    HaGaoCarAreaVo getMachineArea(HaGaoCarAreaDto dto);
}
