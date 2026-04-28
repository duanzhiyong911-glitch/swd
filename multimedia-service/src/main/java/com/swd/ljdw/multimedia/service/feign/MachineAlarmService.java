package com.swd.ljdw.multimedia.service.feign;

import com.swd.ljdw.api.pojo.alarm.GetEventListDto;
import com.swd.ljdw.api.pojo.alarm.GetEventListPageDto;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmDto;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmPageDto;
import com.swd.ljdw.multimedia.entity.dto.req.EventCenterReqDto;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface MachineAlarmService {


    List<MachineAlarmDto> getEventList(@RequestBody GetEventListDto getEventListDto);


    MachineAlarmPageDto getEventListByPage(@RequestBody GetEventListPageDto getEventListPageDto);
    /**
     * 获取事件中心事件总数
     * @param getEventListPageDto
     * @return 总数
     */
    int getEventListTotal(GetEventListPageDto getEventListPageDto);
    
    /**
     * 获取事件中心存在的carIds
     * @param reqDto
     * @return
     */
    List<Long> getExitCarIds(GetEventListPageDto reqDto);
}
