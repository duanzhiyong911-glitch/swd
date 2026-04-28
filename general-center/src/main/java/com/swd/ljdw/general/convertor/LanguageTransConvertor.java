package com.swd.ljdw.general.convertor;

import com.swd.ljdw.general.entity.dto.AddOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.UpdateOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.req.LanguageTransDto;
import com.swd.ljdw.general.entity.dto.res.LanguageTransResDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/9/4
 */
@Mapper
public interface LanguageTransConvertor {
    LanguageTransConvertor INSTANCE = Mappers.getMapper(LanguageTransConvertor.class);

    LanguageTrans fromDto(LanguageTransDto languageTrans);

    List<LanguageTransResDto> toLanguageTransResDtoList(List<LanguageTrans> list);

    LanguageTrans fromAddOrderTransReqDto(AddOrderTransReqDto dto);

    LanguageTrans fromUpdateOrderTransReqDto(UpdateOrderTransReqDto dto);
}
