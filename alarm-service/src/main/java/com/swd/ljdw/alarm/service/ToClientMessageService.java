package com.swd.ljdw.alarm.service;


import com.swd.ljdw.alarm.entity.dto.req.AlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.ToClientCarAlarmReqDto;
import com.swd.ljdw.alarm.entity.dto.res.ToClientCarAlarmCountVo;
import com.swd.ljdw.alarm.entity.dto.res.ToClientCarAlarmVo;
import com.swd.ljdw.alarm.entity.dto.res.ToClientUserMsgVo;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.commons.pojo.TokenUser;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/11/12 11:10
 */
public interface ToClientMessageService {

    /**
     * 根据车辆id和时间获取报警次数和报警类型总数
     * @param req          入参
     * @param toClientUser C端用户
     * @return ToClientCarAlarmCountVo
     */
    ToClientCarAlarmCountVo getAlarmAndTypeCount(AlarmDetailDto req, TokenUser toClientUser);


    /**
     * 多条件筛选车辆告警通知
     * @author: saiuna
     * @Date: 2020/10/21  17:08
     */
    List<ToClientCarAlarmVo> getNotReadList(ToClientCarAlarmReqDto params, ToClientUser toClientUser);





    ToClientUserMsgVo getTop1UnRead(ToClientUser toClientUser);
}
