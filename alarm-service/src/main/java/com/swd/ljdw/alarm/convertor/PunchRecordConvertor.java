package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordDto;
import com.swd.ljdw.api.pojo.user.punchrecord.RemotePunchRecordVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2023/9/14
 */
@Mapper
public interface PunchRecordConvertor {
    PunchRecordConvertor INSTANCE = Mappers.getMapper(PunchRecordConvertor.class);

    RemotePunchRecordDto voToDto(JsonResult<RemotePunchRecordVo> latestRecord);

}
