package com.swd.ljdw.user.service;

import java.util.List;

/**
 * @author zcone
 */
public interface CarMaintenanceMsgService {

    Integer getListCount(Long userId, Integer userType, Boolean readFlag);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-04-27 09:55:31
     */
    void removeByIds(List<String> maintainMsgIds, Long userId, Integer userType);

    void deleteAll(Long userId, Integer userType, Boolean readFlag);

    void updateAllReadByUser(Long userId, Integer userType);

    void updateReadByIdsBatch(List<String> ids, Long userId, Integer userType);

}
