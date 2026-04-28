package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.SaasAccountInfoSaveDTO;
import com.swd.ljdw.user.entity.dto.SaasAccountInfoUpdateDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.vo.SaasAccountInfoVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface AccountInfoConvertor {

    AccountInfoConvertor INSTANCE = Mappers.getMapper(AccountInfoConvertor.class);

    AccountInfo saveDtoToPo(SaasAccountInfoSaveDTO saveDTO);

    List<AccountInfo> saveDtoListToPoList(List<SaasAccountInfoSaveDTO> saveDTOList);

    AccountInfo updateDtoToPo(SaasAccountInfoUpdateDTO updateDTO);

    SaasAccountInfoVO poToVo(AccountInfo AccountInfo);

    List<SaasAccountInfoVO> poListToVoList(List<AccountInfo> AccountInfo);

}