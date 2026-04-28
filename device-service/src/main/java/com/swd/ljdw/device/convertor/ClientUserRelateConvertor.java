package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.device.entity.pojo.ClientUserRelate;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserRelateConvertor {

    ClientUserRelateConvertor INSTANCE = Mappers.getMapper(ClientUserRelateConvertor.class);

    ClientUserRelate remoteVoToPo(RemoteClientUserRelateVo remoteClientUserRelateVo);

    List<ClientUserRelate> remoteVoListToPoList(List<RemoteClientUserRelateVo> voList);

}
