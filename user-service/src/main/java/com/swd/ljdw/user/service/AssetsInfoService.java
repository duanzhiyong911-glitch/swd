package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoVo;

import java.util.List;

/**
 * @Description 金域医学-资产信息
 * @Author ZCone
 * @Since 2022/8/5 14:49
 */
public interface AssetsInfoService {

    /**
     * 新增资产信息
     * @param dto
     */
    void save(AssetsInfoDto dto);

    /**
     * 更新
     * @param dto
     */
    void update(AssetsInfoDto dto);

    /**
     * 删除
     * @param imei
     */
    void delete(String imei);

    /**
     * 根据条件查找获取数量
     * @param dto
     * @return
     */
    Integer countByCondition(AssetsInfoDto dto);

    /**
     * 根据条件查找
     * @param dto
     * @return
     */
    List<AssetsInfoVo> getByCondition(AssetsInfoDto dto);

    /**
     * 查询资产信息
     * @param imei imei号
     * @return AssetsInfoVo
     */
    AssetsInfoVo getAssetsInfo(String imei);
}
