package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.api.RemoteS722LCarInfoVO;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.position.RemoteMileageAnalysisResp;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.fleet.MileageAnalysisVO;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.vo.PositionHistoryVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface PositionConvertor {

    PositionConvertor INSTANCE = Mappers.getMapper(PositionConvertor.class);

    PositionHistoryReqDto historyDtoToRemoteHistoryDto(PositionHistoryVO positionHistoryVO);

    List<Position> remoteDtoListToDtoList(List<PositionDto> positionDtoList);

    MileageAnalysisVO todayFleetMileageAnalysis(RemoteMileageAnalysisResp resp);

    com.swd.ljdw.api.pojo.location.third.CarDto carDtoConvertor(CarDto carDto);

    RemoteS722LCarInfoVO toS722LCarInfoVO(Position position);
}
