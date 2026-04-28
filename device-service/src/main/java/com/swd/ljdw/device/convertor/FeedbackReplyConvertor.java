package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.user.feedbackreplydto.FeedbackReplyResDto;
import com.swd.ljdw.device.entity.dto.mid.FeedbackReplyDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 20:56
 */
@Mapper
public interface FeedbackReplyConvertor {

    FeedbackReplyConvertor INSTANCE = Mappers.getMapper(FeedbackReplyConvertor.class);

    FeedbackReplyDto remoteDtoToDto(FeedbackReplyResDto feedbackReplyResDto);

}
