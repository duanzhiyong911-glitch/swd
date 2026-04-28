package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.po.StealIntervals;
import com.swd.ljdw.api.pojo.alarm.RemoteStealIntervals;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description StealIntervalsConvertor
 * @Author wangyi
 * @Date 2024-11-02
 */
@Mapper
public interface StealIntervalsConvertor {
    
    StealIntervalsConvertor INSTANCE = Mappers.getMapper(StealIntervalsConvertor.class);
    
    List<RemoteStealIntervals> entityListToRemoteList(List<StealIntervals> list);
}
