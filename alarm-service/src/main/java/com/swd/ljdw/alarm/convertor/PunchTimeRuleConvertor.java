package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.po.PunchTimeRule;
import com.swd.ljdw.api.pojo.user.punchtimerule.RemotePunchTimeRuleVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/9/14
 */
@Mapper
public interface PunchTimeRuleConvertor {
    PunchTimeRuleConvertor INSTANCE = Mappers.getMapper(PunchTimeRuleConvertor.class);

    PunchTimeRule fromVo(RemotePunchTimeRuleVo vo);

    List<PunchTimeRule> fromVoList(List<RemotePunchTimeRuleVo> voList);
}
