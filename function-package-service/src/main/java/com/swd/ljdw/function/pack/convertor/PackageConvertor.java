package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientOrderPackageLog;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface PackageConvertor {

    PackageConvertor INSTANCE = Mappers.getMapper(PackageConvertor.class);

    /**
     * 生成套餐日志
     *
     * @param customClientPackage
     * @param agentConfig
     * @return
     */
    @Mappings({
            @Mapping(source = "agentConfig.packId", target = "packId"),
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true)
    })
    ClientOrderPackageLog generatePackageLog(ClientPackage customClientPackage, ClientPackageAgentConfig agentConfig);

    @Mappings({
            @Mapping(target = "createTime", ignore = true),
            @Mapping(target = "updateTime", ignore = true)
    })
    ClientOrderPackageLog packToPackLog(ClientPackage customClientPackage);

}
