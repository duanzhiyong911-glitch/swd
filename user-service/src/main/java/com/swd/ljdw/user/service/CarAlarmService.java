package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.dto.mid.AlarmCountDto;
import com.swd.ljdw.user.entity.dto.mid.ActivityUserMsgDigestDto;

import java.util.List;

/**
 * @author zcone
 */
public interface CarAlarmService {

    /**
     * 根据告警类型分组统计
     * @param userType
     * @param userId
     * @return
     */
    List<AlarmCountDto> staByAlarmType(Integer userType, Long userId);

    //固定未读消息（报警和站内、活动公告的已读未读不一样，需固定）
    Integer pageCount(Long userId, Integer fkIdType, Boolean isNew);

    Integer pageCountOne(Long userId, Integer fkIdType, Boolean isNew);

    List<ActivityUserMsgDigestDto> getUnReadAlarm(Long userId, Integer userType);

    void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType);

    void updateAllReadByUser(Long userId, Integer userType, Integer alarmType);

    void deleteByIdsBatch(String ids, Long userId, Integer userType);

    void deleteAllByUser(Long userId, Integer userType, Boolean readFlag, Integer alarmType);

}
