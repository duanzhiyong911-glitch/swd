package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageAgentConfigDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ClientPackageAgentListVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName ClientAgentConfigDao
 * @Author wuyz
 * @Date 2023/4/6 15:45
 **/
public interface PackageAgentConfigMapper extends BaseMapper<ClientPackageAgentConfig> {


    List<ClientPackageAgentListVO> getClientAgentConfigList(@Param("agentConfigDTO") PackageAgentConfigDTO agentConfigDTO,
                                                            @Param("parentId") Long parentId,
                                                            @Param("packId") Long packId);

    Long getClientAgentConfigCount(@Param("agentConfigDTO") PackageAgentConfigDTO agentConfigDTO);

    ClientPackageAgentListVO getClientAgentConfig(@Param("packId") Long packId,@Param("serviceProviderId") Long serviceProviderId);
}
