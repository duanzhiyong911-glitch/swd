package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.multimedia.entity.pojo.ToClientUser;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserConvertor {

    ClientUserConvertor INSTANCE = Mappers.getMapper(ClientUserConvertor.class);

    ToClientUser remoteVoToPo(RemoteClientUserVo remoteClientUserVo);

}
