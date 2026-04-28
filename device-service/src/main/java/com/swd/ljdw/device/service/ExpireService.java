package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.OverviewReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireOverViewResDto;
import com.swd.ljdw.device.entity.dto.res.OverviewResDto;
import com.swd.ljdw.device.entity.po.Expire;

public interface ExpireService {

    Expire getById(Long expireId);

    /**
     * 车辆到期统计修改
     * @param expire 车辆到期统计
     */
    void updateById(Expire expire);

    /**
     * 报存
     * @param expire 车辆到期统计
     */
    void save(Expire expire);

    void deleteById(Long expireId);

    /**
     * 个人统计信息
     * @param user 用户信息
     * @return Expire
     */
    Expire getByUser(UserDto user);

    /**
     * 获取设备到期统计概览信息
     * @author: saiuna
     * @Date: 2020/11/18  14:27
     */
    ExpireOverViewResDto getExpireOverView(TokenUser user);

    /**
     * 获取或新建一个统计数据
     * @author: saiuna
     * @Date: 2020/11/13  20:14
     */
    Expire getOrInit(Long entId);

    Expire getByTokenUser(TokenUser user);

    OverviewResDto overview(TokenUser tokenUser, OverviewReqDto params);
}

