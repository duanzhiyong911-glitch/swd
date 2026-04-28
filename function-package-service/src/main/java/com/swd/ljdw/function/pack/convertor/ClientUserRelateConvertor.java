package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientUserRelate;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserRelateConvertor {

    ClientUserRelateConvertor INSTANCE = Mappers.getMapper(ClientUserRelateConvertor.class);

    ClientUserRelate voToPo(RemoteClientUserRelateVo remoteClientUserRelateVo);

    List<ClientUserRelate> voListToPoList(List<RemoteClientUserRelateVo> voList);

}
