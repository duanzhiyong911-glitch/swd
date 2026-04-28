package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsInfoVo;

import java.util.List;

/**
 * @Description 金域医学-资产信息
 * @Author ZCone
 * @Since 2022/8/8 10:03
 */
public interface AssetsInfoMapper {

    /**
     * 新增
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
     * 根据imei查找
     * @param imei
     * @return
     */
    AssetsInfoVo getByImei(String imei);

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
