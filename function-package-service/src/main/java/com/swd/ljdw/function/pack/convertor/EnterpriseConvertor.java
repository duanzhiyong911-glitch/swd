package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.po.Enterprise;
import com.swd.ljdw.function.pack.entity.vo.enterprise.EntTreeVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/11/21
 */
@Mapper
public interface EnterpriseConvertor {
    EnterpriseConvertor INSTANCE = Mappers.getMapper(EnterpriseConvertor.class);

    EntTreeVo toTreeVo(Enterprise enterprise);

    List<EntTreeVo> toTreeVoList(List<Enterprise> enterpriseList);

    EnterpriseDTO remoteToDto(RemoteEnterprise remoteEnterprise);

}
