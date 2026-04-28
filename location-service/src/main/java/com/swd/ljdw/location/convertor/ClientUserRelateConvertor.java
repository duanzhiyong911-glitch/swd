package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.location.entity.po.ClientUserRelate;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientUserRelateConvertor {

    ClientUserRelateConvertor INSTANCE = Mappers.getMapper(ClientUserRelateConvertor.class);

    ClientUserRelate voToPo(RemoteClientUserRelateVo remoteClientUserRelateVo);

}
