package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.punchtimerule.RemotePunchTimeRuleVo;
import com.swd.ljdw.user.entity.pojo.PunchTimeRule;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface PunchTimeRuleConvertor {

    PunchTimeRuleConvertor INSTANCE = Mappers.getMapper(PunchTimeRuleConvertor.class);

    List<RemotePunchTimeRuleVo> poListToRemoteVoList(List<PunchTimeRule> punchTimeRuleList);

}
