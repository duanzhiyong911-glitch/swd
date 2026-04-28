package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceBalanceVo;
import com.swd.ljdw.multimedia.entity.pojo.ClientVoiceBalanceVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientFunctionOverlayConvertor {

    ClientFunctionOverlayConvertor INSTANCE = Mappers.getMapper(ClientFunctionOverlayConvertor.class);

    ClientVoiceBalanceVo remoteVoiceBalanceVoToVo(RemoteClientVoiceBalanceVo vo);

    List<ClientVoiceBalanceVo> remoteVoiceBalanceVoListToVoList(List<RemoteClientVoiceBalanceVo> voList);

}
