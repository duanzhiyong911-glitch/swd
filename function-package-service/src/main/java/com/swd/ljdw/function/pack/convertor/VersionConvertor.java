package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.function.pack.entity.dto.version.VersionSaveDTO;
import com.swd.ljdw.function.pack.entity.dto.version.VersionUpdateDTO;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface VersionConvertor {

    VersionConvertor INSTANCE = Mappers.getMapper(VersionConvertor.class);

    Version saveDtoToPo(VersionSaveDTO versionSaveDTO);

    Version updateDtoToPo(VersionUpdateDTO versionUpdateDTO);

    VersionVO poToVo(Version version);

    List<VersionVO> poListToVoList(List<Version> version);

}