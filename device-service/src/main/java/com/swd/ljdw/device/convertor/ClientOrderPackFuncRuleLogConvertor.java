package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderPackFuncRuleLogVo;
import com.swd.ljdw.device.entity.pojo.ClientOrderPackFuncRuleLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientOrderPackFuncRuleLogConvertor {

    ClientOrderPackFuncRuleLogConvertor INSTANCE = Mappers.getMapper(ClientOrderPackFuncRuleLogConvertor.class);

    ClientOrderPackFuncRuleLog remoteVoToPo(RemoteClientOrderPackFuncRuleLogVo remoteClientOrderPackFuncRuleLogVo);

}
