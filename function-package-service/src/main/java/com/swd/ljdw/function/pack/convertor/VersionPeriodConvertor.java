package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.function.pack.entity.dto.version.VersionPeriodSaveDTO;
import com.swd.ljdw.function.pack.entity.po.VersionPeriod;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface VersionPeriodConvertor {

    VersionPeriodConvertor INSTANCE = Mappers.getMapper(VersionPeriodConvertor.class);

    List<VersionPeriod> saveDtoListToPoList(List<VersionPeriodSaveDTO> versionPeriodSaveDTOList);

}
