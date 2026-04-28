package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundVo;
import com.swd.ljdw.user.entity.pojo.ToClientCarServiceVo;
import com.swd.ljdw.user.entity.pojo.ToClientUserCarBound;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserCarBoundConvertor {

    ClientUserCarBoundConvertor INSTANCE = Mappers.getMapper(ClientUserCarBoundConvertor.class);

    List<ToClientUserCarBound> remoteVoListToPoList(List<RemoteClientUserCarBoundVo> voList);

}
