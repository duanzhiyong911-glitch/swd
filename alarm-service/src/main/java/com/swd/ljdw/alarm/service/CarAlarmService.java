package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.AlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.req.CarAlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.res.CarAlarmCategoryVO;
import com.swd.ljdw.alarm.entity.dto.res.CarAlarmVo;
import com.swd.ljdw.alarm.entity.po.CarAlarm;
import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.api.pojo.alarm.AlarmCountVo;
import com.swd.ljdw.api.pojo.alarm.api.GetNotReadByUserPageDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarAlarmVo;
import com.swd.ljdw.api.pojo.alarm.api.RemoteS711LAlarmDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteS711LAlarmVo;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/8/17
 */
public interface CarAlarmService {
    Integer pageCount(Long userId, Integer fkIdType, Boolean isNew);

    Integer pageCountOne(Long userId, Integer fkIdType, Boolean isNew);

    List<AlarmCountVo> staByAlarmType(Integer userType, Long userId);

    List<ActivityUserMsgDigestVo> getUnReadAlarm(Long userId, Integer userType);

    Integer updateReadByIdsBatch(List<String> ids, Long userId, Integer userType);

    Integer updateAllReadByUser(Long userId, Integer userType, Integer alarmType);

    Integer deleteByIdsBatch(List<String> kindAndIds, Long userId, Integer userType);

    Integer deleteAllByUser(Long objectId, Integer objectType, Boolean readFlag, Integer alarmType);

//    void deleteAll(Long userId, Integer userType, Boolean readFlag, Integer alarmType);

    List<CarAlarm> getNotReadByUser(Integer topSize, Integer fkIdType, Long fkId, Integer mapType, List<Integer> alarmTypes, Boolean nameFlag, Integer clientType);

    Integer getNotReadByUserCount(Integer userType, Long userId, Integer mapType, List<Integer> alarmTypes, Long targetUserId);

    List<CarAlarm> getNotReadList(CarAlarmReqDto params);

    Collection<CarAlarmCategoryVO> getAllUnReadCategoryCountByUser(Long objectId, Integer objectType, Long carId);

    List<CarAlarm> getNotReadByUserCarId(Integer userType, Long userId, Long carId, Integer mapType);

    List<CarAlarm> getNotReadByUserCarIdAndTime(Integer userType, Long userId, Long carId, Integer mapType, String startTime, String endTime);

    Integer updateReadAll(Long fkId, Integer fkIdType, Integer alarmType);

    IPage<CarAlarm> getAllByPage(AlarmReqDto params, TokenUser user);

    IPage<CarAlarm> listByPage(AlarmReqDto params, TokenUser user);

    CarAlarmVo getById(String alarmId, Integer mapType, TokenUser tokenUser);

    IPage<CarAlarm> getByCarIdPage(TokenUser user, AlarmDetailDto req);

    Map<String, Object> getByCarIdCount(TokenUser tokenUser, AlarmDetailDto req);

    IPage<CarAlarm> getNotReadByUserPage(Integer userType, Long userId, Integer mapType, List<Integer> alarmTypes, Integer rowCount, Integer pageNO);

    /**
     * 获取一条未读报警信息
     * @author: saiuna
     * @Date: 2020/10/28  15:05
     */
    CarAlarm getTop1UnRead(Map<String, Object> map);

    void delInvalid(String startTime, String endTime);

    void addBatch(List<CarAlarm> webAlarms);

    Integer getAllByPageCountFeign(AlarmReqDto params);

    List<CarAlarm> getAllByPageFeign(AlarmReqDto params);

    Integer pageCountRead(AlarmReqDto params);

    Integer pageCount(AlarmReqDto params);

    void updateReadBatch(String ids, Long userId, Integer userType);

    void deleteBatch(String ids, Long userId, Integer userType);

    CarAlarm getTop1UnReadByParam(Integer userType, Long userId);

    void deleteAll(Long objectId, Integer objectType, Boolean readFlag, Integer alarmType);

    CarAlarm getOneNotRead(String startTime, String endTime, TokenUser user, Integer clientType);

    CarAlarm getOneNotReadApi(Long fkId, Integer fkType);

    Integer getPowerOffAndDismantleCount(Long entId, Long carId);

    IPage<RemoteS711LAlarmVo> getCarAlarmRecord(RemoteS711LAlarmDto alarmDto);

    IPage<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> getNotReadByUserPageApi(TokenUser user, GetNotReadByUserPageDto dto, List<Integer> alarmTypesArray);

    List<com.swd.ljdw.api.pojo.alarm.api.CarAlarm> getNotReadByUserCarIdApi(TokenUser user, Long carId, Integer mapType);
    
    List<CarAlarm> getNotReadByUserFeign(Integer topSize, Integer userType, Long userId, Integer mapType, List<Integer> alarmTypesArray, Long tempTargetUserId, Boolean focus);

    List<RemoteCarAlarmVo> getCarAlarmByAlarmIds (String alarmIds);
}
