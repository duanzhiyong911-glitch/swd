package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.position.RemotePositionHistoryVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description PositionHistoryConvertor
 * @Author wangyi
 * @Date 2024-11-04
 */
@Mapper
public interface PositionHistoryConvertor {
    PositionHistoryConvertor INSTANCE = Mappers.getMapper(PositionHistoryConvertor.class);
    
    PositionHistoryReqDto remote2Dto(RemotePositionHistoryVO remotePositionHistoryVO);
}
