package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfigLog;
import com.swd.ljdw.function.pack.entity.pojo.profit.ClientAgentConfigDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface AgentConfigConvertor {

    AgentConfigConvertor INSTANCE = Mappers.getMapper(AgentConfigConvertor.class);

    /**
     * 代理配置转换代理配置日志
     * @param agentConfigLog
     * @return
     */
    ClientPackageAgentConfigLog configToConfigLog(ClientPackageAgentConfig agentConfigLog);

    /**
     * 代理配置日志转DTO
     * @param agentConfigLog
     * @return
     */
    ClientAgentConfigDTO configLogToConfigDTO(ClientPackageAgentConfigLog agentConfigLog);

}
