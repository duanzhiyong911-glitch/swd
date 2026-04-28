package com.swd.ljdw.alarm.mapper.sharding;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Mapper
@Qualifier(value = "shardingDataSource")
public interface CarAlarmMapper {
    Integer pageCount(Map<String, Object> params);

    Integer pageCountOne(Map<String, Object> params);

    List<AlarmCountVo> staByAlarmType(Map<String, Object> params);

    List<ActivityUserMsgDigestVo> getUnReadAlarm(Map<String, Object> params);

    Integer updateReadByIdsBatch(Map<String, Object> params);

    Integer updateAllReadByUser(Map<String, Object> params);

    Integer deleteByIdsBatch(Map<String, Object> params);

    Integer deleteAllByUser(Map<String, Object> params);

    List<CarAlarm> getNotReadByUser(Map<String, Object> params);

    Integer getNotReadByUserCount(Map<String, Object> params);

    List<CarAlarm> getNotReadList(Map<String, Object> queryParamsMap);

    List<CarAlarm> getAllUnReadCategoryCountByUser(Map<String, Object> map);

    List<CarAlarm> getNotReadByUserCarId(Map<String, Object> params);

    IPage<CarAlarm> listByPage(Page<CarAlarm> page, @Param("params") Map<String, Object> params);

    CarAlarm getById(String alarmId);

    List<CarAlarm> getCarAlarmByIds (@Param("alarmList") List<String> alarmList);


    IPage<CarAlarm> getByCarIdPage(Page<CarAlarm> page, @Param("params") Map<String, Object> params);

    Map<String, Object> getByCarIdCount(Map<String, Object> params);

    IPage<CarAlarm> getNotReadByUserPage(Page<CarAlarm> page, @Param("params") Map<String, Object> params);

    CarAlarm getTop1UnRead(Map<String, Object> map);

    int delInvalid(Map<String, Object> params);

    void addBatch(List<CarAlarm> carAlarms);

    CarAlarm getOneNotRead(@Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType, @Param("startTime") String startTime,
                           @Param("endTime") String endTime, @Param("clientType") Integer clientType);

    Integer getPowerOffAndDismantleCount(@Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType, @Param("carId") Long carId);

    IPage<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> getNotReadByUserPageApi(@Param("page") Page<Object> page, @Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType, @Param("alarmTypes") String alarmTypes);

    List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> getNotReadByUserCarIdApi(@Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType, @Param("carId") Long carId);

    List<String> getTableNames(@Param("logicTableName") String logicTableName);

    int deleteOldData(@Param("tableName") String tableName, @Param("days") Integer days);

    CarAlarm getByFkIdAndId(@Param("fkId") Long fkId, @Param("alarmId") String alarmId);

    List<CarAlarm> getByFkIdsAndAlarmIds(@Param("fkIds") Collection<Long> fkIds, @Param("alarmIds") Collection<String> alarmIds);
}
