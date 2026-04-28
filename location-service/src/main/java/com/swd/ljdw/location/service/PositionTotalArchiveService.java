package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.dto.position.PositionTotalArchiveDateDTO;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-04-12 15:37:51
 */
public interface PositionTotalArchiveService  {


    /**
     * 获取  列表
     *
     * @author saiuna
     * @date 2021-04-12 15:37:51
     */
    List<PositionTotalArchive> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);


    void update(PositionTotalArchive positionTotalArchive);

    PositionTotalArchive selectById(Long carId);

    List<PositionTotalArchive> selectByIds(List<Long> carIds);

    void insert(PositionTotalArchive positionTotalArchive);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-04-12 15:37:51
     */
    void removeByIds(List<Long> carIds);

    void deleteByImei(String imei);

    PositionTotalArchive selectByImei(String imei);

    void delByImeiList(List<String> imeiList);

    void delByImeiStr(String imeiStr);

    List<PositionTotalArchiveDateDTO> getByImeis(String month, List<String> imeis);
}

