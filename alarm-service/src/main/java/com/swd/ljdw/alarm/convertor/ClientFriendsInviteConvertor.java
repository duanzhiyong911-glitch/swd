package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.mid.ClientFriendsInvite;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.api.pojo.user.friend.RemoteClientFriendsInviteVO;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientFriendsInviteConvertor {

    ClientFriendsInviteConvertor INSTANCE = Mappers.getMapper(ClientFriendsInviteConvertor.class);

    ClientFriendsInvite remoteVoToPo(RemoteClientFriendsInviteVO remoteClientFriendsInviteVO);

}
