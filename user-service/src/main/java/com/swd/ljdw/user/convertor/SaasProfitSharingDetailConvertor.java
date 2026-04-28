package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.po.SaasProfitSharingDetail;
import com.swd.ljdw.user.entity.vo.SaasProfitSharingDetailListVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface SaasProfitSharingDetailConvertor {

    SaasProfitSharingDetailConvertor INSTANCE = Mappers.getMapper(SaasProfitSharingDetailConvertor.class);

    SaasProfitSharingDetailListVO poToVo(SaasProfitSharingDetail saasProfitSharingDetail);

    List<SaasProfitSharingDetailListVO> poListToVoList(List<SaasProfitSharingDetail> saasProfitSharingDetail);

}
