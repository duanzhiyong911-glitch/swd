package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.GroupFenceBoundVo;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface GroupFenceBoundConvertor {
    GroupFenceBoundConvertor INSTANCE = Mappers.getMapper(GroupFenceBoundConvertor.class);

    GroupFenceBoundVo dtoToVo(RemoteCarFenceBoundGroupResDto remoteCarFenceBoundGroupResDto);
    
    List<GroupFenceBoundVo> dtoListToVoList(List<RemoteCarFenceBoundGroupResDto> remoteCarFenceBoundGroupResDtoList);
}
