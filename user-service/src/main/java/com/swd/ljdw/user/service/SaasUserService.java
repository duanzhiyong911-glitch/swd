package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.SaasUser;

public interface SaasUserService {

    /**
     * 登录
     * @param name
     * @param password
     * @param userAgent
     * @return
     */
    SaasUser login(String name, String password, Integer timeZoneSecond, String lang, String userAgent, String clientType, String ip);

    /**
     * 根据用户姓名查找
     * @param userName
     * @return
     */
    Employee getByUserName(String userName);

    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    Employee getByUserId(Long userId);

    String generateShareToken(Integer fkIdType, Long fkId);

    JsonResult<SaasUser> commonLogin(String name, String password, Integer timeZoneSecond, String lang, String userAgent, String clientType, String ip, String userSource, String appVersion);

    void delTheLocationWatchlistCache(SaasUser saasUser);
}
