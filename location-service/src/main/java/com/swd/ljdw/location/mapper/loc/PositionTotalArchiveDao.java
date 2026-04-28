package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.location.entity.dto.position.PositionTotalArchiveDateDTO;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-12 15:37:51
 */
public interface PositionTotalArchiveDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-12 15:37:51
     */
    List<PositionTotalArchive> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(PositionTotalArchive positionTotalArchive);

    PositionTotalArchive selectById(@Param("carId") Long carId);
    List<PositionTotalArchive> selectByIds(@Param("list") List<Long> list);

    void insert(PositionTotalArchive positionTotalArchive);

    void removeByIds(@Param("array") List<Long> carIds);

    void deleteByImei(@Param("imei") String imei);

    PositionTotalArchive selectByImei(@Param("imei") String imei);

    void delByImeiList(@Param("imeiList") List<String> imeiList);

    void delByImeiStr(@Param("imeiStr") String imeiStr);

    List<PositionTotalArchiveDateDTO> getMonthlyArchiveSummary(@Param("month") String month,@Param("imeis") List<String> imeis);
}
