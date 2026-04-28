package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.PositionTotalArchive;

import java.util.List;

/**
 * @author zcone
 */
public interface PositionTotalArchiveService {

    void insert(PositionTotalArchive positionTotalArchive);

    PositionTotalArchive selectById(Long carId);

    void deleteByImei(String imei);

    List<PositionTotalArchive> selectByIds(List<Long> carIds);

    void delByImeiList(List<String> imeiList);

    void delByImeiStr(String imeiStr);
}

