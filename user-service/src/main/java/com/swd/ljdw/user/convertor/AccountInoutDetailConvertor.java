package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetail;
import com.swd.ljdw.user.entity.vo.SaasAccountInoutDetailVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface AccountInoutDetailConvertor {

    AccountInoutDetailConvertor INSTANCE = Mappers.getMapper(AccountInoutDetailConvertor.class);

    SaasAccountInoutDetailVO poToVo(AccountInoutDetail accountInoutDetail);

    List<SaasAccountInoutDetailVO> poListToVoList(List<AccountInoutDetail> saasAccountInoutDetail);

}
