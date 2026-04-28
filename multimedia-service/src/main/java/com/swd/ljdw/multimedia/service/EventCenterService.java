package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmDto;
import com.swd.ljdw.multimedia.entity.dto.req.EventCenterReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.EventCenterResDto;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 事件中心
 * @author admin
 */
public interface EventCenterService {

    /**
     * 获取事件中心事件总数
     *
     * @param eventCenterVO
     * @param user
     * @return 总数
     */
    int getEventListTotal(EventCenterReqDto eventCenterVO, TokenUser user);

    /**
     * 事件中心列表分页查询
     *
     * @param eventCenterReqDto 请求参数
     * @param user
     * @return List<EventCenterRespVO>
     */
    List<MachineAlarmDto> getEventListPage(EventCenterReqDto eventCenterReqDto, TokenUser user);
    /**
     * 事件中心列表
     *
     * @param eventCenterVO 请求参数
     * @param user
     * @return List<EventCenterRespVO>
     */
    List<MachineAlarmDto> getEventList(EventCenterReqDto eventCenterVO, TokenUser user);

    JsonResult<EventCenterResDto> doEventList(EventCenterReqDto reqDto, TokenUser user);

    void doExportExcel(HttpServletResponse response, EventCenterReqDto reqVo, TokenUser user) throws IOException;

}
