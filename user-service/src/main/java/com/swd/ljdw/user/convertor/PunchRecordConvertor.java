package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface PunchRecordConvertor {

    PunchRecordConvertor INSTANCE = Mappers.getMapper(PunchRecordConvertor.class);

    PunchRecord remoteDtoToPo(RemotePunchRecordDto remotePunchRecordDto);

    RemotePunchRecordVo poToRemoteVo(PunchRecord punchRecord);

}
