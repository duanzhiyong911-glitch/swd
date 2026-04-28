package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserConvertor {

    ClientUserConvertor INSTANCE = Mappers.getMapper(ClientUserConvertor.class);

    ToClientUser remoteVoToPo(RemoteClientUserVo remoteClientUserVo);

}
