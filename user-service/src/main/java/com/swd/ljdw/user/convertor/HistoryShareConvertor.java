package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.mid.GetHistoryShareListDto;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.HistoryShareResDto;
import com.swd.ljdw.user.entity.pojo.HistoryShare;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/4/1
 */
@Mapper
public interface HistoryShareConvertor {
    HistoryShareConvertor INSTANCE = Mappers.getMapper(HistoryShareConvertor.class);

    HistoryShare fromAddNewsHistoryShareReqDto(AddNewsHistoryShareReqDto reqDto);

    GetHistoryShareListDto getHistoryShareListReqDtoToGetHistoryShareListDto(GetHistoryShareListReqDto reqDto);

    HistoryShareResDto toHistoryShareResDto(HistoryShare historyShare);

    HistoryShare fromAddHistoryShareReqDto(AddHistoryShareReqDto reqDto);

    HistoryShare fromAddForTrackReqDto(AddForTrackReqDto reqDto);

    HistoryShare fromAddForTrackShareReqDto(AddForTrackShareReqDto reqDto);
}
