package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.PushRuleDto;
import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.alarm.entity.po.PushRule;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface PushRuleConvertor {

    PushRuleConvertor INSTANCE = Mappers.getMapper(PushRuleConvertor.class);

    PushRuleVo toVo(PushRule pushRule);

    List<PushRuleVo> toVoList(List<PushRule> list);

    PushRule fromDto(PushRuleDto pushRuleDto);

    List<PushRule> fromDtoList(List<PushRuleDto> pushRules);
}
