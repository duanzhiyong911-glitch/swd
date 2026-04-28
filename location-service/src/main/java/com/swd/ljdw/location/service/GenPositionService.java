package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.po.GenPosition;

import java.util.Date;
import java.util.List;

/**
 * @Description GenPositionService
 * @Author wangyi
 * @Date 2024-12-12
 */
public interface GenPositionService {
    List<GenPosition> getByTime(String time);
    
    String getBeginTime();
    
    String getNextTime();
    
    void createPosition(OverViewMileageReqDto reqDto);
    
    GwPosition toMqPos(GenPosition genPosition, Date utcDate);

    void insertJcwlGenPosition(String imes);

    List<GenPosition> getByStartTimeAndEndTime(String startTime, String endTime);

    void active(int startOffset, int endOffset);
}
