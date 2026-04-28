package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceBalanceVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientVoiceQualityVo;
import com.swd.ljdw.device.entity.pojo.ClientVoiceBalanceVo;
import com.swd.ljdw.device.entity.pojo.ToClientFunctionVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientFunctionOverlayConvertor {

    ClientFunctionOverlayConvertor INSTANCE = Mappers.getMapper(ClientFunctionOverlayConvertor.class);

    ToClientFunctionVo remoteVoToVo(RemoteClientVoiceQualityVo remoteClientVoiceQualityVo);

    List<ClientVoiceBalanceVo> remoteVoiceBalanceVoListToVoList(List<RemoteClientVoiceBalanceVo> voList);

}

