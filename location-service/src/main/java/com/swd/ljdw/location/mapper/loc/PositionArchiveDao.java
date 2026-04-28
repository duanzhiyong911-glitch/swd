package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.location.entity.po.PositionArchive;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 *  轨迹归档
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */
public interface PositionArchiveDao {

    /**
     * 获取列表
     * @author saiuna
     * @date 2021-01-11 11:08:09
     */
    List<PositionArchive> getList(Map<String, Object> params);

    void update(PositionArchive positionarchive);

    PositionArchive selectById(@Param("imei") String imei);

    void deleteByImei(String imei);

    void removeByIds(@Param("array") List<String> imeis);

    List<PositionArchive> getByCarIds(Map<String, Object> map);


    PositionArchive getSumByImeis(Map<String, Object> map);

    List<PositionArchive> getByImeis(Map<String, Object> map);


    /**
     * 按天获取-总和
     * @author saiuna
     * @Date: 2021/3/2  14:08
     */
    List<MileageDaySta> getSumByDayAndTimeZone(Map<String, Object> map);

    List<String> getImeisByTime(@Param("startTime") String startTime, @Param("endTime") String endTime);

    void delByImeiAndHourTime(@Param("imei") String imei, @Param("mileages") Integer mileages, @Param("hourTime") String hourTime);

    List<PositionArchive> getByImeiAndTime(@Param("imei") String imei, @Param("startTime") String startTime, @Param("endTime") String endTime);

    void delTop1ByImeiAndHourTime(@Param("imei") String imei, @Param("mileages") Integer mileages, @Param("hourTime") String hourTime);

    void insertBatch(@Param("list") Collection<PositionArchive> values);

	List<PositionArchive> queryStatisticalPositionArchive (@Param("imeis") List<String> imeis, @Param("startTime") String startTime, @Param("endTime") String endTime);

    List<String> getByImeisAndTime(@Param("startTime") String startTime, @Param("imeis") List<String> imeis);
}
