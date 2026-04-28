package com.swd.ljdw.user.service;

import java.util.List;

/**
 * @author zcone
 */
public interface CarRemindMsgService {

    Integer getRemindMsgPageCount(Long userId, Integer userType, Boolean readFlag);

    Integer updateReadByIdsBatch(List<String> ids, Long userId, Integer userType);

    Integer updateAllReadByUser(Long userId, Integer userType);

    Integer deleteByIdsBatch(String ids, Long userId, Integer userType);

    Integer deleteAllByUser(Long userId, Integer userType, Boolean readFlag);

}
