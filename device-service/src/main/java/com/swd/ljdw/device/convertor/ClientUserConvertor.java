package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.device.entity.po.ToClientUser;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserConvertor {

    ClientUserConvertor INSTANCE = Mappers.getMapper(ClientUserConvertor.class);

    ToClientUser remoteVoToPo(RemoteClientUserVo remoteClientUserVo);

    List<ToClientUser> remoteVoListToPoList(List<RemoteClientUserVo> voList);

}
