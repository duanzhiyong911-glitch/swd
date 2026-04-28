package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.cocr.RemoteCustomizeUserCarBoundVo;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;


/**
 * @author 20438
 */
@Mapper
public interface CustomizeUserConvertor {

    CustomizeUserConvertor INSTANCE = Mappers.getMapper(CustomizeUserConvertor.class);

    RemoteCustomizeUserCarBoundVo carBoundVoToRemoteCarBoundVo(CustomizeUserCarBoundVO carBoundVo);

    List<RemoteCustomizeUserCarBoundVo> carBoundVoListToRemoteCarBoundVoList(List<CustomizeUserCarBoundVO> carBoundVoList);

}
